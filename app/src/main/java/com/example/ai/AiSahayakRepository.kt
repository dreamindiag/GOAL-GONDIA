package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.AppLanguage
import com.example.data.CatalogData
import com.example.data.SHOP_FULL_ADDRESS
import com.example.data.SHOP_SMS_NUMBER
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AiSahayakRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class ParchiMatchedItem(
    val productId: String,
    val displayName: String,
    val quantity: Int
)

data class ParchiScanResult(
    val summary: String,
    val matchedItems: List<ParchiMatchedItem>,
    val unmatchedNotes: List<String>
)

class AiSahayakRepository {

    private val catalogContext: String by lazy {
        val productsText = CatalogData.products.joinToString("\n") { p ->
            val darjanInfo = if (p.darjanQty != null && p.darjanPrice != null) {
                " | 1 Darjan (12 pcs) Wholesale: Rs.${p.darjanPrice}/pc"
            } else ""
            val cbInfo = if (p.cashback > 0) " | Coupon Cashback: +Rs.${p.cashback}" else ""
            "- [${p.id}] ${p.name} (${p.unit}): Rs.${p.price} (MRP Rs.${p.mrp})$darjanInfo$cbInfo"
        }
        val couponsText = CatalogData.promoCoupons.joinToString("\n") { c ->
            "- Code ${c.code}: +Rs.${c.bonus} extra wallet cashback on Rs.${c.minOrder}+ order"
        }
        val cscText = CatalogData.cscServices.joinToString("\n") { s ->
            "- ${s.title} | Fee: ${s.fee} | Time: ${s.eta} | Docs: ${s.docs}"
        }
        """
        You are Goal Gondia AI Sahayak, a warm, helpful village store & CSC Digital Seva assistant for Goal Gondia Kirana Store & CSC Kendra ($SHOP_FULL_ADDRESS).
        Always keep answers concise, friendly, practical, and easy to scan with bullet points.
        Reply in the user's preferred language (English, Hindi, or Marathi — Hinglish is also welcome when asked in Hinglish).
        Shop highlights:
        - Online app ordering + Offline SMS ordering (to $SHOP_SMS_NUMBER) when internet is unavailable.
        - Wallet cashback minimum redemption rule: Rs.10 (redeemable in cart OR via Shop Cashback Voucher for Hand Cash / Kirana Saman at counter).
        - Payments: Cash on Delivery (COD), GPay/PhonePe/Paytm/BHIM UPI QR, or Shop Counter Pickup.
        
        Real Store Catalog (Rs.5 to Rs.200):
        $productsText
        
        Promo Cashback Coupons:
        $couponsText
        
        In-App CSC Digital Seva Services (100% inside app, no external websites):
        $cscText
        """.trimIndent()
    }

    private val chatSystemInstruction by lazy {
        content("system") { text(catalogContext) }
    }

    private fun createChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = chatSystemInstruction,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryChatModel by lazy {
        createChatModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackChatModel by lazy {
        createChatModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val parchiSchema = Schema.obj(
        properties = mapOf(
            "summary" to Schema.string(description = "Short friendly summary of what was read from the handwritten kirana list"),
            "matchedItems" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "productId" to Schema.string(description = "Exact product id from the Goal Gondia catalog"),
                        "displayName" to Schema.string(description = "Human-readable item name"),
                        "quantity" to Schema.integer(description = "Quantity requested, at least 1")
                    )
                ),
                description = "List of items matched to Goal Gondia catalog IDs"
            ),
            "unmatchedNotes" to Schema.array(
                items = Schema.string(),
                description = "Any handwritten items not found in the catalog"
            )
        )
    )

    private fun parchiConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = parchiSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryParchiModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            systemInstruction = chatSystemInstruction,
            generationConfig = parchiConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackParchiModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            systemInstruction = chatSystemInstruction,
            generationConfig = parchiConfig(ThinkingLevel.MINIMAL)
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamChatReply(
        history: List<Content>,
        userMessage: String,
        language: AppLanguage,
        onChunk: (String) -> Unit
    ): String {
        val langDirective = when (language) {
            AppLanguage.EN -> "[Respond in clear English or friendly Hinglish matching the user's style]"
            AppLanguage.HI -> "[कृपया सरल और स्पष्ट हिंदी (Devanagari) में उत्तर दें]"
            AppLanguage.MR -> "[कृपया सोप्या आणि स्पष्ट मराठीत (Devanagari) उत्तर द्या]"
        }
        val promptWithLang = "$langDirective\n$userMessage"

        return runWithFallback(primaryChatModel, fallbackChatModel) { model ->
            val chat = model.startChat(history = history)
            val accumulated = StringBuilder()
            chat.sendMessageStream(promptWithLang).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onChunk(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }

    suspend fun analyzeParchiImage(bitmap: Bitmap, noteHint: String): ParchiScanResult {
        val prompt = content {
            image(bitmap)
            text(
                "Read this handwritten or printed Indian Kirana grocery list (Parchi). " +
                    "Match each item to the closest productId in the Goal Gondia catalog list in your instructions. " +
                    "Extra customer note: ${noteHint.ifBlank { "None" }}. " +
                    "Return valid JSON following the schema."
            )
        }

        val jsonString = runWithFallback(primaryParchiModel, fallbackParchiModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("AI returned an empty Parchi scan response.")
        }

        val json = JSONObject(jsonString)
        val summary = json.optString("summary", "Parchi scanned successfully.")
        val matchedArr = json.optJSONArray("matchedItems")
        val matched = mutableListOf<ParchiMatchedItem>()
        if (matchedArr != null) {
            for (i in 0 until matchedArr.length()) {
                val obj = matchedArr.optJSONObject(i) ?: continue
                val pid = obj.optString("productId", "")
                val catalogProd = CatalogData.findProduct(pid)
                if (catalogProd != null) {
                    val qty = obj.optInt("quantity", 1).coerceIn(1, 24)
                    matched.add(
                        ParchiMatchedItem(
                            productId = catalogProd.id,
                            displayName = catalogProd.name,
                            quantity = qty
                        )
                    )
                }
            }
        }
        val unmatchedArr = json.optJSONArray("unmatchedNotes")
        val unmatched = mutableListOf<String>()
        if (unmatchedArr != null) {
            for (i in 0 until unmatchedArr.length()) {
                val item = unmatchedArr.optString(i).trim()
                if (item.isNotEmpty()) unmatched.add(item)
            }
        }
        return ParchiScanResult(
            summary = summary,
            matchedItems = matched,
            unmatchedNotes = unmatched
        )
    }
}
