package com.example.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiSahayakRepository
import com.example.ai.ParchiScanResult
import com.example.data.AppLanguage
import com.example.data.AppPreferencesRepository
import com.example.data.CatalogData
import com.example.data.CscService
import com.example.data.CscToken
import com.example.data.GoalGondiaRepository
import com.example.data.KiranaOrder
import com.example.data.ShopVoucher
import com.example.data.UserPreferences
import com.example.data.UserProfile
import com.example.data.WalletLedgerEntry
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private const val TAG = "GoalGondiaVM"

enum class MainTab { HOME, KIRANA, CSC, WALLET, ACCOUNT }

sealed interface DataUiState<out T> {
    data object Loading : DataUiState<Nothing>
    data class Success<T>(val data: T) : DataUiState<T>
    data class Error(val message: String) : DataUiState<Nothing>
}

data class CartSummary(
    val mrpSum: Int = 0,
    val netSum: Int = 0,
    val savingsSum: Int = 0,
    val itemCashbackSum: Int = 0,
    val couponBonus: Int = 0,
    val cashbackSum: Int = 0,
    val totalUnits: Int = 0
)

data class AiChatMessage(
    val id: Long = System.nanoTime(),
    val text: String,
    val isUser: Boolean,
    val isError: Boolean = false,
    val quickActionId: String? = null
)

sealed interface ParchiScanUiState {
    data object Idle : ParchiScanUiState
    data object Scanning : ParchiScanUiState
    data class Success(val result: ParchiScanResult) : ParchiScanUiState
    data class Error(val message: String) : ParchiScanUiState
}

