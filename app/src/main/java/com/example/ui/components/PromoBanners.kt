package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandIndigo
import com.example.ui.theme.BrandYellow
import com.example.ui.theme.CashbackEmerald
import com.example.ui.theme.WarmAmber

@Composable
fun FlashDealStripBanner(
    onOpenAi: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onOpenAi,
        modifier = modifier
            .fillMaxWidth()
            .testTag("flash_deal_banner"),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF0F172A),
        border = BorderStroke(1.dp, BrandYellow.copy(alpha = 0.55f)),
        shadowElevation = 3.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(BrandYellow),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = Color(0xFF0F172A),
                        modifier = Modifier.size(19.dp)
                    )
                }
                Column {
                    Text(
                        text = "AI SMART COMBO & CASHBACK OFFER",
                        color = BrandYellow,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = "Ask Gemini AI for ₹40 Mini Pack or +₹10 Coupons!",
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.width(6.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Open AI Sahayak",
                tint = BrandYellow,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun InterleavedSpotlightBanner(
    badge: String,
    title: String,
    subtitle: String,
    ctaLabel: String,
    icon: ImageVector,
    startColor: Color,
    endColor: Color,
    ctaBg: Color = BrandYellow,
    ctaTextColor: Color = Color(0xFF0F172A),
    testTagName: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.horizontalGradient(listOf(startColor, endColor)))
            .clickable { onClick() }
            .testTag(testTagName)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.12f),
                radius = size.height * 0.72f,
                center = Offset(size.width * 0.94f, size.height * 0.18f)
            )
            drawCircle(
                color = Color.Black.copy(alpha = 0.12f),
                radius = size.height * 0.52f,
                center = Offset(size.width * 0.82f, size.height * 0.95f)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.25f)
                ) {
                    Text(
                        text = badge,
                        color = BrandYellow,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.4.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = title,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    color = Color.White.copy(alpha = 0.92f),
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ctaBg,
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = ctaLabel,
                            color = ctaTextColor,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Black
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = ctaTextColor,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.width(12.dp))

            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(30.dp)
                )
            }
        }
    }
}

@Composable
fun MidParchiScannerBanner(
    onOpenParchiScan: () -> Unit,
    modifier: Modifier = Modifier
) {
    InterleavedSpotlightBanner(
        badge = "GEMINI VISION AI • 1-TAP CART",
        title = "Handwritten Kirana Parchi? Scan & Order!",
        subtitle = "Snap your paper grocery list — AI reads every item and adds it straight to your Tokri.",
        ctaLabel = "Scan Parchi Now",
        icon = Icons.Filled.CameraAlt,
        startColor = Color(0xFF047857),
        endColor = Color(0xFF0D9488),
        testTagName = "mid_banner_parchi",
        onClick = onOpenParchiScan,
        modifier = modifier
    )
}

@Composable
fun MidCouponCashbackBanner(
    onOpenWalletOrCoupon: () -> Unit,
    modifier: Modifier = Modifier
) {
    InterleavedSpotlightBanner(
        badge = "COUPONS: AGNI5 • OIL5PLUS • GONDIA10",
        title = "Unlock Extra +₹10 Cashback & Darjan Savings!",
        subtitle = "Redeem Wallet Cashback in Cart or as Hand Cash / Kirana Saman at Goal Gondia Counter.",
        ctaLabel = "View Wallet & Coupons",
        icon = Icons.Filled.LocalOffer,
        startColor = Color(0xFFEA580C),
        endColor = Color(0xFFD97706),
        ctaBg = Color.White,
        ctaTextColor = Color(0xFF9A3412),
        testTagName = "mid_banner_coupons",
        onClick = onOpenWalletOrCoupon,
        modifier = modifier
    )
}

@Composable
fun MidOfflineSmsBanner(
    onOpenOfflineSms: () -> Unit,
    modifier: Modifier = Modifier
) {
    InterleavedSpotlightBanner(
        badge = "ZERO INTERNET NEEDED • VILLAGE READY",
        title = "Low Network? Order via Offline SMS!",
        subtitle = "Send your Kirana list directly to Goal Gondia Counter (9422104419) even without mobile data.",
        ctaLabel = "Send Offline SMS",
        icon = Icons.Filled.Sms,
        startColor = Color(0xFF312E81),
        endColor = BrandBlue,
        testTagName = "mid_banner_offline_sms",
        onClick = onOpenOfflineSms,
        modifier = modifier
    )
}

@Composable
fun BottomAiAndQrBanner(
    onOpenAi: () -> Unit,
    onOpenUpiQr: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.horizontalGradient(listOf(BrandIndigo, BrandBlue, Color(0xFF0284C7))))
            .padding(16.dp)
            .testTag("bottom_ai_qr_banner")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(shape = CircleShape, color = BrandYellow) {
                    Text(
                        text = "24x7 SMART VILLAGE HELP",
                        color = Color(0xFF0F172A),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
                Text(
                    text = "EN • हिंदी • मराठी",
                    color = Color(0xFFDBEAFE),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = "Need Help Choosing Ration or CSC Docs?",
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black
            )
            Text(
                text = "Chat with Goal Gondia Gemini AI Sahayak or pay directly at counter using verified UPI QR.",
                color = Color(0xFFE0F2FE),
                style = MaterialTheme.typography.bodySmall
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onOpenAi,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandYellow, contentColor = Color(0xFF0F172A)),
                    contentPadding = PaddingValues(vertical = 10.dp, horizontal = 8.dp)
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Ask AI", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black)
                }
                Button(
                    onClick = onOpenUpiQr,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.2f), contentColor = Color.White),
                    contentPadding = PaddingValues(vertical = 10.dp, horizontal = 8.dp)
                ) {
                    Icon(Icons.Filled.QrCode2, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Scan UPI QR", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black)
                }
            }
        }
    }
}
