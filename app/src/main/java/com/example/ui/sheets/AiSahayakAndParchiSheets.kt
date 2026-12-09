package com.example.ui.sheets

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ai.ParchiMatchedItem
import com.example.data.AppStrings
import com.example.data.CatalogData
import com.example.data.SHOP_FULL_ADDRESS
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandYellow
import com.example.ui.theme.CashbackEmerald
import com.example.ui.theme.WarmAmber
import com.example.util.ExternalIntents
import com.example.viewmodel.AiChatMessage
import com.example.viewmodel.ParchiScanUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiSahayakSheet(
    strings: AppStrings,
    messages: List<AiChatMessage>,
    streamingText: String?,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onSendMessage: (text: String, quickActionId: String?) -> Unit,
    onAddMiniCombo: () -> Unit,
    onAddTeaMasalaOilCombo: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val listState = rememberLazyListState()
    var inputText by remember { mutableStateOf("") }

    LaunchedEffect(messages.size, streamingText) {
        val total = messages.size + 1 + (if (streamingText != null) 1 else 0)
        if (total > 0) {
            listState.animateScrollToItem(total - 1)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = null,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            // Gradient Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(BrandBlue, Color(0xFF4338CA))))
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = BrandYellow,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Goal Gondia AI Sahayak",
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = "Kirana Deals • Cashback • CSC Documents",
                                color = Color(0xFFDBEAFE),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close AI Sahayak", tint = Color.White)
                    }
                }
            }

            // Messages Stream
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 240.dp, max = 380.dp)
                    .padding(horizontal = 14.dp),
                contentPadding = PaddingValues(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Welcome Greeting
                item(key = "ai_greeting") {
                    AiBubble(
                        text = strings.aiGreeting,
                        isUser = false,
                        isError = false
                    )
                }

                items(messages, key = { it.id }) { msg ->
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        AiBubble(
                            text = msg.text,
                            isUser = msg.isUser,
                            isError = msg.isError
                        )
                        if (!msg.isUser && msg.quickActionId == "mini_combo") {
                            Button(
                                onClick = onAddMiniCombo,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BrandYellow,
                                    contentColor = Color(0xFF0F172A)
                                ),
                                modifier = Modifier.testTag("ai_add_mini_combo")
                            ) {
                                Icon(Icons.Filled.AddShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Add ₹40 Chhoti Jarurat Pack", fontWeight = FontWeight.Black)
                            }
                        } else if (!msg.isUser && msg.quickActionId == "tea_masala_oil") {
                            Button(
                                onClick = onAddTeaMasalaOilCombo,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CashbackEmerald,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier.testTag("ai_add_tea_oil_combo")
                            ) {
                                Icon(Icons.Filled.AddShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Add Tea + Masala + Oil Combo", fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }

                if (isLoading) {
                    item(key = "ai_streaming") {
                        if (!streamingText.isNullOrBlank()) {
                            AiBubble(text = streamingText, isUser = false, isError = false)
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(vertical = 4.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Text(
                                    text = "AI Sahayak is thinking...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Quick Suggestion Chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val quickPrompts = listOf(
                    Triple("₹40 Chhoti Jarurat Pack", "Suggest the best ₹40 Chhoti Jarurat mini Kirana pack (Tata Agni ₹10, Everest Haldi/Mirchi ₹10, Parle-G ₹5).", "mini_combo"),
                    Triple("Tea-Masala-Oil Combo", "Recommend a high-cashback Tata Agni Tea + Everest Masala + Fortune Oil combo and tell me which coupon code gives extra cashback.", "tea_masala_oil"),
                    Triple("Darjan Soap Rates", "What are the 1 Darjan (12 pieces) wholesale soap rates for Lux, Lifebuoy, Dettol, and Santoor?", null),
                    Triple("CSC 7/12 & Income Docs", "What documents and fees are needed for 7/12 Satbara Utara, Income Certificate, and PM-KISAN e-KYC at Goal Gondia CSC?", null)
                )
                items(quickPrompts) { (label, prompt, actionId) ->
                    Surface(
                        onClick = { onSendMessage(prompt, actionId) },
                        enabled = !isLoading,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = label,
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            // Message Input Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("Ask Kirana deals, combos, or CSC help...") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_chat_input")
                )
                Button(
                    onClick = {
                        val q = inputText.trim()
                        if (q.isNotEmpty()) {
                            inputText = ""
                            onSendMessage(q, null)
                        }
                    },
                    enabled = !isLoading && inputText.isNotBlank(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier
                        .size(52.dp)
                        .testTag("ai_send_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send message", tint = Color.White)
                }
            }
        }
    }
}

@Composable
private fun AiBubble(text: String, isUser: Boolean, isError: Boolean) {
    val bgColor = when {
        isError -> MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
        isUser -> BrandBlue
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val txtColor = when {
        isError -> MaterialTheme.colorScheme.error
        isUser -> Color.White
        else -> MaterialTheme.colorScheme.onSurface
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isUser) 16.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 16.dp
            ),
            color = bgColor,
            modifier = Modifier.fillMaxWidth(0.88f)
        ) {
            Text(
                text = text,
                color = txtColor,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiParchiScannerSheet(
    scanState: ParchiScanUiState,
    defaultAddress: String,
    onDismiss: () -> Unit,
    onScanBitmap: (android.graphics.Bitmap, String) -> Unit,
    onAddMatchedItems: (List<ParchiMatchedItem>) -> Unit,
    onSubmitParchiOrder: (itemsText: String, address: String) -> Unit,
    onResetScan: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var pickedUri by remember { mutableStateOf<Uri?>(null) }
    var noteHint by remember { mutableStateOf("") }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedUri = uri
            onResetScan()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.DocumentScanner, contentDescription = null, tint = BrandBlue)
                    Column {
                        Text("AI Parchi Photo Scanner", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
                        Text(
                            text = "Upload handwritten Kirana list — AI matches items to Cart!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close Parchi Scanner")
                }
            }

            // Zero-permission Photo Picker Card
            Surface(
                onClick = {
                    photoPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pick_parchi_photo_button")
            ) {
                if (pickedUri != null) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AsyncImage(
                            model = pickedUri,
                            contentDescription = "Selected Kirana Parchi photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Text(
                            text = "Tap to choose a different Parchi photo",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 26.dp, horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CameraAlt,
                            contentDescription = null,
                            tint = BrandBlue,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "Select Handwritten Parchi Photo",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Uses Android Photo Picker (Zero storage permissions needed)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            OutlinedTextField(
                value = noteHint,
                onValueChange = { noteHint = it },
                label = { Text("Optional Note (e.g. Send Tata Agni 250g + 1L Oil)") },
                modifier = Modifier.fillMaxWidth().testTag("parchi_note_input"),
                shape = RoundedCornerShape(14.dp)
            )

            // Scan With Gemini Vision Button
            Button(
                onClick = {
                    val uri = pickedUri ?: return@Button
                    scope.launch {
                        val bmp = withContext(Dispatchers.IO) {
                            ExternalIntents.decodeScaledBitmap(context, uri, 1280)
                        }
                        if (bmp != null) {
                            onScanBitmap(bmp, noteHint)
                        }
                    }
                },
                enabled = pickedUri != null && scanState !is ParchiScanUiState.Scanning,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("run_ai_parchi_scan_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
            ) {
                if (scanState is ParchiScanUiState.Scanning) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    Spacer(Modifier.width(10.dp))
                    Text("Scanning Parchi with Gemini Vision...", fontWeight = FontWeight.Black)
                } else {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = BrandYellow, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Scan Parchi with AI", fontWeight = FontWeight.Black)
                }
            }

            // Scan Result Section
            when (scanState) {
                is ParchiScanUiState.Error -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = scanState.message,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
                is ParchiScanUiState.Success -> {
                    val res = scanState.result
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CashbackEmerald.copy(alpha = 0.1f),
                        border = BorderStroke(1.dp, CashbackEmerald),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = CashbackEmerald, modifier = Modifier.size(18.dp))
                                Text("AI Read Your Parchi!", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Black, color = CashbackEmerald)
                            }
                            Text(res.summary, style = MaterialTheme.typography.bodySmall)

                            if (res.matchedItems.isNotEmpty()) {
                                res.matchedItems.forEach { item ->
                                    val catalogItem = CatalogData.findProduct(item.productId)
                                    val priceStr = catalogItem?.let { "₹${it.price * item.quantity}" } ?: ""
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${item.quantity}x ${item.displayName}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = priceStr,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Black,
                                            color = CashbackEmerald
                                        )
                                    }
                                }

                                Button(
                                    onClick = { onAddMatchedItems(res.matchedItems) },
                                    modifier = Modifier.fillMaxWidth().testTag("parchi_add_all_to_cart"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = CashbackEmerald)
                                ) {
                                    Icon(Icons.Filled.AddShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Add All Matched Items to Cart", fontWeight = FontWeight.Black)
                                }
                            }

                            if (res.unmatchedNotes.isNotEmpty()) {
                                Text(
                                    text = "Other handwritten notes: ${res.unmatchedNotes.joinToString(", ")}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WarmAmber,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
                else -> {}
            }

            // Direct Counter Parchi Order Option
            OutlinedButton(
                onClick = {
                    val summary = when (scanState) {
                        is ParchiScanUiState.Success -> {
                            val parts = scanState.result.matchedItems.map { "${it.quantity}x ${it.displayName}" } +
                                scanState.result.unmatchedNotes
                            "Parchi Order: " + parts.joinToString(", ").ifBlank { noteHint.ifBlank { "Uploaded Kirana Parchi Photo" } }
                        }
                        else -> "Parchi Photo Order: ${noteHint.ifBlank { "Handwritten Kirana List" }}"
                    }
                    onSubmitParchiOrder(summary, defaultAddress.ifBlank { SHOP_FULL_ADDRESS })
                },
                enabled = pickedUri != null || noteHint.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("submit_parchi_order_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Send Direct Parchi Order to Shop", fontWeight = FontWeight.Black)
            }
        }
    }
}
