package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ProductArtType
import com.example.data.SHOP_UPI_ID
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandYellow
import com.example.ui.theme.CashbackEmerald

private data class PackStyle(
    val bgStart: Color,
    val bgEnd: Color,
    val packColor: Color,
    val badgeColor: Color,
    val badgeText: Color,
    val topLabel: String,
    val mainLabel: String,
    val subLabel: String,
    val isSoapBar: Boolean = false
)

private fun styleFor(art: ProductArtType): PackStyle = when (art) {
    ProductArtType.AGNI -> PackStyle(
        Color(0xFFFEE2E2), Color(0xFFFEF3C7), Color(0xFFDC2626), BrandYellow, Color(0xFF1E3A8A),
        "TATA TEA", "AGNI", "STRONG LEAF"
    )
    ProductArtType.RED_LABEL -> PackStyle(
        Color(0xFFFFE4E6), Color(0xFFFEE2E2), Color(0xFFB91C1C), Color(0xFFFACC15), Color(0xFF7F1D1D),
        "BROOKE BOND", "RED LABEL", "NATURAL CARE"
    )
    ProductArtType.EVEREST_RED -> PackStyle(
        Color(0xFFFEE2E2), Color(0xFFFFEDD5), Color(0xFFEF4444), BrandYellow, Color(0xFFB91C1C),
        "EVEREST", "TIKHALAL", "CHILLI"
    )
    ProductArtType.EVEREST_HALDI -> PackStyle(
        Color(0xFFFEF9C3), Color(0xFFFEF3C7), Color(0xFFF59E0B), Color(0xFFDC2626), Color.White,
        "EVEREST", "HALDI", "TURMERIC"
    )
    ProductArtType.EVEREST_GARAM -> PackStyle(
        Color(0xFFFEF3C7), Color(0xFFFFEDD5), Color(0xFF7C2D12), BrandYellow, Color(0xFF7C2D12),
        "EVEREST", "GARAM", "MASALA"
    )
    ProductArtType.PARLE_G -> PackStyle(
        Color(0xFFFEF9C3), Color(0xFFFEF3C7), Color(0xFFFACC15), Color(0xFFDC2626), Color.White,
        "PARLE-G", "GLUCO", "BISCUIT", isSoapBar = true
    )
    ProductArtType.SHAMPOO -> PackStyle(
        Color(0xFFE0F2FE), Color(0xFFDBEAFE), Color(0xFF0284C7), Color(0xFFBAE6FD), Color(0xFF0C4A6E),
        "CLINIC", "PLUS+", "5 SACHETS"
    )
    ProductArtType.OIL_FORTUNE -> PackStyle(
        Color(0xFFFEF3C7), Color(0xFFFEF9C3), Color(0xFFF59E0B), Color(0xFFFEF08A), Color(0xFF92400E),
        "SUNLITE", "FORTUNE", "REFINED OIL"
    )
    ProductArtType.OIL_SAFFOLA -> PackStyle(
        Color(0xFFFEF3C7), Color(0xFFFFEDD5), Color(0xFFEAB308), Color(0xFF1E3A8A), Color.White,
        "SAFFOLA", "GOLD", "HEART CARE"
    )
    ProductArtType.SOAP_LUX -> PackStyle(
        Color(0xFFFCE7F3), Color(0xFFFFE4E6), Color(0xFFEC4899), Color.White, Color(0xFFBE185D),
        "CREAMY", "LUX", "SOFT GLOW", isSoapBar = true
    )
    ProductArtType.SOAP_LIFEBUOY -> PackStyle(
        Color(0xFFFFE4E6), Color(0xFFFEE2E2), Color(0xFFDC2626), Color.White, Color(0xFF991B1B),
        "TOTAL 10", "LIFEBUOY", "GERM CARE", isSoapBar = true
    )
    ProductArtType.SOAP_DETTOL -> PackStyle(
        Color(0xFFD1FAE5), Color(0xFFCCFBF1), Color(0xFF059669), Color.White, Color(0xFF065F46),
        "ORIGINAL", "DETTOL", "HYGIENE", isSoapBar = true
    )
    ProductArtType.SOAP_SANTOOR -> PackStyle(
        Color(0xFFFFEDD5), Color(0xFFFEF3C7), Color(0xFFEA580C), Color(0xFFFEF08A), Color(0xFF9A3412),
        "SANDAL", "SANTOOR", "HALDI", isSoapBar = true
    )
    ProductArtType.SOAP_RIN -> PackStyle(
        Color(0xFFDBEAFE), Color(0xFFE0F2FE), Color(0xFF1D4ED8), BrandYellow, Color(0xFF1E3A8A),
        "BRIGHT", "RIN", "BAR", isSoapBar = true
    )
    ProductArtType.COLGATE -> PackStyle(
        Color(0xFFFEE2E2), Color(0xFFFCE7F3), Color(0xFFDC2626), Color.White, Color(0xFFDC2626),
        "STRONG", "Colgate", "TEETH", isSoapBar = true
    )
    ProductArtType.MAGGI -> PackStyle(
        Color(0xFFFEF9C3), Color(0xFFFEF3C7), Color(0xFFFACC15), Color(0xFFDC2626), BrandYellow,
        "2-MIN", "Maggi", "MASALA"
    )
    ProductArtType.ATTA -> PackStyle(
        Color(0xFFFEF3C7), Color(0xFFFFEDD5), Color(0xFFB45309), Color(0xFFFDE68A), Color(0xFF78350F),
        "AASHIRVAAD", "ATTA", "CHAKKI"
    )
    ProductArtType.DAL -> PackStyle(
        Color(0xFFFEF9C3), Color(0xFFFEF3C7), Color(0xFFD97706), Color(0xFFFEF08A), Color(0xFF78350F),
        "SHUDH", "TOOR DAL", "UNPOLISHED"
    )
    ProductArtType.SALT -> PackStyle(
        Color(0xFFDBEAFE), Color(0xFFE0E7FF), Color(0xFF1E40AF), BrandYellow, Color(0xFF1E3A8A),
        "TATA", "SALT", "IODIZED"
    )
    ProductArtType.SUGAR -> PackStyle(
        Color(0xFFE0F2FE), Color(0xFFDBEAFE), Color(0xFF0284C7), Color.White, Color(0xFF0369A1),
        "CRYSTAL", "SHAKKAR", "PURE WHITE"
    )
}

