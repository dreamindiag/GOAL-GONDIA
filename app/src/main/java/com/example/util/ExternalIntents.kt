package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import com.example.data.SHOP_FULL_ADDRESS
import com.example.data.SHOP_SMS_NUMBER
import com.example.data.SHOP_UPI_ID
import java.net.URLEncoder

object ExternalIntents {
    private const val TAG = "ExternalIntents"

    fun copyToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    fun openWhatsAppShare(context: Context, message: String): Boolean {
        return try {
            val encoded = URLEncoder.encode(message, "UTF-8")
            val uri = Uri.parse("https://wa.me/?text=$encoded")
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            Log.w(TAG, "WhatsApp URL open failed, falling back to ACTION_SEND", e)
            try {
                val share = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, message)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(Intent.createChooser(share, "Share via"))
                true
            } catch (_: Exception) {
                false
            }
        }
    }

    fun openSmsComposer(context: Context, smsBody: String): Boolean {
        return try {
            val uri = Uri.parse("smsto:$SHOP_SMS_NUMBER")
            val intent = Intent(Intent.ACTION_SENDTO, uri).apply {
                putExtra("sms_body", smsBody)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            Log.w(TAG, "SMS composer failed", e)
            false
        }
    }

    fun openUpiPayment(context: Context, amount: Int?): Boolean {
        return try {
            val amountParam = if (amount != null && amount > 0) "&am=$amount" else ""
            val uri = Uri.parse("upi://pay?pa=$SHOP_UPI_ID&pn=Goal%20Gondia&cu=INR$amountParam")
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            Log.w(TAG, "No UPI app available on device", e)
            false
        }
    }

    fun buildOfflineSmsBody(
        customerName: String,
        mobile: String,
        itemsSummary: String,
        billAmount: Int?,
        cashbackAmount: Int?,
        address: String
    ): String {
        val billLine = if (billAmount != null && billAmount > 0) {
            "\nBill: Rs.$billAmount | Cashback: Rs.${cashbackAmount ?: 0}"
        } else ""
        return "GOAL GONDIA OFFLINE ORDER\n" +
            "Name: $customerName ${if (mobile.isNotBlank()) "($mobile)" else ""}\n" +
            "Items: $itemsSummary$billLine\n" +
            "Addr: ${address.ifBlank { SHOP_FULL_ADDRESS }}"
    }

    fun decodeScaledBitmap(context: Context, uri: Uri, maxDimension: Int = 1280): Bitmap? {
        return try {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            val largest = maxOf(boundsOpts.outWidth, boundsOpts.outHeight)
            var sampleSize = 1
            while (largest / sampleSize > maxDimension) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to decode bitmap from Uri", e)
            null
        }
    }
}
