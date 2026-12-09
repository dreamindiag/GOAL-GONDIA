package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.AppStrings
import com.example.data.CatalogData
import com.example.data.CscService
import com.example.data.CscToken
import com.example.data.KiranaOrder
import com.example.data.SHOP_FULL_ADDRESS
import com.example.data.ShopVoucher
import com.example.data.UserProfile
import com.example.data.WalletLedgerEntry
import com.example.ui.components.BottomAiAndQrBanner
import com.example.ui.components.CouponTicketBadge
import com.example.ui.theme.AlertRose
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandYellow
import com.example.ui.theme.CashbackEmerald
import com.example.ui.theme.WarmAmber
import com.example.viewmodel.DataUiState

@Composable
fun CscScreen(
    cscTokensState: DataUiState<List<CscToken>>,
    onOpenService: (CscService) -> Unit,
    onShareToken: (CscToken) -> Unit,
    onOpenAi: () -> Unit,
    onOpenUpiQr: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 140.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "csc_hero") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFF1E1B4B), Color(0xFF1E40AF))))
                    .padding(16.dp)
            ) {
                Column {
                    Surface(shape = CircleShape, color = BrandYellow) {
                        Text(
                            text = "ZERO EXTERNAL LINKS • IN-APP TOKENS",
                            color = Color(0xFF0F172A),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "CSC Digital Seva Kendra",
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = SHOP_FULL_ADDRESS,
                        color = Color(0xFFBFDBFE),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        item(key = "csc_grid") {
            CscServicesGrid(onOpenService = onOpenService)
        }

        item(key = "csc_mid_banner") {
            BottomAiAndQrBanner(
                onOpenAi = onOpenAi,
                onOpenUpiQr = onOpenUpiQr
            )
        }

        item(key = "csc_tokens") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "My CSC Seva Tokens & Status",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    when (cscTokensState) {
                        is DataUiState.Loading -> CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        is DataUiState.Error -> Text(
                            text = cscTokensState.message,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                        is DataUiState.Success -> {
                            if (cscTokensState.data.isEmpty()) {
                                Text(
                                    text = "No CSC applications submitted yet. Tap any service above to apply inside the app.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                cscTokensState.data.forEach { token ->
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                                    ) {
                                        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = token.tokenCode,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Black
                                                )
                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Surface(
                                                        onClick = { onShareToken(token) },
                                                        shape = CircleShape,
                                                        color = CashbackEmerald
                                                    ) {
                                                        Text(
                                                            text = "Share",
                                                            color = Color.White,
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Black,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                        )
                                                    }
                                                    Surface(shape = CircleShape, color = BrandBlue) {
                                                        Text(
                                                            text = token.status,
                                                            color = Color.White,
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = token.serviceTitle,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "${token.applicantName} • ${token.village} • ${token.referenceNo}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WalletScreen(
    profile: UserProfile,
    vouchersState: DataUiState<List<ShopVoucher>>,
    ledgerState: DataUiState<List<WalletLedgerEntry>>,
    onOpenUpiQr: () -> Unit,
    onSelectCoupon: (String) -> Unit,
    onCreateVoucher: (amount: Int, redeemChoice: String, onDone: () -> Unit) -> Unit,
    onShareVoucher: (ShopVoucher) -> Unit,
    onMarkVoucherRedeemed: (String) -> Unit
) {
    var voucherChoice by remember { mutableStateOf("HAND_CASH") }
    var voucherAmountText by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 140.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Wallet Hero Card
        item(key = "wallet_hero") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF047857), CashbackEmerald, Color(0xFF0D9488))))
                    .padding(18.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Goal Gondia Wallet Balance", color = Color(0xFFD1FAE5), style = MaterialTheme.typography.labelMedium)
                            Text(
                                text = "₹${profile.walletBalance}",
                                color = Color.White,
                                fontSize = 34.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.testTag("wallet_balance_amount")
                            )
                            Text(
                                text = "Wallet ID: ${profile.walletId}",
                                color = Color(0xFFD1FAE5),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.25f))
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Total Earned: ₹${profile.totalEarned}",
                            color = Color.White,
                            style = MaterialTheme.typography.labelLarge
                        )
                        Surface(
                            shape = CircleShape,
                            color = if (profile.walletBalance >= 10) BrandYellow else Color.White.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = if (profile.walletBalance >= 10) "Ready to Redeem (₹10+)" else "₹${10 - profile.walletBalance} more needed",
                                color = if (profile.walletBalance >= 10) Color(0xFF0F172A) else Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // 2. Instant UPI QR Card
        item(key = "wallet_upi") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("GPay • PhonePe • Paytm • BHIM QR", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                        Text(
                            text = "Scan QR directly at shop counter or pay for Kirana orders.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = onOpenUpiQr,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                        ) {
                            Icon(Icons.Filled.QrCode2, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Open QR Code", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Surface(
                        onClick = onOpenUpiQr,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(2.dp, BrandBlue),
                        color = Color.White,
                        modifier = Modifier.size(64.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.QrCode2, contentDescription = "Open UPI QR", tint = Color(0xFF0F172A), modifier = Modifier.size(44.dp))
                        }
                    }
                }
            }
        }

        // 3. Active Promo Coupons
        item(key = "wallet_coupons") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Active Cashback Coupons (Tap to Select)", style = MaterialTheme.typography.titleSmall)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CatalogData.promoCoupons.forEach { c ->
                            Surface(
                                onClick = { onSelectCoupon(c.code) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                border = BorderStroke(1.dp, CashbackEmerald)
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Text(c.code, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onTertiaryContainer)
                                    Text("+₹${c.bonus} Back", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onTertiaryContainer)
                                    Text("₹${c.minOrder}+ Order", fontSize = 9.sp, color = MaterialTheme.colorScheme.onTertiaryContainer)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Offline Shop Cashback Voucher Generator
        item(key = "wallet_voucher_gen") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(2.dp, WarmAmber.copy(alpha = 0.7f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.ConfirmationNumber, contentDescription = null, tint = WarmAmber)
                        Column {
                            Text("Generate Shop Cashback Code", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Show code at Goal Gondia counter to claim Hand Cash or Kirana Saman (Min ₹10).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        VoucherOptionCard(
                            title = "Hand Cash",
                            subtitle = "नकद पैसे",
                            selected = voucherChoice == "HAND_CASH",
                            onClick = { voucherChoice = "HAND_CASH" },
                            modifier = Modifier.weight(1f)
                        )
                        VoucherOptionCard(
                            title = "Kirana Saman",
                            subtitle = "राशन सामान",
                            selected = voucherChoice == "KIRANA_SAMAN",
                            onClick = { voucherChoice = "KIRANA_SAMAN" },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Amount (Min ₹10)", style = MaterialTheme.typography.labelLarge)
                        Text(
                            text = "Use Full Balance (₹${profile.walletBalance})",
                            color = CashbackEmerald,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.clickable {
                                voucherAmountText = profile.walletBalance.toString()
                            }
                        )
                    }

                    OutlinedTextField(
                        value = voucherAmountText,
                        onValueChange = { input -> voucherAmountText = input.filter { it.isDigit() }.take(5) },
                        placeholder = { Text("e.g. 10") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("voucher_amount_input"),
                        shape = RoundedCornerShape(14.dp)
                    )

                    Button(
                        onClick = {
                            val amt = voucherAmountText.toIntOrNull() ?: 0
                            onCreateVoucher(amt, voucherChoice) {
                                voucherAmountText = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("generate_voucher_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandYellow, contentColor = Color(0xFF0F172A))
                    ) {
                        Text("Generate Shop Cashback Code", fontWeight = FontWeight.Black)
                    }

                    // Existing Vouchers
                    if (vouchersState is DataUiState.Success && vouchersState.data.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Text("My Shop Redeem Vouchers", style = MaterialTheme.typography.labelLarge)
                        vouchersState.data.forEach { v ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = WarmAmber.copy(alpha = 0.10f),
                                border = BorderStroke(1.5.dp, WarmAmber)
                            ) {
                                Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFF0F172A)) {
                                            Text(
                                                text = if (v.status == "REDEEMED") "REDEEMED" else "ACTIVE VOUCHER",
                                                color = BrandYellow,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Black,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            if (v.status == "ACTIVE") {
                                                Surface(
                                                    onClick = { onMarkVoucherRedeemed(v.id) },
                                                    shape = CircleShape,
                                                    color = BrandBlue
                                                ) {
                                                    Text(
                                                        text = "Mark Claimed",
                                                        color = Color.White,
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                    )
                                                }
                                            }
                                            Surface(
                                                onClick = { onShareVoucher(v) },
                                                shape = CircleShape,
                                                color = CashbackEmerald
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                                ) {
                                                    Icon(Icons.Filled.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(11.dp))
                                                    Text("Share", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black)
                                                }
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text("SHOW AT SHOP COUNTER", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text(v.voucherCode, fontSize = 22.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("₹${v.amount}", fontSize = 22.sp, fontWeight = FontWeight.Black, color = CashbackEmerald)
                                            Text(
                                                text = if (v.redeemChoice == "HAND_CASH") "Hand Cash" else "Kirana Saman",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Wallet Passbook Ledger
        item(key = "wallet_ledger") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Wallet Cashback Passbook", style = MaterialTheme.typography.titleMedium)
                    when (ledgerState) {
                        is DataUiState.Loading -> CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        is DataUiState.Error -> Text(ledgerState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        is DataUiState.Success -> {
                            if (ledgerState.data.isEmpty()) {
                                Text("No passbook entries yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            } else {
                                ledgerState.data.forEachIndexed { idx, entry ->
                                    if (idx > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = entry.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        val isCredit = entry.entryType == "CREDIT"
                                        Text(
                                            text = "${if (isCredit) "+" else "−"}₹${entry.amount}",
                                            color = if (isCredit) CashbackEmerald else AlertRose,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Black
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VoucherOptionCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) CashbackEmerald.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) CashbackEmerald else MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun AccountScreen(
    strings: AppStrings,
    profile: UserProfile,
    language: AppLanguage,
    darkMode: Boolean,
    ordersState: DataUiState<List<KiranaOrder>>,
    onLanguageChange: (AppLanguage) -> Unit,
    onDarkModeChange: (Boolean) -> Unit,
    onSaveProfile: (name: String, mobile: String, address: String) -> Unit,
    onAdvanceOrderStep: (KiranaOrder) -> Unit,
    onOpenInfo: (String) -> Unit,
    onSignOut: () -> Unit
) {
    var editingProfile by remember { mutableStateOf(false) }
    var editName by remember(profile.displayName) { mutableStateOf(profile.displayName) }
    var editMobile by remember(profile.mobile) { mutableStateOf(profile.mobile) }
    var editAddress by remember(profile.villageAddress) { mutableStateOf(profile.villageAddress) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 140.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Customer Profile Card
        item(key = "acc_profile") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(BrandBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = profile.displayName.firstOrNull()?.uppercase() ?: "G",
                                color = Color.White,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(profile.displayName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
                            Text(
                                text = "${if (profile.mobile.isNotBlank()) "+91 ${profile.mobile} • " else ""}${profile.walletId}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Surface(shape = CircleShape, color = CashbackEmerald.copy(alpha = 0.14f)) {
                                Text(
                                    text = "Permanent Cloud Account (Online + Offline)",
                                    color = CashbackEmerald,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Surface(
                            onClick = { editingProfile = !editingProfile },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Edit, contentDescription = "Edit profile", modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    if (editingProfile) {
                        OutlinedTextField(
                            value = editName,
                            onValueChange = { editName = it },
                            label = { Text("Full Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = editMobile,
                            onValueChange = { editMobile = it.filter { ch -> ch.isDigit() }.take(10) },
                            label = { Text("10-Digit Village Mobile Number") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = editAddress,
                            onValueChange = { editAddress = it },
                            label = { Text("Village Delivery Address") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                onSaveProfile(editName, editMobile, editAddress)
                                editingProfile = false
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Save Profile")
                        }
                    }
                }
            }
        }

        // 2. App Settings (Language & Light/Dark Theme)
        item(key = "acc_settings") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(strings.settingsHeading, style = MaterialTheme.typography.titleMedium)
                    Text(strings.chooseLangLbl, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppLanguage.entries.forEach { lang ->
                            val selected = lang == language
                            Surface(
                                onClick = { onLanguageChange(lang) },
                                modifier = Modifier.weight(1f).testTag("settings_lang_${lang.code}"),
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) BrandBlue else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.5.dp, if (selected) BrandBlue else MaterialTheme.colorScheme.outline)
                            ) {
                                Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                                    Text(
                                        text = lang.nativeLabel,
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }

                    Text(strings.chooseThemeLbl, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            onClick = { onDarkModeChange(false) },
                            modifier = Modifier.weight(1f).testTag("settings_theme_light"),
                            shape = RoundedCornerShape(12.dp),
                            color = if (!darkMode) BrandBlue else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.5.dp, if (!darkMode) BrandBlue else MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.LightMode, contentDescription = null, tint = if (!darkMode) Color.White else MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Light", color = if (!darkMode) Color.White else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                        Surface(
                            onClick = { onDarkModeChange(true) },
                            modifier = Modifier.weight(1f).testTag("settings_theme_dark"),
                            shape = RoundedCornerShape(12.dp),
                            color = if (darkMode) BrandBlue else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.5.dp, if (darkMode) BrandBlue else MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.DarkMode, contentDescription = null, tint = if (darkMode) Color.White else MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Dark", color = if (darkMode) Color.White else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }

        // 3. A-to-Z 5-Step Live Kirana Orders Tracker
        item(key = "acc_orders") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("My Kirana Orders (5-Step Live Tracking)", style = MaterialTheme.typography.titleMedium)
                    when (ordersState) {
                        is DataUiState.Loading -> CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        is DataUiState.Error -> Text(ordersState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        is DataUiState.Success -> {
                            if (ordersState.data.isEmpty()) {
                                Text(
                                    text = "No Kirana orders placed yet. Add items from the Home store or send an Offline SMS Order!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                ordersState.data.forEach { order ->
                                    OrderTrackerCard(
                                        order = order,
                                        onAdvanceStep = { onAdvanceOrderStep(order) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. About Us & Legal Links
        item(key = "acc_legal") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column {
                    LegalRow("About Us (Mehatakheda, Kadikasa, Deori)") { onOpenInfo("about") }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    LegalRow("Privacy Policy") { onOpenInfo("privacy") }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    LegalRow("Terms & Conditions") { onOpenInfo("terms") }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    LegalRow("Customer Declaration") { onOpenInfo("declaration") }
                }
            }
        }

        // 5. Sign Out Button
        item(key = "acc_signout") {
            Button(
                onClick = onSignOut,
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("sign_out_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AlertRose, contentColor = Color.White)
            ) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(strings.logoutBtn, fontWeight = FontWeight.Black)
            }
        }
    }
}

@Composable
private fun OrderTrackerCard(
    order: KiranaOrder,
    onAdvanceStep: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(order.orderCode, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Black)
                val channelLabel = when (order.orderChannel) {
                    "OFFLINE_SMS" -> "Offline SMS"
                    "PARCHI_PHOTO" -> "Parchi Order"
                    else -> "Online App"
                }
                Surface(
                    shape = CircleShape,
                    color = if (order.orderChannel == "OFFLINE_SMS") BrandYellow else MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = channelLabel,
                        color = if (order.orderChannel == "OFFLINE_SMS") Color(0xFF0F172A) else MaterialTheme.colorScheme.onPrimaryContainer,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            Text(order.itemsSummary, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Text(
                text = "Bill: ₹${order.netPaid}${if (order.walletUsed > 0) " (Wallet −₹${order.walletUsed})" else ""} • Cashback: +₹${order.cashbackEarn}",
                style = MaterialTheme.typography.bodySmall,
                color = CashbackEmerald,
                fontWeight = FontWeight.Bold
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                CatalogData.orderFiveSteps.forEachIndexed { idx, stepLabel ->
                    val completed = idx <= order.step
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(if (completed) CashbackEmerald else MaterialTheme.colorScheme.outline),
                            contentAlignment = Alignment.Center
                        ) {
                            if (completed) {
                                Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                            } else {
                                Text("${idx + 1}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Text(
                            text = stepLabel,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = if (completed) FontWeight.Bold else FontWeight.Normal,
                            color = if (completed) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (order.step < 4) {
                Button(
                    onClick = onAdvanceStep,
                    modifier = Modifier.fillMaxWidth().height(42.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                ) {
                    val nextLabel = CatalogData.orderFiveSteps[(order.step + 1).coerceAtMost(4)]
                    Text("Simulate Next Step ($nextLabel) →", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            } else {
                CouponTicketBadge(
                    leftText = "Order Completed",
                    rightText = "Cashback Credited"
                )
            }
        }
    }
}

@Composable
private fun LegalRow(label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
    }
}
