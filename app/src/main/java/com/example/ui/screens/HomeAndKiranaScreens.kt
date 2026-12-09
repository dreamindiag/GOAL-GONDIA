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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppStrings
import com.example.data.CatalogData
import com.example.data.CscService
import com.example.data.KiranaCategory
import com.example.data.KiranaProduct
import com.example.data.PromoBanner
import com.example.data.SHOP_FULL_ADDRESS
import com.example.ui.components.BottomAiAndQrBanner
import com.example.ui.components.CouponTicketBadge
import com.example.ui.components.FlashDealStripBanner
import com.example.ui.components.MidCouponCashbackBanner
import com.example.ui.components.MidOfflineSmsBanner
import com.example.ui.components.MidParchiScannerBanner
import com.example.ui.components.ProductPackArtwork
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandYellow
import com.example.ui.theme.CashbackEmerald
import com.example.ui.theme.WarmAmber
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    strings: AppStrings,
    selectedCategory: String,
    searchQuery: String,
    cart: Map<String, Int>,
    onSelectCategory: (String) -> Unit,
    onAddProduct: (String, Int) -> Unit,
    onChangeQty: (String, Int) -> Unit,
    onOpenProductDetail: (KiranaProduct) -> Unit,
    onShareProduct: (KiranaProduct) -> Unit,
    onOpenOfflineSms: () -> Unit,
    onOpenParchiScan: () -> Unit,
    onOpenUpiQr: () -> Unit,
    onShareApp: () -> Unit,
    onOpenCscService: (CscService) -> Unit,
    onOpenAi: () -> Unit,
    onOpenWallet: () -> Unit
) {
    val query = searchQuery.trim().lowercase()
    val visibleCategories = CatalogData.categories.filter { cat ->
        selectedCategory == "all" || cat.id == selectedCategory
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 140.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Top 5 Auto-Sliding Promo Banners + Category Chips
        item(key = "top_hero") {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 1.dp
            ) {
                Column(modifier = Modifier.padding(top = 10.dp, bottom = 10.dp)) {
                    AutoSlidingBannerPager(
                        banners = CatalogData.topBanners,
                        height = 140.dp,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            CategoryFilterChip(
                                label = "All (₹5-₹200)",
                                selected = selectedCategory == "all",
                                onClick = { onSelectCategory("all") },
                                testTag = "cat_chip_all"
                            )
                        }
                        items(CatalogData.categories, key = { it.id }) { cat ->
                            CategoryFilterChip(
                                label = cat.chipLabel,
                                selected = selectedCategory == cat.id,
                                onClick = { onSelectCategory(cat.id) },
                                testTag = "cat_chip_${cat.id}"
                            )
                        }
                    }
                }
            }
        }

        // 2. Quick Village Actions Row (Offline SMS, AI Parchi Photo, GPay/QR, WhatsApp Share)
        item(key = "quick_actions") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickActionTile(
                    icon = Icons.Filled.Sms,
                    title = "Offline SMS",
                    subtitle = "Bina Net",
                    accent = WarmAmber,
                    onClick = onOpenOfflineSms,
                    modifier = Modifier.weight(1f).testTag("quick_offline_sms")
                )
                QuickActionTile(
                    icon = Icons.Filled.CameraAlt,
                    title = "AI Parchi",
                    subtitle = "List Scan",
                    accent = BrandBlue,
                    onClick = onOpenParchiScan,
                    modifier = Modifier.weight(1f).testTag("quick_parchi_scan")
                )
                QuickActionTile(
                    icon = Icons.Filled.QrCode2,
                    title = "GPay / QR",
                    subtitle = "Scan & Pay",
                    accent = CashbackEmerald,
                    onClick = onOpenUpiQr,
                    modifier = Modifier.weight(1f).testTag("quick_upi_qr")
                )
                QuickActionTile(
                    icon = Icons.Filled.Share,
                    title = "WhatsApp",
                    subtitle = "Share App",
                    accent = Color(0xFF16A34A),
                    onClick = onShareApp,
                    modifier = Modifier.weight(1f).testTag("quick_whatsapp_share")
                )
            }
        }

        // 2b. Flash Deal AI Ticker Banner right below Quick Actions
        item(key = "home_flash_strip") {
            FlashDealStripBanner(
                onOpenAi = onOpenAi,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }

        // 3. Category-Wise Banners + Kirana Product Grids with Interleaved Mid-Feed Promo Banners
        var matchedAnyProduct = false
        var shownCategoryCount = 0
        visibleCategories.forEach { cat ->
            val catProducts = CatalogData.products.filter { p ->
                p.category == cat.id && (
                    query.isEmpty() ||
                        p.name.lowercase().contains(query) ||
                        p.unit.lowercase().contains(query) ||
                        cat.title.lowercase().contains(query)
                    )
            }
            if (catProducts.isNotEmpty()) {
                matchedAnyProduct = true
                shownCategoryCount++
                item(key = "cat_sec_${cat.id}") {
                    CategoryShowcaseSection(
                        category = cat,
                        products = catProducts,
                        cart = cart,
                        onAddProduct = onAddProduct,
                        onChangeQty = onChangeQty,
                        onOpenProductDetail = onOpenProductDetail,
                        onShareProduct = onShareProduct
                    )
                }

                // Interleaved promotional banners between category sections
                when (shownCategoryCount) {
                    2 -> item(key = "interleaved_parchi_banner") {
                        MidParchiScannerBanner(
                            onOpenParchiScan = onOpenParchiScan,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                    }
                    4 -> item(key = "interleaved_coupon_banner") {
                        MidCouponCashbackBanner(
                            onOpenWalletOrCoupon = onOpenWallet,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                    }
                    6 -> item(key = "interleaved_sms_banner") {
                        MidOfflineSmsBanner(
                            onOpenOfflineSms = onOpenOfflineSms,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                    }
                }
            }
        }

        if (!matchedAnyProduct) {
            item(key = "empty_search") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Storefront,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "No matching Kirana item found. Try searching Tata Agni, Everest, or Oil.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // 4. Middle 3 Auto-Sliding Offers Carousel
        item(key = "mid_offers") {
            Surface(color = MaterialTheme.colorScheme.surface) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Gaon Bachat Coupons, UPI QR & Offline SMS",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "3 Offers",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    AutoSlidingBannerPager(
                        banners = CatalogData.midBanners,
                        height = 112.dp
                    )
                }
            }
        }

        // 5. In-App CSC Digital Seva Section (Below 3 Banners — Zero External Links)
        item(key = "home_csc") {
            HomeCscSection(
                heading = strings.cscHeading,
                subtitle = strings.cscSub,
                onOpenService = onOpenCscService
            )
        }

        // 5b. Bottom AI Sahayak & UPI QR Spotlight Banner before Footer
        item(key = "home_bottom_ai_qr") {
            BottomAiAndQrBanner(
                onOpenAi = onOpenAi,
                onOpenUpiQr = onOpenUpiQr,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }

        // 6. Shop Address Footer
        item(key = "footer") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFF0F172A),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "GOAL GONDIA KIRANA & CSC CENTER",
                        color = BrandYellow,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Black
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = SHOP_FULL_ADDRESS,
                        color = Color(0xFFCBD5E1),
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Online + Offline SMS Kirana, Gemini AI Sahayak & Digital Seva",
                        color = Color(0xFF94A3B8),
                        style = MaterialTheme.typography.labelSmall,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun KiranaCatalogScreen(
    searchQuery: String,
    cart: Map<String, Int>,
    onAddProduct: (String, Int) -> Unit,
    onChangeQty: (String, Int) -> Unit,
    onOpenProductDetail: (KiranaProduct) -> Unit,
    onShareProduct: (KiranaProduct) -> Unit,
    onOpenOfflineSms: () -> Unit,
    onOpenParchiScan: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenAi: () -> Unit
) {
    val query = searchQuery.trim().lowercase()
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 12.dp, bottom = 140.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "kirana_header") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.horizontalGradient(listOf(BrandBlue, Color(0xFF4338CA))))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "All Kirana Categories (₹5 – ₹200)",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "Tata Agni, Everest Masala, Darjan Sabun, Oil & Mini Packs",
                            color = Color(0xFFDBEAFE),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = onOpenOfflineSms,
                        colors = ButtonDefaults.buttonColors(containerColor = BrandYellow, contentColor = Color(0xFF0F172A)),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text("SMS Order", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Black)
                    }
                }
            }
        }

        item(key = "kirana_flash_banner") {
            FlashDealStripBanner(
                onOpenAi = onOpenAi,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }

        var kiranaShown = 0
        CatalogData.categories.forEach { cat ->
            val items = CatalogData.products.filter { p ->
                p.category == cat.id && (
                    query.isEmpty() ||
                        p.name.lowercase().contains(query) ||
                        p.unit.lowercase().contains(query) ||
                        cat.title.lowercase().contains(query)
                    )
            }
            if (items.isNotEmpty()) {
                kiranaShown++
                item(key = "full_cat_${cat.id}") {
                    CategoryShowcaseSection(
                        category = cat,
                        products = items,
                        cart = cart,
                        onAddProduct = onAddProduct,
                        onChangeQty = onChangeQty,
                        onOpenProductDetail = onOpenProductDetail,
                        onShareProduct = onShareProduct
                    )
                }
                when (kiranaShown) {
                    2 -> item(key = "kirana_mid_parchi") {
                        MidParchiScannerBanner(
                            onOpenParchiScan = onOpenParchiScan,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                    }
                    4 -> item(key = "kirana_mid_coupon") {
                        MidCouponCashbackBanner(
                            onOpenWalletOrCoupon = onOpenWallet,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                    }
                    6 -> item(key = "kirana_mid_sms") {
                        MidOfflineSmsBanner(
                            onOpenOfflineSms = onOpenOfflineSms,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AutoSlidingBannerPager(
    banners: List<PromoBanner>,
    height: Dp,
    modifier: Modifier = Modifier
) {
    val pagerState = rememberPagerState(pageCount = { banners.size })
    LaunchedEffect(banners.size) {
        while (true) {
            delay(3800)
            val next = (pagerState.currentPage + 1) % banners.size
            pagerState.animateScrollToPage(next)
        }
    }

    Box(modifier = modifier.fillMaxWidth()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .clip(RoundedCornerShape(18.dp))
        ) { page ->
            val b = banners[page]
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.horizontalGradient(listOf(b.startColor, b.endColor)))
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(0.82f),
                    verticalArrangement = Arrangement.Center
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.25f)
                    ) {
                        Text(
                            text = b.badge,
                            color = BrandYellow,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = b.headline,
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = b.subtitle,
                        color = Color.White.copy(alpha = 0.9f),
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.28f),
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(54.dp)
                )
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            repeat(banners.size) { idx ->
                val active = idx == pagerState.currentPage
                Box(
                    modifier = Modifier
                        .height(5.dp)
                        .width(if (active) 18.dp else 6.dp)
                        .clip(CircleShape)
                        .background(if (active) Color.White else Color.White.copy(alpha = 0.5f))
                )
            }
        }
    }
}

@Composable
private fun CategoryFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) BrandBlue else MaterialTheme.colorScheme.surfaceVariant,
        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.testTag(testTag)
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
        )
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.height(5.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                text = subtitle,
                fontSize = 9.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CategoryShowcaseSection(
    category: KiranaCategory,
    products: List<KiranaProduct>,
    cart: Map<String, Int>,
    onAddProduct: (String, Int) -> Unit,
    onChangeQty: (String, Int) -> Unit,
    onOpenProductDetail: (KiranaProduct) -> Unit,
    onShareProduct: (KiranaProduct) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Category Gradient Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.horizontalGradient(listOf(category.startColor, category.endColor)))
                    .padding(12.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth(0.86f)) {
                    Surface(shape = CircleShape, color = Color.Black.copy(alpha = 0.24f)) {
                        Text(
                            text = category.bannerBadge,
                            color = BrandYellow,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = category.bannerHeadline,
                        color = Color.White,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = category.bannerSub,
                        color = Color.White.copy(alpha = 0.9f),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = category.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${products.size} Items",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(10.dp))

            // 2-Column Product Grid
            val rows = products.chunked(2)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                rows.forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { product ->
                            ProductCard(
                                product = product,
                                qtyInCart = cart[product.id] ?: 0,
                                onAdd = { qty -> onAddProduct(product.id, qty) },
                                onChangeQty = { delta -> onChangeQty(product.id, delta) },
                                onOpenDetail = { onOpenProductDetail(product) },
                                onShare = { onShareProduct(product) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductCard(
    product: KiranaProduct,
    qtyInCart: Int,
    onAdd: (Int) -> Unit,
    onChangeQty: (Int) -> Unit,
    onOpenDetail: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDarjanActive = product.isDarjanActive(qtyInCart)
    val displayRate = if (isDarjanActive && product.darjanPrice != null) {
        product.darjanPrice
    } else product.price.toDouble()
    val offPct = if (product.mrp > product.price) {
        (((product.mrp - product.price).toFloat() / product.mrp) * 100).roundToInt()
    } else 0

    Card(
        modifier = modifier.testTag("product_card_${product.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(verticalArrangement = Arrangement.SpaceBetween) {
            Column(modifier = Modifier.clickable { onOpenDetail() }) {
                Box {
                    ProductPackArtwork(art = product.art, height = 94.dp)

                    if (product.cashback > 0) {
                        Surface(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(6.dp),
                            shape = RoundedCornerShape(6.dp),
                            color = CashbackEmerald
                        ) {
                            Text(
                                text = "+₹${product.cashback} Back",
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    } else if (product.darjanQty != null && product.darjanPrice != null) {
                        Surface(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(6.dp),
                            shape = RoundedCornerShape(6.dp),
                            color = BrandYellow
                        ) {
                            Text(
                                text = "12 Pcs: ₹${product.darjanPrice.toInt()}/pc",
                                color = Color(0xFF0F172A),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    // WhatsApp Share Icon Button
                    Surface(
                        onClick = onShare,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(28.dp),
                        shape = CircleShape,
                        color = CashbackEmerald
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Share,
                                contentDescription = "Share ${product.name}",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    // Rating Pill
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(6.dp),
                        shape = RoundedCornerShape(6.dp),
                        color = Color.White.copy(alpha = 0.94f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = WarmAmber,
                                modifier = Modifier.size(10.dp)
                            )
                            Text(
                                text = product.rating,
                                color = Color(0xFF0F172A),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        minLines = 2
                    )
                    Text(
                        text = product.unit,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        val rateStr = if (displayRate % 1.0 == 0.0) "₹${displayRate.toInt()}" else "₹$displayRate"
                        Text(
                            text = rateStr,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (product.mrp > product.price) {
                            Text(
                                text = "₹${product.mrp}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textDecoration = TextDecoration.LineThrough
                            )
                        }
                        if (offPct > 0) {
                            Text(
                                text = "$offPct% off",
                                style = MaterialTheme.typography.labelSmall,
                                color = CashbackEmerald,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    if (product.cashback > 0) {
                        Spacer(Modifier.height(6.dp))
                        CouponTicketBadge(
                            leftText = product.couponTag,
                            rightText = "+₹${product.cashback}/pc"
                        )
                    } else if (product.darjanQty != null && product.darjanPrice != null) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "1 Darjan (12) = ₹${(product.darjanPrice * 12).roundToInt()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(start = 10.dp, end = 10.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (qtyInCart == 0) {
                    OutlinedButton(
                        onClick = { onAdd(1) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(36.dp)
                            .testTag("add_btn_${product.id}"),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(
                            text = "+ Add",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Black
                        )
                    }
                    if (product.darjanQty != null) {
                        Button(
                            onClick = { onAdd(12) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(34.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrandYellow,
                                contentColor = Color(0xFF0F172A)
                            ),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(
                                text = "+1 Darjan (12 Pcs)",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = BrandBlue,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(38.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clickable { onChangeQty(-1) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Remove, contentDescription = "Decrease quantity", tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                            Text(
                                text = if (isDarjanActive) "$qtyInCart Darjan" else "$qtyInCart",
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Black
                            )
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clickable { onChangeQty(1) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "Increase quantity", tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HomeCscSection(
    heading: String,
    subtitle: String,
    onOpenService: (CscService) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFF1E1B4B), Color(0xFF1D4ED8))))
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Surface(shape = CircleShape, color = BrandYellow) {
                            Text(
                                text = "DIGITAL SEVA • 100% IN-APP",
                                color = Color(0xFF0F172A),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = heading,
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = subtitle,
                            color = Color(0xFFBFDBFE),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Icon(
                        imageVector = Icons.Filled.AccountBalance,
                        contentDescription = null,
                        tint = BrandYellow,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            CscServicesGrid(onOpenService = onOpenService)
        }
    }
}

@Composable
fun CscServicesGrid(onOpenService: (CscService) -> Unit) {
    val rows = CatalogData.cscServices.chunked(2)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        rows.forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { service ->
                    Surface(
                        onClick = { onOpenService(service) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("csc_card_${service.id}"),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocalOffer,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                ) {
                                    Text(
                                        text = service.fee,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = service.title,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                minLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = service.eta,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Apply →",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}