@Composable
fun ProductPackArtwork(
    art: ProductArtType,
    modifier: Modifier = Modifier,
    height: Dp = 96.dp
) {
    val st = styleFor(art)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(Brush.linearGradient(listOf(st.bgStart, st.bgEnd))),
        contentAlignment = Alignment.Center
    ) {
        val packWidth = if (st.isSoapBar) 88.dp else 64.dp
        val packHeight = if (st.isSoapBar) 54.dp else 72.dp
        Column(
            modifier = Modifier
                .size(width = packWidth, height = packHeight)
                .clip(RoundedCornerShape(if (st.isSoapBar) 14.dp else 10.dp))
                .background(st.packColor)
                .border(1.5.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(if (st.isSoapBar) 14.dp else 10.dp))
                .padding(horizontal = 4.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(4.dp))
                    .background(st.badgeColor)
                    .padding(vertical = 1.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = st.topLabel,
                    color = st.badgeText,
                    fontSize = 7.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1
                )
            }
            Text(
                text = st.mainLabel,
                color = if (st.packColor == Color(0xFFFACC15)) Color(0xFF713F12) else Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                maxLines = 1
            )
            Text(
                text = st.subLabel,
                color = if (st.packColor == Color(0xFFFACC15)) Color(0xFF92400E) else Color.White.copy(alpha = 0.9f),
                fontSize = 6.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
fun CouponTicketBadge(
    leftText: String,
    rightText: String,
    modifier: Modifier = Modifier
) {
    val containerColor = MaterialTheme.colorScheme.tertiaryContainer
    val contentColor = MaterialTheme.colorScheme.onTertiaryContainer
    val strokeColor = MaterialTheme.colorScheme.tertiary

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(containerColor)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawRoundRect(
                color = strokeColor,
                cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                style = Stroke(
                    width = 1.4.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f), 0f)
                )
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = leftText,
                color = contentColor,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = rightText,
                color = contentColor,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Black
            )
        }
    }
}