class GoalGondiaViewModel(
    private val repository: GoalGondiaRepository,
    private val aiRepository: AiSahayakRepository,
    private val prefsRepository: AppPreferencesRepository
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = prefsRepository.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UserPreferences())

    val profileState: StateFlow<DataUiState<UserProfile?>> = repository.observeUserProfile()
        .map<UserProfile?, DataUiState<UserProfile?>> { DataUiState.Success(it) }
        .catch { error ->
            if (error is CancellationException) throw error
            emit(DataUiState.Error(error.message ?: "Failed to load profile"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataUiState.Loading)

    val ordersState: StateFlow<DataUiState<List<KiranaOrder>>> = repository.observeOrders()
        .map<List<KiranaOrder>, DataUiState<List<KiranaOrder>>> { DataUiState.Success(it) }
        .catch { error ->
            if (error is CancellationException) throw error
            emit(DataUiState.Error(error.message ?: "Failed to load orders"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataUiState.Loading)

    val ledgerState: StateFlow<DataUiState<List<WalletLedgerEntry>>> = repository.observeLedger()
        .map<List<WalletLedgerEntry>, DataUiState<List<WalletLedgerEntry>>> { DataUiState.Success(it) }
        .catch { error ->
            if (error is CancellationException) throw error
            emit(DataUiState.Error(error.message ?: "Failed to load passbook"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataUiState.Loading)

    val vouchersState: StateFlow<DataUiState<List<ShopVoucher>>> = repository.observeVouchers()
        .map<List<ShopVoucher>, DataUiState<List<ShopVoucher>>> { DataUiState.Success(it) }
        .catch { error ->
            if (error is CancellationException) throw error
            emit(DataUiState.Error(error.message ?: "Failed to load vouchers"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataUiState.Loading)

    val cscTokensState: StateFlow<DataUiState<List<CscToken>>> = repository.observeCscTokens()
        .map<List<CscToken>, DataUiState<List<CscToken>>> { DataUiState.Success(it) }
        .catch { error ->
            if (error is CancellationException) throw error
            emit(DataUiState.Error(error.message ?: "Failed to load CSC tokens"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataUiState.Loading)

    private val _activeTab = MutableStateFlow(MainTab.HOME)
    val activeTab: StateFlow<MainTab> = _activeTab.asStateFlow()

    private val _selectedCategory = MutableStateFlow("all")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _cart = MutableStateFlow<Map<String, Int>>(emptyMap())
    val cart: StateFlow<Map<String, Int>> = _cart.asStateFlow()

    private val _appliedCoupon = MutableStateFlow<String?>(null)
    val appliedCoupon: StateFlow<String?> = _appliedCoupon.asStateFlow()

    private val _simulatedOffline = MutableStateFlow(false)
    val simulatedOffline: StateFlow<Boolean> = _simulatedOffline.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    // AI Sahayak State
    private val _aiMessages = MutableStateFlow<List<AiChatMessage>>(emptyList())
    val aiMessages: StateFlow<List<AiChatMessage>> = _aiMessages.asStateFlow()

    private val _aiStreamingText = MutableStateFlow<String?>(null)
    val aiStreamingText: StateFlow<String?> = _aiStreamingText.asStateFlow()

    private val _aiLoading = MutableStateFlow(false)
    val aiLoading: StateFlow<Boolean> = _aiLoading.asStateFlow()

    private val aiHistory = mutableListOf<Content>()

    // AI Parchi Vision Scanner State
    private val _parchiScanState = MutableStateFlow<ParchiScanUiState>(ParchiScanUiState.Idle)
    val parchiScanState: StateFlow<ParchiScanUiState> = _parchiScanState.asStateFlow()

    init {
        viewModelScope.launch {
            val result = repository.ensureUserProfile()
            result.onSuccess { createdNew ->
                if (createdNew) {
                    showToast("Welcome to Goal Gondia! ₹5 Coupon Cashback credited to your wallet!")
                }
            }.onFailure { err ->
                showToast(err.localizedMessage ?: "Profile sync pending...")
            }
        }
    }

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun selectTab(tab: MainTab) {
        _activeTab.value = tab
    }

    fun selectCategory(catId: String) {
        _selectedCategory.value = catId
    }

    fun updateSearch(query: String) {
        _searchQuery.value = query
        if (query.isNotBlank() && _activeTab.value != MainTab.HOME && _activeTab.value != MainTab.KIRANA) {
            _activeTab.value = MainTab.HOME
        }
    }

    fun toggleSimulatedOffline() {
        val next = !_simulatedOffline.value
        _simulatedOffline.value = next
        if (next) {
            showToast("Offline Mode Active — Use SMS Order or offline cache!")
        } else {
            showToast("Online Mode Restored — Cloud Firestore sync active!")
        }
    }

    fun setLanguage(lang: AppLanguage) {
        viewModelScope.launch { prefsRepository.setLanguage(lang) }
    }

    fun cycleLanguage() {
        val order = AppLanguage.entries
        val current = preferences.value.language
        val next = order[(order.indexOf(current) + 1) % order.size]
        setLanguage(next)
        showToast("Language: ${next.nativeLabel}")
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setDarkMode(enabled) }
    }

    fun toggleDarkMode() {
        setDarkMode(!preferences.value.darkMode)
    }

    // Cart Operations
    fun addToCart(productId: String, qtyToAdd: Int = 1) {
        _cart.update { current ->
            val next = current.toMutableMap()
            next[productId] = (next[productId] ?: 0) + qtyToAdd
            next
        }
        showToast("Added to Kirana Tokri!")
    }

    fun changeCartQty(productId: String, delta: Int) {
        _cart.update { current ->
            val next = current.toMutableMap()
            val updated = (next[productId] ?: 0) + delta
            if (updated <= 0) next.remove(productId) else next[productId] = updated
            next
        }
    }

    fun clearCart() {
        _cart.value = emptyMap()
        _appliedCoupon.value = null
    }

    fun applyCoupon(codeRaw: String) {
        val code = codeRaw.trim().uppercase()
        val coupon = CatalogData.promoCoupons.firstOrNull { it.code == code }
        if (coupon == null) {
            showToast("Invalid coupon! Try AGNI5, OIL5PLUS, or GONDIA10.")
            return
        }
        val summary = computeCartSummary(_cart.value, null)
        if (summary.netSum < coupon.minOrder) {
            showToast("Minimum ₹${coupon.minOrder} order needed for $code!")
            return
        }
        _appliedCoupon.value = code
        showToast("Coupon $code applied! +₹${coupon.bonus} extra cashback!")
    }

    fun selectCouponForLater(code: String) {
        _appliedCoupon.value = code
        showToast("Coupon $code selected — it will auto-apply in Cart!")
    }

    fun computeCartSummary(
        cartMap: Map<String, Int> = _cart.value,
        couponCode: String? = _appliedCoupon.value
    ): CartSummary {
        var mrpSum = 0.0
        var netSum = 0.0
        var itemCashback = 0
        var totalUnits = 0
        cartMap.forEach { (id, qty) ->
            val p = CatalogData.findProduct(id) ?: return@forEach
            val rate = p.unitRateFor(qty)
            mrpSum += p.mrp * qty
            netSum += rate * qty
            itemCashback += p.cashback * qty
            totalUnits += qty
        }
        val roundedMrp = mrpSum.roundToInt()
        val roundedNet = netSum.roundToInt()
        val coupon = couponCode?.let { c -> CatalogData.promoCoupons.firstOrNull { it.code == c } }
        val couponBonus = if (coupon != null && roundedNet >= coupon.minOrder) coupon.bonus else 0
        return CartSummary(
            mrpSum = roundedMrp,
            netSum = roundedNet,
            savingsSum = (roundedMrp - roundedNet).coerceAtLeast(0),
            itemCashbackSum = itemCashback,
            couponBonus = couponBonus,
            cashbackSum = itemCashback + couponBonus,
            totalUnits = totalUnits
        )
    }

    fun buildCartItemsSummary(): String {
        return _cart.value.entries.mapNotNull { (id, qty) ->
            val p = CatalogData.findProduct(id) ?: return@mapNotNull null
            "${qty}x ${p.name.substringBefore("(").trim()}"
        }.joinToString(", ")
    }

    fun currentProfileOrDefault(): UserProfile {
        val state = profileState.value
        return (state as? DataUiState.Success)?.data ?: UserProfile()
    }

    // Firestore Mutations
    fun placeCartOrder(
        orderChannel: String,
        paymentMethod: String,
        deliveryAddress: String,
        useWallet: Boolean,
        onComplete: (orderCode: String, itemsText: String, finalBill: Int, cashback: Int) -> Unit
    ) {
        val summary = computeCartSummary()
        if (summary.totalUnits == 0) {
            showToast("Your cart is empty!")
            return
        }
        val profile = currentProfileOrDefault()
        val walletDeduction = if (useWallet && profile.walletBalance >= 10) {
            minOf(profile.walletBalance, summary.netSum)
        } else 0
        val finalBill = (summary.netSum - walletDeduction).coerceAtLeast(0)
        val itemsSummary = buildCartItemsSummary()

        viewModelScope.launch {
            val res = repository.placeOrder(
                itemsSummary = itemsSummary,
                netPaid = finalBill,
                walletUsed = walletDeduction,
                cashbackEarn = summary.cashbackSum,
                orderChannel = orderChannel,
                paymentMethod = paymentMethod,
                deliveryAddress = deliveryAddress,
                currentWalletBalance = profile.walletBalance
            )
            res.onSuccess { code ->
                clearCart()
                showToast("Order $code placed! Track live in Account.")
                onComplete(code, itemsSummary, finalBill, summary.cashbackSum)
            }.onFailure { err ->
                showToast(err.localizedMessage ?: "Failed to place order")
            }
        }
    }

    fun placeQuickSmsOrParchiOrder(
        itemsText: String,
        channel: String,
        deliveryAddress: String,
        onPlaced: (String) -> Unit = {}
    ) {
        val profile = currentProfileOrDefault()
        viewModelScope.launch {
            val res = repository.placeOrder(
                itemsSummary = itemsText,
                netPaid = 0,
                walletUsed = 0,
                cashbackEarn = 5,
                orderChannel = channel,
                paymentMethod = if (channel == "OFFLINE_SMS") "Offline SMS (COD)" else "Cash on Delivery (Bill on Pack)",
                deliveryAddress = deliveryAddress,
                currentWalletBalance = profile.walletBalance
            )
            res.onSuccess { code ->
                showToast("Order $code saved!")
                onPlaced(code)
            }.onFailure { err ->
                showToast(err.localizedMessage ?: "Order failed")
            }
        }
    }

    fun advanceOrderStep(order: KiranaOrder) {
        val profile = currentProfileOrDefault()
        viewModelScope.launch {
            val res = repository.advanceOrderStep(order, profile)
            res.onSuccess { credited ->
                if (credited > 0) {
                    showToast("₹$credited Coupon Cashback credited to your wallet!")
                } else {
                    showToast("Order ${order.orderCode} updated to next step!")
                }
            }.onFailure { err ->
                showToast(err.localizedMessage ?: "Could not update order")
            }
        }
    }

    fun createVoucher(amount: Int, redeemChoice: String, onSuccess: () -> Unit) {
        val profile = currentProfileOrDefault()
        if (profile.walletBalance < 10) {
            showToast("Minimum ₹10 wallet balance required!")
            return
        }
        if (amount < 10) {
            showToast("Minimum ₹10 voucher required!")
            return
        }
        if (amount > profile.walletBalance) {
            showToast("Only ₹${profile.walletBalance} available in wallet!")
            return
        }
        viewModelScope.launch {
            val res = repository.createShopVoucher(amount, redeemChoice, profile.walletBalance)
            res.onSuccess { code ->
                showToast("Voucher $code created! Show at Goal Gondia counter.")
                onSuccess()
            }.onFailure { err ->
                showToast(err.localizedMessage ?: "Failed to generate voucher")
            }
        }
    }

    fun markVoucherRedeemed(voucherId: String) {
        viewModelScope.launch {
            repository.markVoucherRedeemed(voucherId)
                .onSuccess { showToast("Voucher marked as Redeemed!") }
                .onFailure { err -> showToast(err.localizedMessage ?: "Update failed") }
        }
    }

    fun submitCscApplication(
        service: CscService,
        applicantName: String,
        mobile: String,
        village: String,
        referenceNo: String,
        documentLabel: String,
        onSuccess: (String) -> Unit
    ) {
        if (applicantName.isBlank()) {
            showToast("Please enter applicant name.")
            return
        }
        viewModelScope.launch {
            val res = repository.submitCscToken(
                service = service,
                applicantName = applicantName,
                mobile = mobile,
                village = village,
                referenceNo = referenceNo,
                documentLabel = documentLabel
            )
            res.onSuccess { tokenCode ->
                showToast("CSC Token $tokenCode generated!")
                onSuccess(tokenCode)
            }.onFailure { err ->
                showToast(err.localizedMessage ?: "Failed to submit CSC application")
            }
        }
    }

    fun saveProfileDetails(name: String, mobile: String, address: String) {
        if (name.isBlank()) {
            showToast("Name cannot be empty")
            return
        }
        viewModelScope.launch {
            repository.updateProfile(name, mobile, address)
                .onSuccess { showToast("Profile saved to cloud!") }
                .onFailure { err -> showToast(err.localizedMessage ?: "Failed to update profile") }
        }
    }

    // Real Gemini AI Sahayak Chat (Streaming + Failover)
    fun sendAiMessage(userText: String, quickActionId: String? = null) {
        val clean = userText.trim()
        if (clean.isEmpty() || _aiLoading.value) return

        _aiMessages.update { it + AiChatMessage(text = clean, isUser = true) }
        _aiLoading.value = true
        _aiStreamingText.value = null

        viewModelScope.launch {
            try {
                val reply = aiRepository.streamChatReply(
                    history = aiHistory.toList(),
                    userMessage = clean,
                    language = preferences.value.language,
                    onChunk = { partial ->
                        _aiStreamingText.value = partial
                    }
                )
                if (reply.isNotBlank()) {
                    aiHistory.add(content("user") { text(clean) })
                    aiHistory.add(content("model") { text(reply) })
                    _aiMessages.update {
                        it + AiChatMessage(
                            text = reply,
                            isUser = false,
                            quickActionId = quickActionId
                        )
                    }
                } else {
                    _aiMessages.update {
                        it + AiChatMessage(
                            text = "Gemini returned an empty response. Please try asking again.",
                            isUser = false,
                            isError = true
                        )
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI Sahayak timed out", e)
                _aiMessages.update {
                    it + AiChatMessage(
                        text = "AI Sahayak timed out. Please check your internet connection or use Offline SMS Order.",
                        isUser = false,
                        isError = true
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Sahayak generation failed", e)
                _aiMessages.update {
                    it + AiChatMessage(
                        text = e.localizedMessage ?: "AI Sahayak failed to respond.",
                        isUser = false,
                        isError = true
                    )
                }
            } finally {
                _aiLoading.value = false
                _aiStreamingText.value = null
            }
        }
    }

    fun addMiniComboToCart() {
        addToCart("mini_agni_10", 1)
        addToCart("mini_everest_haldi_10", 1)
        addToCart("mini_everest_mirchi_10", 1)
        addToCart("mini_parleg_5", 2)
        showToast("₹40 Chhoti Jarurat Pack added to Cart!")
    }

    fun addTeaMasalaOilComboToCart() {
        addToCart("tea_agni_250g", 1)
        addToCart("mas_everest_mirchi_100g", 1)
        addToCart("oil_fortune_1l", 1)
        showToast("Tata Agni + Everest + Fortune Oil Combo added!")
    }

    // Real Gemini Vision Parchi Photo Scanner
    fun scanParchiPhoto(bitmap: Bitmap, noteHint: String) {
        viewModelScope.launch {
            _parchiScanState.value = ParchiScanUiState.Scanning
            try {
                val result = aiRepository.analyzeParchiImage(bitmap, noteHint)
                _parchiScanState.value = ParchiScanUiState.Success(result)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Parchi Vision scan timed out", e)
                _parchiScanState.value = ParchiScanUiState.Error("Parchi scan timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Parchi Vision scan failed", e)
                _parchiScanState.value = ParchiScanUiState.Error(
                    e.localizedMessage ?: "Could not scan Parchi image."
                )
            }
        }
    }

    fun resetParchiScan() {
        _parchiScanState.value = ParchiScanUiState.Idle
    }
}
