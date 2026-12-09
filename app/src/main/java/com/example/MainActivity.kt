package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ai.AiSahayakRepository
import com.example.data.AppLanguage
import com.example.data.AppLocalization
import com.example.data.AppPreferencesRepository
import com.example.data.CscService
import com.example.data.GoalGondiaRepository
import com.example.data.KiranaProduct
import com.example.data.SHOP_FULL_ADDRESS
import com.example.data.SHOP_UPI_ID
import com.example.data.UserPreferences
import com.example.data.UserProfile
import com.example.firebase.configureAppCheck
import com.example.ui.auth.AuthScreen
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.CscScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.KiranaCatalogScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.sheets.AiParchiScannerSheet
import com.example.ui.sheets.AiSahayakSheet
import com.example.ui.sheets.CartCheckoutSheet
import com.example.ui.sheets.CscApplySheet
import com.example.ui.sheets.InfoLegalSheet
import com.example.ui.sheets.OfflineSmsModalSheet
import com.example.ui.sheets.ProductDetailSheet
import com.example.ui.sheets.UpiQrModalSheet
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueDark
import com.example.ui.theme.BrandYellow
import com.example.ui.theme.CashbackEmerald
import com.example.ui.theme.GoalGondiaTheme
import com.example.ui.theme.WarmAmber
import com.example.util.ExternalIntents
import com.example.viewmodel.DataUiState
import com.example.viewmodel.GoalGondiaViewModel
import com.example.viewmodel.MainTab
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureAppCheck(this, intent)

        val prefsRepository = AppPreferencesRepository(applicationContext)

        setContent {
            val prefs by prefsRepository.preferencesFlow
                .collectAsStateWithLifecycle(initialValue = UserPreferences())
            val rootScope = rememberCoroutineScope()

            GoalGondiaTheme(
                darkTheme = prefs.darkMode,
                useDevanagari = prefs.language != AppLanguage.EN
            ) {
                val activeMobile = prefs.loggedInMobile
                if (activeMobile.length != 10) {
                    AuthScreen(
                        language = prefs.language,
                        darkMode = prefs.darkMode,
                        onLanguageChange = { lang ->
                            rootScope.launch { prefsRepository.setLanguage(lang) }
                        },
                        onToggleTheme = {
                            rootScope.launch { prefsRepository.setDarkMode(!prefs.darkMode) }
                        },
                        onAuthSuccess = { verifiedMobile ->
                            rootScope.launch { prefsRepository.setLoggedInMobile(verifiedMobile) }
                        }
                    )
                } else {
                    key(activeMobile) {
                        val appContext = applicationContext
                        val vm: GoalGondiaViewModel = viewModel(
                            key = activeMobile,
                            factory = viewModelFactory {
                                initializer {
                                    GoalGondiaViewModel(
                                        repository = GoalGondiaRepository(appContext, activeMobile),
                                        aiRepository = AiSahayakRepository(),
                                        prefsRepository = prefsRepository
                                    )
                                }
                            }
                        )
                        GoalGondiaAppShell(
                            viewModel = vm,
                            onSignedOut = {
                                rootScope.launch { prefsRepository.clearSession() }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GoalGondiaAppShell(
    viewModel: GoalGondiaViewModel,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }

    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val strings = remember(prefs.language) { AppLocalization.strings(prefs.language) }
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val cart by viewModel.cart.collectAsStateWithLifecycle()
    val appliedCoupon by viewModel.appliedCoupon.collectAsStateWithLifecycle()
    val simulatedOffline by viewModel.simulatedOffline.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val ordersState by viewModel.ordersState.collectAsStateWithLifecycle()
    val ledgerState by viewModel.ledgerState.collectAsStateWithLifecycle()
    val vouchersState by viewModel.vouchersState.collectAsStateWithLifecycle()
    val cscTokensState by viewModel.cscTokensState.collectAsStateWithLifecycle()

    val aiMessages by viewModel.aiMessages.collectAsStateWithLifecycle()
    val aiStreamingText by viewModel.aiStreamingText.collectAsStateWithLifecycle()
    val aiLoading by viewModel.aiLoading.collectAsStateWithLifecycle()
    val parchiScanState by viewModel.parchiScanState.collectAsStateWithLifecycle()

    val profile = (profileState as? DataUiState.Success)?.data ?: UserProfile()
    val cartSummary = remember(cart, appliedCoupon) {
        viewModel.computeCartSummary(cart, appliedCoupon)
    }

    // Modal Sheet states
    var detailProduct by remember { mutableStateOf<KiranaProduct?>(null) }
    var showCartSheet by remember { mutableStateOf(false) }
    var showAiSheet by remember { mutableStateOf(false) }
    var showParchiSheet by remember { mutableStateOf(false) }
    var showUpiQrSheet by remember { mutableStateOf(false) }
    var showOfflineSmsSheet by remember { mutableStateOf(false) }
    var activeCscService by remember { mutableStateOf<CscService?>(null) }
    var infoTopic by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    // Back handling: close drawer or return to HOME tab
    BackHandler(enabled = drawerState.isOpen || activeTab != MainTab.HOME) {
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        } else {
            viewModel.selectTab(MainTab.HOME)
        }
    }

    val performSignOut: () -> Unit = {
        onSignedOut()
    }

    val shareAppMessage = "Goal Gondia Super App — ₹5 to ₹200 Kirana Store, Cashback Coupons, Gemini AI Sahayak, Offline SMS Orders & CSC Digital Seva!\nVisit: $SHOP_FULL_ADDRESS"

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .navigationBarsPadding()
                ) {
                    // Drawer Brand Header
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(BrandBlue, BrandBlueDark)))
                            .statusBarsPadding()
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "GOAL GONDIA PLUS",
                                color = BrandYellow,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = profile.displayName,
                                color = Color.White,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = "Wallet: ₹${profile.walletBalance} • ${profile.walletId}",
                                color = Color(0xFFDBEAFE),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    DrawerActionItem("AI Sahayak (Gemini)", Icons.Filled.AutoAwesome) {
                        scope.launch { drawerState.close() }
                        showAiSheet = true
                    }
                    DrawerActionItem("AI Parchi Photo Scanner", Icons.Filled.ShoppingBag) {
                        scope.launch { drawerState.close() }
                        showParchiSheet = true
                    }
                    DrawerActionItem("Offline SMS Order", Icons.Filled.Sms) {
                        scope.launch { drawerState.close() }
                        showOfflineSmsSheet = true
                    }
                    DrawerActionItem("GPay / PhonePe UPI QR", Icons.Filled.QrCode2) {
                        scope.launch { drawerState.close() }
                        showUpiQrSheet = true
                    }
                    DrawerActionItem("CSC Digital Seva Kendra", Icons.Filled.AccountBalance) {
                        scope.launch { drawerState.close() }
                        viewModel.selectTab(MainTab.CSC)
                    }
                    DrawerActionItem("Wallet & Shop Vouchers", Icons.Filled.AccountBalanceWallet) {
                        scope.launch { drawerState.close() }
                        viewModel.selectTab(MainTab.WALLET)
                    }
                    DrawerActionItem("Orders & Settings", Icons.Filled.Person) {
                        scope.launch { drawerState.close() }
                        viewModel.selectTab(MainTab.ACCOUNT)
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    DrawerActionItem("Share App on WhatsApp", Icons.Filled.Share) {
                        scope.launch { drawerState.close() }
                        ExternalIntents.openWhatsAppShare(context, shareAppMessage)
                    }
                    DrawerActionItem("About Goal Gondia", Icons.Filled.Info) {
                        scope.launch { drawerState.close() }
                        infoTopic = "about"
                    }
                    DrawerActionItem("Privacy Policy & Terms", Icons.Filled.Info) {
                        scope.launch { drawerState.close() }
                        infoTopic = "privacy"
                    }

                    Spacer(Modifier.weight(1f))
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    DrawerActionItem(strings.logoutBtn, Icons.AutoMirrored.Filled.ExitToApp) {
                        scope.launch { drawerState.close() }
                        performSignOut()
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    ) {
        Scaffold(
            contentWindowInsets = WindowInsets.navigationBars,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                GoalGondiaTopHeader(
                    searchQuery = searchQuery,
                    searchPlaceholder = strings.searchPlaceholder,
                    walletBalance = profile.walletBalance,
                    language = prefs.language,
                    darkMode = prefs.darkMode,
                    simulatedOffline = simulatedOffline,
                    onlineLabel = strings.onlineLabel,
                    offlineLabel = strings.offlineLabel,
                    offlineBanner = strings.offlineBanner,
                    onMenuClick = { scope.launch { drawerState.open() } },
                    onToggleOffline = viewModel::toggleSimulatedOffline,
                    onToggleTheme = viewModel::toggleDarkMode,
                    onCycleLanguage = viewModel::cycleLanguage,
                    onWalletClick = { viewModel.selectTab(MainTab.WALLET) },
                    onSearchChange = viewModel::updateSearch,
                    onQrClick = { showUpiQrSheet = true },
                    onAiClick = { showAiSheet = true }
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 4.dp
                ) {
                    val navItems = listOf(
                        Triple(MainTab.HOME, strings.navHome, Icons.Filled.Home),
                        Triple(MainTab.KIRANA, strings.navKirana, Icons.Filled.Storefront),
                        Triple(MainTab.CSC, strings.navCsc, Icons.Filled.AccountBalance),
                        Triple(MainTab.WALLET, strings.navWallet, Icons.Filled.AccountBalanceWallet),
                        Triple(MainTab.ACCOUNT, strings.navAccount, Icons.Filled.Person)
                    )
                    navItems.forEach { (tab, label, icon) ->
                        NavigationBarItem(
                            selected = activeTab == tab,
                            onClick = { viewModel.selectTab(tab) },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (activeTab) {
                    MainTab.HOME -> HomeScreen(
                        strings = strings,
                        selectedCategory = selectedCategory,
                        searchQuery = searchQuery,
                        cart = cart,
                        onSelectCategory = viewModel::selectCategory,
                        onAddProduct = viewModel::addToCart,
                        onChangeQty = viewModel::changeCartQty,
                        onOpenProductDetail = { detailProduct = it },
                        onShareProduct = { p ->
                            val msg = "Goal Gondia Kirana Deal: ${p.name} (${p.unit}) at ₹${p.price} (MRP ₹${p.mrp})" +
                                (if (p.cashback > 0) " + ₹${p.cashback} Wallet Cashback!" else "") +
                                "\nShop: $SHOP_FULL_ADDRESS"
                            ExternalIntents.openWhatsAppShare(context, msg)
                        },
                        onOpenOfflineSms = { showOfflineSmsSheet = true },
                        onOpenParchiScan = { showParchiSheet = true },
                        onOpenUpiQr = { showUpiQrSheet = true },
                        onShareApp = { ExternalIntents.openWhatsAppShare(context, shareAppMessage) },
                        onOpenCscService = { activeCscService = it },
                        onOpenAi = { showAiSheet = true },
                        onOpenWallet = { viewModel.selectTab(MainTab.WALLET) }
                    )

                    MainTab.KIRANA -> KiranaCatalogScreen(
                        searchQuery = searchQuery,
                        cart = cart,
                        onAddProduct = viewModel::addToCart,
                        onChangeQty = viewModel::changeCartQty,
                        onOpenProductDetail = { detailProduct = it },
                        onShareProduct = { p ->
                            val msg = "Goal Gondia Kirana Deal: ${p.name} (${p.unit}) at ₹${p.price}!"
                            ExternalIntents.openWhatsAppShare(context, msg)
                        },
                        onOpenOfflineSms = { showOfflineSmsSheet = true },
                        onOpenParchiScan = { showParchiSheet = true },
                        onOpenWallet = { viewModel.selectTab(MainTab.WALLET) },
                        onOpenAi = { showAiSheet = true }
                    )

                    MainTab.CSC -> CscScreen(
                        cscTokensState = cscTokensState,
                        onOpenService = { activeCscService = it },
                        onShareToken = { token ->
                            val msg = "Goal Gondia CSC Token: ${token.tokenCode}\nService: ${token.serviceTitle}\nApplicant: ${token.applicantName} (${token.village})\nStatus: ${token.status}"
                            ExternalIntents.openWhatsAppShare(context, msg)
                        },
                        onOpenAi = { showAiSheet = true },
                        onOpenUpiQr = { showUpiQrSheet = true }
                    )

                    MainTab.WALLET -> WalletScreen(
                        profile = profile,
                        vouchersState = vouchersState,
                        ledgerState = ledgerState,
                        onOpenUpiQr = { showUpiQrSheet = true },
                        onSelectCoupon = viewModel::selectCouponForLater,
                        onCreateVoucher = viewModel::createVoucher,
                        onShareVoucher = { v ->
                            val msg = "Goal Gondia Cashback Voucher\nCode: ${v.voucherCode}\nValue: ₹${v.amount} (${if (v.redeemChoice == "HAND_CASH") "Hand Cash" else "Kirana Saman"})\nShow at: $SHOP_FULL_ADDRESS"
                            ExternalIntents.openWhatsAppShare(context, msg)
                        },
                        onMarkVoucherRedeemed = viewModel::markVoucherRedeemed
                    )

                    MainTab.ACCOUNT -> AccountScreen(
                        strings = strings,
                        profile = profile,
                        language = prefs.language,
                        darkMode = prefs.darkMode,
                        ordersState = ordersState,
                        onLanguageChange = viewModel::setLanguage,
                        onDarkModeChange = viewModel::setDarkMode,
                        onSaveProfile = viewModel::saveProfileDetails,
                        onAdvanceOrderStep = viewModel::advanceOrderStep,
                        onOpenInfo = { topic -> infoTopic = topic },
                        onSignOut = performSignOut
                    )
                }

                // Floating AI Sahayak FAB
                FloatingActionButton(
                    onClick = { showAiSheet = true },
                    containerColor = BrandBlue,
                    contentColor = BrandYellow,
                    shape = CircleShape,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(
                            end = 14.dp,
                            bottom = if (cartSummary.totalUnits > 0) 76.dp else 14.dp
                        )
                        .testTag("floating_ai_fab")
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = "Open AI Sahayak")
                }

                // Floating Cart Bar
                if (cartSummary.totalUnits > 0) {
                    Surface(
                        onClick = { showCartSheet = true },
                        shape = RoundedCornerShape(18.dp),
                        color = CashbackEmerald,
                        shadowElevation = 8.dp,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("floating_cart_bar")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.22f)) {
                                    Text(
                                        text = "${cartSummary.totalUnits}",
                                        color = Color.White,
                                        fontWeight = FontWeight.Black,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "₹${cartSummary.netSum} • +₹${cartSummary.cashbackSum} Back",
                                        color = Color.White,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Black
                                    )
                                    Text(
                                        text = "Online & Offline SMS Checkout Ready",
                                        color = Color(0xFFD1FAE5),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("View Tokri", color = BrandYellow, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black)
                                Icon(Icons.Filled.ShoppingCart, contentDescription = null, tint = BrandYellow, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal Bottom Sheets
    detailProduct?.let { prod ->
        ProductDetailSheet(
            product = prod,
            onDismiss = { detailProduct = null },
            onAddToCart = { qty ->
                viewModel.addToCart(prod.id, qty)
                detailProduct = null
            },
            onBuyNow = { qty ->
                viewModel.addToCart(prod.id, qty)
                detailProduct = null
                showCartSheet = true
            },
            onShare = {
                val msg = "Goal Gondia Deal: ${prod.name} (${prod.unit}) — ₹${prod.price}!"
                ExternalIntents.openWhatsAppShare(context, msg)
            }
        )
    }

    if (showCartSheet) {
        CartCheckoutSheet(
            cart = cart,
            summary = cartSummary,
            appliedCoupon = appliedCoupon,
            profile = profile,
            onDismiss = { showCartSheet = false },
            onChangeQty = viewModel::changeCartQty,
            onApplyCoupon = viewModel::applyCoupon,
            onOpenUpiApp = { amt ->
                if (!ExternalIntents.openUpiPayment(context, amt)) {
                    viewModel.showToast("No UPI app detected. Use UPI ID: $SHOP_UPI_ID")
                }
            },
            onPlaceOnlineOrder = { paymentMethod, address, useWallet ->
                viewModel.placeCartOrder(
                    orderChannel = "ONLINE_APP",
                    paymentMethod = paymentMethod,
                    deliveryAddress = address,
                    useWallet = useWallet
                ) { _, _, _, _ ->
                    showCartSheet = false
                    viewModel.selectTab(MainTab.ACCOUNT)
                }
            },
            onPlaceSmsOrder = { address, useWallet ->
                viewModel.placeCartOrder(
                    orderChannel = "OFFLINE_SMS",
                    paymentMethod = "Offline SMS (COD)",
                    deliveryAddress = address,
                    useWallet = useWallet
                ) { _, itemsText, finalBill, cashback ->
                    showCartSheet = false
                    val body = ExternalIntents.buildOfflineSmsBody(
                        customerName = profile.displayName,
                        mobile = profile.mobile,
                        itemsSummary = itemsText,
                        billAmount = finalBill,
                        cashbackAmount = cashback,
                        address = address
                    )
                    if (!ExternalIntents.openSmsComposer(context, body)) {
                        ExternalIntents.copyToClipboard(context, "Goal Gondia SMS Order", body)
                        viewModel.showToast("SMS text copied! Send to shop counter.")
                    }
                    viewModel.selectTab(MainTab.ACCOUNT)
                }
            }
        )
    }

    if (showAiSheet) {
        AiSahayakSheet(
            strings = strings,
            messages = aiMessages,
            streamingText = aiStreamingText,
            isLoading = aiLoading,
            onDismiss = { showAiSheet = false },
            onSendMessage = viewModel::sendAiMessage,
            onAddMiniCombo = {
                viewModel.addMiniComboToCart()
                showAiSheet = false
                showCartSheet = true
            },
            onAddTeaMasalaOilCombo = {
                viewModel.addTeaMasalaOilComboToCart()
                showAiSheet = false
                showCartSheet = true
            }
        )
    }

    if (showParchiSheet) {
        AiParchiScannerSheet(
            scanState = parchiScanState,
            defaultAddress = profile.villageAddress,
            onDismiss = { showParchiSheet = false },
            onScanBitmap = viewModel::scanParchiPhoto,
            onAddMatchedItems = { matched ->
                matched.forEach { item ->
                    viewModel.addToCart(item.productId, item.quantity)
                }
                showParchiSheet = false
                showCartSheet = true
            },
            onSubmitParchiOrder = { itemsText, address ->
                viewModel.placeQuickSmsOrParchiOrder(
                    itemsText = itemsText,
                    channel = "PARCHI_PHOTO",
                    deliveryAddress = address
                ) {
                    showParchiSheet = false
                    viewModel.selectTab(MainTab.ACCOUNT)
                }
            },
            onResetScan = viewModel::resetParchiScan
        )
    }

    if (showUpiQrSheet) {
        UpiQrModalSheet(
            suggestedAmount = cartSummary.netSum.takeIf { it > 0 },
            onDismiss = { showUpiQrSheet = false },
            onOpenUpiApp = { amt ->
                if (!ExternalIntents.openUpiPayment(context, amt)) {
                    ExternalIntents.copyToClipboard(context, "Goal Gondia UPI ID", SHOP_UPI_ID)
                    viewModel.showToast("No UPI app installed — copied $SHOP_UPI_ID!")
                }
            },
            onCopyUpiId = {
                ExternalIntents.copyToClipboard(context, "Goal Gondia UPI ID", SHOP_UPI_ID)
                viewModel.showToast("Copied UPI ID: $SHOP_UPI_ID")
            }
        )
    }

    if (showOfflineSmsSheet) {
        OfflineSmsModalSheet(
            prefilledItems = viewModel.buildCartItemsSummary(),
            defaultAddress = profile.villageAddress,
            onDismiss = { showOfflineSmsSheet = false },
            onSendAndSave = { itemsText, address ->
                viewModel.placeQuickSmsOrParchiOrder(
                    itemsText = itemsText,
                    channel = "OFFLINE_SMS",
                    deliveryAddress = address
                ) {
                    showOfflineSmsSheet = false
                    val body = ExternalIntents.buildOfflineSmsBody(
                        customerName = profile.displayName,
                        mobile = profile.mobile,
                        itemsSummary = itemsText,
                        billAmount = null,
                        cashbackAmount = 5,
                        address = address
                    )
                    if (!ExternalIntents.openSmsComposer(context, body)) {
                        ExternalIntents.copyToClipboard(context, "Goal Gondia SMS Order", body)
                        viewModel.showToast("SMS text copied to clipboard!")
                    }
                    viewModel.selectTab(MainTab.ACCOUNT)
                }
            },
            onCopySmsText = { itemsText, address ->
                val body = ExternalIntents.buildOfflineSmsBody(
                    customerName = profile.displayName,
                    mobile = profile.mobile,
                    itemsSummary = itemsText,
                    billAmount = null,
                    cashbackAmount = 5,
                    address = address
                )
                ExternalIntents.copyToClipboard(context, "Goal Gondia SMS Order", body)
                viewModel.showToast("Offline SMS order text copied!")
            }
        )
    }

    activeCscService?.let { svc ->
        CscApplySheet(
            service = svc,
            profile = profile,
            onDismiss = { activeCscService = null },
            onSubmit = { name, mobile, village, refNo, docLabel ->
                viewModel.submitCscApplication(
                    service = svc,
                    applicantName = name,
                    mobile = mobile,
                    village = village,
                    referenceNo = refNo,
                    documentLabel = docLabel
                ) {
                    activeCscService = null
                    viewModel.selectTab(MainTab.CSC)
                }
            }
        )
    }

    infoTopic?.let { topic ->
        InfoLegalSheet(
            topicKey = topic,
            onDismiss = { infoTopic = null }
        )
    }
}

@Composable
private fun DrawerActionItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    NavigationDrawerItem(
        label = { Text(label, fontWeight = FontWeight.SemiBold) },
        selected = false,
        onClick = onClick,
        icon = { Icon(icon, contentDescription = null) },
        modifier = Modifier.padding(horizontal = 10.dp)
    )
}

@Composable
private fun GoalGondiaTopHeader(
    searchQuery: String,
    searchPlaceholder: String,
    walletBalance: Int,
    language: AppLanguage,
    darkMode: Boolean,
    simulatedOffline: Boolean,
    onlineLabel: String,
    offlineLabel: String,
    offlineBanner: String,
    onMenuClick: () -> Unit,
    onToggleOffline: () -> Unit,
    onToggleTheme: () -> Unit,
    onCycleLanguage: () -> Unit,
    onWalletClick: () -> Unit,
    onSearchChange: (String) -> Unit,
    onQrClick: () -> Unit,
    onAiClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.horizontalGradient(listOf(BrandBlue, BrandBlueDark)))
            .statusBarsPadding()
    ) {
        // Row 1: Brand + Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onMenuClick,
                    modifier = Modifier.testTag("open_drawer_btn")
                ) {
                    Icon(Icons.Filled.Menu, contentDescription = "Open Menu", tint = Color.White)
                }
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "GOAL GONDIA",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black
                        )
                        Surface(shape = RoundedCornerShape(4.dp), color = BrandYellow) {
                            Text(
                                text = "PLUS",
                                color = Color(0xFF0F172A),
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                    }
                    Text(
                        text = "Mehatakheda • Deori • Gondia",
                        color = Color(0xFFBFDBFE),
                        fontSize = 10.sp
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.padding(end = 4.dp)
            ) {
                // Online/Offline Pill
                Surface(
                    onClick = onToggleOffline,
                    shape = CircleShape,
                    color = if (simulatedOffline) WarmAmber else Color.White.copy(alpha = 0.16f),
                    modifier = Modifier.testTag("toggle_offline_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = if (simulatedOffline) Icons.Filled.CloudOff else Icons.Filled.CloudDone,
                            contentDescription = "Network mode",
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (simulatedOffline) offlineLabel else onlineLabel,
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Theme Toggle
                Surface(
                    onClick = onToggleTheme,
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.16f),
                    modifier = Modifier.size(30.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (darkMode) Icons.Filled.DarkMode else Icons.Filled.LightMode,
                            contentDescription = "Toggle theme",
                            tint = BrandYellow,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                // Language Badge
                Surface(
                    onClick = onCycleLanguage,
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = language.shortBadge,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }

                // Wallet Pill
                Surface(
                    onClick = onWalletClick,
                    shape = CircleShape,
                    color = BrandYellow,
                    modifier = Modifier.testTag("header_wallet_pill")
                ) {
                    Text(
                        text = "₹$walletBalance",
                        color = Color(0xFF0F172A),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                    )
                }
            }
        }

        // Row 2: Search Bar + QR + AI
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 12.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.weight(1f).height(42.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = searchPlaceholder,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = onSearchChange,
                            singleLine = true,
                            textStyle = TextStyle(
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            cursorBrush = SolidColor(BrandBlue),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("header_search_input")
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Clear search",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .size(18.dp)
                                .clickable { onSearchChange("") }
                        )
                    }
                }
            }

            Surface(
                onClick = onQrClick,
                shape = RoundedCornerShape(12.dp),
                color = Color.White.copy(alpha = 0.18f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                modifier = Modifier.size(42.dp).testTag("header_qr_btn")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.QrCode2, contentDescription = "UPI QR", tint = Color.White, modifier = Modifier.size(22.dp))
                }
            }

            Surface(
                onClick = onAiClick,
                shape = RoundedCornerShape(12.dp),
                color = BrandYellow,
                modifier = Modifier.size(42.dp).testTag("header_ai_btn")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = "AI Sahayak", tint = Color(0xFF0F172A), modifier = Modifier.size(22.dp))
                }
            }
        }

        if (simulatedOffline) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(WarmAmber)
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = offlineBanner,
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}