@Composable
fun UpiBrandLogosRow(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        UpiBrandChip(
            modifier = Modifier.weight(1f),
            badgeContent = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("G", color = Color(0xFF4285F4), fontWeight = FontWeight.Black, fontSize = 14.sp)
                    Text("Pay", color = Color(0xFF34A853), fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                }
            },
            label = "GPay"
        )
        UpiBrandChip(
            modifier = Modifier.weight(1f),
            badgeContent = {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF5F259F)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("पे", color = Color.White, fontWeight = FontWeight.Black, fontSize = 11.sp)
                }
            },
            label = "PhonePe"
        )
        UpiBrandChip(
            modifier = Modifier.weight(1f),
            badgeContent = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Pay", color = Color(0xFF002970), fontWeight = FontWeight.Black, fontSize = 11.sp)
                    Text("tm", color = Color(0xFF00BAF2), fontWeight = FontWeight.Black, fontSize = 11.sp)
                }
            },
            label = "Paytm"
        )
        UpiBrandChip(
            modifier = Modifier.weight(1f),
            badgeContent = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("BHIM", color = Color(0xFFEA580C), fontWeight = FontWeight.Black, fontSize = 9.sp)
                    Text("UPI", color = Color(0xFF059669), fontWeight = FontWeight.Black, fontSize = 9.sp)
                }
            },
            label = "BHIM"
        )
    }
}

@Composable
private fun UpiBrandChip(
    badgeContent: @Composable () -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(modifier = Modifier.height(22.dp), contentAlignment = Alignment.Center) {
                badgeContent()
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun GoalGondiaQrCodeCard(
    amountLabel: String? = null,
    modifier: Modifier = Modifier,
    qrSize: Dp = 172.dp
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(2.dp, BrandBlue),
        shadowElevation = 3.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(qrSize),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val cell = size.width / 15f
                    val dark = Color(0xFF0F172A)
                    // 3 Finder patterns
                    fun drawFinder(col: Int, row: Int) {
                        val x = col * cell
                        val y = row * cell
                        drawRoundRect(
                            color = dark,
                            topLeft = Offset(x, y),
                            size = Size(cell * 4, cell * 4),
                            cornerRadius = CornerRadius(cell * 0.6f, cell * 0.6f),
                            style = Stroke(width = cell * 0.7f)
                        )
                        drawRoundRect(
                            color = dark,
                            topLeft = Offset(x + cell * 1.1f, y + cell * 1.1f),
                            size = Size(cell * 1.8f, cell * 1.8f),
                            cornerRadius = CornerRadius(cell * 0.3f, cell * 0.3f)
                        )
                    }
                    drawFinder(0, 0)
                    drawFinder(11, 0)
                    drawFinder(0, 11)

                    // Deterministic QR data modules
                    val modules = listOf(
                        5 to 0, 7 to 0, 8 to 0, 9 to 0,
                        5 to 2, 6 to 2, 8 to 2, 9 to 3,
                        0 to 5, 1 to 5, 3 to 5, 3 to 6, 1 to 7, 2 to 8, 3 to 8,
                        11 to 5, 12 to 5, 13 to 5, 11 to 7, 13 to 7, 14 to 8,
                        5 to 11, 6 to 11, 8 to 11, 9 to 12, 5 to 13, 7 to 13, 8 to 14,
                        11 to 11, 12 to 11, 14 to 11, 11 to 13, 12 to 13, 13 to 13, 14 to 13, 12 to 14
                    )
                    modules.forEachIndexed { idx, (c, r) ->
                        val tint = when {
                            idx % 7 == 0 -> BrandBlue
                            idx % 11 == 0 -> CashbackEmerald
                            else -> dark
                        }
                        drawRect(
                            color = tint,
                            topLeft = Offset(c * cell, r * cell),
                            size = Size(cell * 0.9f, cell * 0.9f)
                        )
                    }
                }
                // Center Brand Badge
                Column(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(BrandBlue)
                        .border(2.dp, Color.White, RoundedCornerShape(12.dp)),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("GOAL", color = BrandYellow, fontSize = 10.sp, fontWeight = FontWeight.Black, lineHeight = 11.sp)
                    Text("GONDIA", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 10.sp)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "UPI ID: $SHOP_UPI_ID",
                color = Color(0xFF0F172A),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center
            )
            if (!amountLabel.isNullOrBlank()) {
                Text(
                    text = "Payable: $amountLabel",
                    color = CashbackEmerald,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}
