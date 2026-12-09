package com.example.ui.sheets

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CatalogData
import com.example.data.CscService
import com.example.data.KiranaProduct
import com.example.data.SHOP_FULL_ADDRESS
import com.example.data.SHOP_SMS_NUMBER
import com.example.data.SHOP_UPI_ID
import com.example.data.UserProfile
import com.example.ui.components.CouponTicketBadge
import com.example.ui.components.GoalGondiaQrCodeCard
import com.example.ui.components.ProductPackArtwork
import com.example.ui.components.UpiBrandLogosRow
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandYellow
import com.example.ui.theme.CashbackEmerald
import com.example.ui.theme.WarmAmber
import com.example.viewmodel.CartSummary
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailSheet(
    product: KiranaProduct,
    onDismiss: () -> Unit,
    onAddToCart: (qty: Int) -> Unit,
    onBuyNow: (qty: Int) -> Unit,
    onShare: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var qty by remember(product.id) { mutableIntStateOf(1) }
    val rate = product.unitRateFor(qty)
    val totalNet = (rate * qty).roundToInt()
    val totalCashback = product.cashback * qty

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
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
            ) {
                ProductPackArtwork(art = product.art, height = 148.dp)
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.85f))
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close product details", tint = Color(0xFF0F172A))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(product.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                    Text("${product.unit} • Rating ${product.rating}★", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                OutlinedButton(
                    onClick = onShare,
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp), tint = CashbackEmerald)
                    Spacer(Modifier.width(4.dp))
                    Text("Share", color = CashbackEmerald, fontWeight = FontWeight.Black)
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("₹$totalNet", fontSize = 26.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurface)
                if (product.mrp > product.price) {
                    Text(
                        text = "₹${product.mrp * qty}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textDecoration = TextDecoration.LineThrough
                    )
                }
                if (totalCashback > 0) {
                    Surface(shape = CircleShape, color = CashbackEmerald) {
                        Text(
                            text = "+₹$totalCashback Wallet Cashback",
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            if (product.cashback > 0) {
                CouponTicketBadge(
                    leftText = product.couponTag,
                    rightText = "+₹${product.cashback}/pc Cashback"
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                product.highlights.forEach { bullet ->
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("•", color = CashbackEmerald, fontWeight = FontWeight.Black)
                        Text(
                            text = bullet,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Darjan Wholesale Toggle if applicable
            if (product.darjanQty != null && product.darjanPrice != null) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        onClick = { qty = 1 },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = if (qty < 12) BrandBlue.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.5.dp, if (qty < 12) BrandBlue else MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Retail Pack", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black)
                            Text("₹${product.price}/pc", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    Surface(
                        onClick = { qty = 12 },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = if (qty >= 12) BrandYellow.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.5.dp, if (qty >= 12) WarmAmber else MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("1 Darjan (12 Pcs)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black)
                            Text("₹${product.darjanPrice}/pc Wholesale", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            // Quantity Stepper
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Quantity", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        onClick = { if (qty > 1) qty-- },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Remove, contentDescription = "Decrease")
                        }
                    }
                    Text("$qty", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
                    Surface(
                        onClick = { qty++ },
                        shape = CircleShape,
                        color = BrandBlue,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Add, contentDescription = "Increase", tint = Color.White)
                        }
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { onAddToCart(qty) },
                    modifier = Modifier.weight(1f).height(50.dp).testTag("detail_add_cart_btn"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, BrandBlue)
                ) {
                    Text("Add to Tokri", fontWeight = FontWeight.Black)
                }
                Button(
                    onClick = { onBuyNow(qty) },
                    modifier = Modifier.weight(1f).height(50.dp).testTag("detail_buy_now_btn"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandYellow, contentColor = Color(0xFF0F172A))
                ) {
                    Text("Buy Now", fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartCheckoutSheet(
    cart: Map<String, Int>,
    summary: CartSummary,
    appliedCoupon: String?,
    profile: UserProfile,
    onDismiss: () -> Unit,
    onChangeQty: (productId: String, delta: Int) -> Unit,
    onApplyCoupon: (String) -> Unit,
    onOpenUpiApp: (Int) -> Unit,
    onPlaceOnlineOrder: (paymentMethod: String, address: String, useWallet: Boolean) -> Unit,
    onPlaceSmsOrder: (address: String, useWallet: Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var couponInput by remember(appliedCoupon) { mutableStateOf(appliedCoupon ?: "") }
    var useWallet by remember { mutableStateOf(false) }
    var paymentMethod by remember { mutableStateOf("Cash on Delivery (COD)") }
    var address by remember(profile.villageAddress) {
        mutableStateOf(profile.villageAddress.ifBlank { SHOP_FULL_ADDRESS })
    }

    val walletUsable = profile.walletBalance >= 10
    val walletDeduction = if (useWallet && walletUsable) minOf(profile.walletBalance, summary.netSum) else 0
    val payable = (summary.netSum - walletDeduction).coerceAtLeast(0)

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
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.ShoppingCart, contentDescription = null, tint = BrandBlue)
                    Text("Kirana Tokri (${summary.totalUnits} items)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close Cart")
                }
            }

            if (cart.isEmpty()) {
                Text(
                    text = "Your Kirana Tokri is empty. Add ₹5–₹200 items from the store to checkout.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 20.dp)
                )
                return@ModalBottomSheet
            }

            // Cart Items List
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                cart.forEach { (id, qty) ->
                    val p = CatalogData.findProduct(id) ?: return@forEach
                    val rate = p.unitRateFor(qty)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(p.name, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "₹${(rate * qty).roundToInt()} • ${p.unit}" +
                                        if (p.cashback > 0) " • +₹${p.cashback * qty} Back" else "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CashbackEmerald,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(
                                    onClick = { onChangeQty(id, -1) },
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Filled.Remove, contentDescription = "Remove one", modifier = Modifier.size(16.dp))
                                    }
                                }
                                Text("$qty", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black)
                                Surface(
                                    onClick = { onChangeQty(id, 1) },
                                    shape = CircleShape,
                                    color = BrandBlue,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Filled.Add, contentDescription = "Add one", tint = Color.White, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Promo Coupon Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = couponInput,
                    onValueChange = { couponInput = it.uppercase() },
                    label = { Text("Coupon (AGNI5, OIL5PLUS, GONDIA10)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("cart_coupon_input")
                )
                Button(
                    onClick = { onApplyCoupon(couponInput) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(52.dp).testTag("cart_apply_coupon_btn")
                ) {
                    Text("Apply", fontWeight = FontWeight.Black)
                }
            }

            // Wallet Deduction Toggle (Min ₹10 Rule)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CashbackEmerald.copy(alpha = 0.1f),
                border = BorderStroke(1.dp, CashbackEmerald.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = walletUsable) { useWallet = !useWallet }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = useWallet && walletUsable,
                        onCheckedChange = { if (walletUsable) useWallet = it },
                        enabled = walletUsable
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Use Wallet Balance (₹${profile.walletBalance})",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = if (walletUsable) "Deduct up to ₹$walletDeduction from bill" else "Minimum ₹10 wallet balance required to redeem",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Bill Summary
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    BillRow("Items MRP Total", "₹${summary.mrpSum}")
                    if (summary.savingsSum > 0) {
                        BillRow("Store Discount", "-₹${summary.savingsSum}", CashbackEmerald)
                    }
                    if (walletDeduction > 0) {
                        BillRow("Wallet Used", "-₹$walletDeduction", CashbackEmerald)
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    BillRow("Final Payable Bill", "₹$payable", MaterialTheme.colorScheme.onSurface, bold = true)
                    BillRow("Coupon Cashback You Earn", "+₹${summary.cashbackSum}", CashbackEmerald, bold = true)
                }
            }

            // Delivery Address
            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("Village Delivery Address") },
                modifier = Modifier.fillMaxWidth().testTag("cart_address_input"),
                shape = RoundedCornerShape(12.dp)
            )

            // Payment Method Selection
            Text("Payment Mode", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black)
            val modes = listOf("Cash on Delivery (COD)", "GPay / PhonePe UPI QR", "Shop Counter Pickup")
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                modes.forEach { mode ->
                    val selected = paymentMethod == mode
                    Surface(
                        onClick = { paymentMethod = mode },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) BrandBlue else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, if (selected) BrandBlue else MaterialTheme.colorScheme.outline)
                    ) {
                        Text(
                            text = when (mode) {
                                "Cash on Delivery (COD)" -> "Cash COD"
                                "GPay / PhonePe UPI QR" -> "UPI QR"
                                else -> "Pickup"
                            },
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }

            if (paymentMethod == "GPay / PhonePe UPI QR") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    UpiBrandLogosRow()
                    GoalGondiaQrCodeCard(amountLabel = "₹$payable", qrSize = 148.dp)
                    OutlinedButton(
                        onClick = { onOpenUpiApp(payable) },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Pay ₹$payable in UPI App", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Dual Order Buttons: Online + Offline SMS
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { onPlaceSmsOrder(address, useWallet) },
                    modifier = Modifier.weight(1f).height(52.dp).testTag("cart_sms_order_btn"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, WarmAmber)
                ) {
                    Icon(Icons.Filled.Sms, contentDescription = null, tint = WarmAmber, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("SMS Order", color = WarmAmber, fontWeight = FontWeight.Black)
                }
                Button(
                    onClick = { onPlaceOnlineOrder(paymentMethod, address, useWallet) },
                    modifier = Modifier.weight(1.3f).height(52.dp).testTag("cart_online_order_btn"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CashbackEmerald)
                ) {
                    Text("Place Order ₹$payable", fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

@Composable
private fun BillRow(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    bold: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodySmall,
            fontWeight = if (bold) FontWeight.Black else FontWeight.Medium
        )
        Text(
            text = value,
            color = valueColor,
            style = if (bold) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Black
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpiQrModalSheet(
    suggestedAmount: Int?,
    onDismiss: () -> Unit,
    onOpenUpiApp: (Int?) -> Unit,
    onCopyUpiId: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Scan & Pay • Goal Gondia UPI", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close QR")
                }
            }
            UpiBrandLogosRow()
            GoalGondiaQrCodeCard(
                amountLabel = suggestedAmount?.takeIf { it > 0 }?.let { "₹$it" }
            )
            Text(
                text = SHOP_FULL_ADDRESS,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onCopyUpiId,
                    modifier = Modifier.weight(1f).height(48.dp).testTag("copy_upi_btn"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Copy UPI ID", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { onOpenUpiApp(suggestedAmount) },
                    modifier = Modifier.weight(1.2f).height(48.dp).testTag("open_upi_app_btn"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                ) {
                    Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Open UPI App", fontWeight = FontWeight.Black)
                }
            }
            Text(
                text = "Verified UPI: $SHOP_UPI_ID",
                style = MaterialTheme.typography.labelSmall,
                color = CashbackEmerald,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfflineSmsModalSheet(
    prefilledItems: String,
    defaultAddress: String,
    onDismiss: () -> Unit,
    onSendAndSave: (itemsText: String, address: String) -> Unit,
    onCopySmsText: (itemsText: String, address: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var itemsText by remember(prefilledItems) {
        mutableStateOf(
            prefilledItems.ifBlank { "1x Tata Tea Agni 250g, 1x Everest Haldi 100g, 1x Fortune Oil 1L" }
        )
    }
    var address by remember(defaultAddress) {
        mutableStateOf(defaultAddress.ifBlank { SHOP_FULL_ADDRESS })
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
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Sms, contentDescription = null, tint = WarmAmber)
                    Column {
                        Text("Offline SMS Kirana Order", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
                        Text("Works without Internet • Sends to $SHOP_SMS_NUMBER", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close SMS Order")
                }
            }

            OutlinedTextField(
                value = itemsText,
                onValueChange = { itemsText = it },
                label = { Text("Kirana Items List") },
                minLines = 3,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("offline_sms_items_input")
            )

            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("Village Delivery Address") },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { onCopySmsText(itemsText, address) },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Copy SMS", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { if (itemsText.isNotBlank()) onSendAndSave(itemsText, address) },
                    enabled = itemsText.isNotBlank(),
                    modifier = Modifier.weight(1.3f).height(48.dp).testTag("offline_sms_send_btn"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = WarmAmber, contentColor = Color.White)
                ) {
                    Icon(Icons.Filled.Sms, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Send SMS & Save", fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CscApplySheet(
    service: CscService,
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSubmit: (
        applicantName: String,
        mobile: String,
        village: String,
        referenceNo: String,
        documentLabel: String
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var applicantName by remember(profile.displayName) { mutableStateOf(profile.displayName) }
    var mobile by remember(profile.mobile) { mutableStateOf(profile.mobile) }
    var village by remember { mutableStateOf(CatalogData.villageOptions.first()) }
    var referenceNo by remember { mutableStateOf("") }
    var attachedUri by remember { mutableStateOf<Uri?>(null) }

    val docPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) attachedUri = uri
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
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(service.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
                    Text("Fee: ${service.fee} • Time: ${service.eta}", style = MaterialTheme.typography.labelMedium, color = BrandBlue, fontWeight = FontWeight.Bold)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close CSC form")
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Required Docs: ${service.docs}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(10.dp)
                )
            }

            OutlinedTextField(
                value = applicantName,
                onValueChange = { applicantName = it },
                label = { Text("Applicant Full Name") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("csc_applicant_name_input")
            )

            OutlinedTextField(
                value = mobile,
                onValueChange = { mobile = it.filter { ch -> ch.isDigit() }.take(10) },
                label = { Text("Mobile Number") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Text("Select Village", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CatalogData.villageOptions.forEach { v ->
                    val selected = v == village
                    Surface(
                        onClick = { village = v },
                        shape = CircleShape,
                        color = if (selected) BrandBlue else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, if (selected) BrandBlue else MaterialTheme.colorScheme.outline)
                    ) {
                        Text(
                            text = v,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            OutlinedTextField(
                value = referenceNo,
                onValueChange = { referenceNo = it },
                label = { Text("Gat No. / Consumer No. / Aadhaar Last 4 Digits") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("csc_ref_input")
            )

            OutlinedButton(
                onClick = {
                    docPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                modifier = Modifier.fillMaxWidth().height(46.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = if (attachedUri != null) Icons.Filled.CheckCircle else Icons.Filled.UploadFile,
                    contentDescription = null,
                    tint = if (attachedUri != null) CashbackEmerald else BrandBlue,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (attachedUri != null) "Document Photo Attached (Tap to Change)" else "Attach Document Photo (Optional)",
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = {
                    onSubmit(
                        applicantName,
                        mobile,
                        village,
                        referenceNo,
                        if (attachedUri != null) "Photo Attached via Picker" else "At Counter"
                    )
                },
                enabled = applicantName.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("csc_submit_token_btn"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
            ) {
                Text("Submit & Generate CSC Token", fontWeight = FontWeight.Black)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfoLegalSheet(
    topicKey: String,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val (title, body) = when (topicKey) {
        "about" -> "About Goal Gondia" to
            "Goal Gondia is your trusted Online + Offline Kirana Store, CSC Digital Seva Center, and Gemini AI Sahayak serving Mehatakheda, Kadikasa, Deori, and Gondia villages.\n\n" +
            "Shop Address:\n$SHOP_FULL_ADDRESS\n\n" +
            "• ₹5 to ₹200 genuine branded Kirana packs (Tata Agni, Everest Masala, Parle-G, Fortune/Saffola Oil, Darjan 12-pcs wholesale soaps).\n" +
            "• Online App + Offline SMS ordering ($SHOP_SMS_NUMBER).\n" +
            "• Transparent ₹10 minimum cashback redemption via Cart or Shop Cashback Vouchers."
        "privacy" -> "Privacy Policy" to
            "Goal Gondia uses Mobile OTP verification and Firebase Firestore strictly to store your own customer profile, Kirana order tracking, wallet cashback passbook, shop vouchers, and CSC seva tokens securely under your authenticated account.\n\n" +
            "• Document & Parchi photos are selected via the zero-permission Android Photo Picker and are never uploaded to public storage.\n" +
            "• We never sell or share your personal village contact details with third-party advertisers."
        "terms" -> "Terms & Conditions" to
            "1. Kirana product prices and Darjan wholesale rates apply as displayed at order placement.\n" +
            "2. Coupon cashback credits to your Goal Gondia Wallet once an order reaches Step 5 (Delivered).\n" +
            "3. Wallet redemption requires a minimum ₹10 balance (usable in Cart or as a Shop Cashback Code for Hand Cash / Kirana Saman at counter).\n" +
            "4. CSC Digital Seva fees reflect standard counter service charges; printed receipts are issued at Goal Gondia Kendra."
        else -> "Customer Declaration" to
            "By placing a Kirana order or submitting a CSC Digital Seva application through Goal Gondia, you confirm that your village address, contact mobile number, and reference details are accurate for timely delivery and document processing at Goal Gondia Kirana & CSC Center ($SHOP_FULL_ADDRESS)."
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
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close")
                }
            }
            Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Got It", fontWeight = FontWeight.Bold)
            }
        }
    }
}
