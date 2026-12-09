package com.example.data

import android.content.Context
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import kotlin.random.Random

class GoalGondiaRepository(
    private val dao: GoalGondiaDao,
    private val mobileKey: String
) {
    constructor(context: Context, mobileNumber: String) : this(
        dao = GoalGondiaDatabase.getInstance(context).dao(),
        mobileKey = mobileNumber.filter { it.isDigit() }.take(10)
    )

    private fun requireMobileKey(): String {
        return mobileKey.takeIf { it.length == 10 }
            ?: throw IllegalStateException("Please verify your 10-digit mobile number first.")
    }

    fun observeUserProfile(): Flow<UserProfile?> =
        dao.observeProfile(mobileKey).map { e -> e?.toModel() }

    fun observeOrders(): Flow<List<KiranaOrder>> =
        dao.observeOrders(mobileKey).map { list -> list.map { it.toModel() } }

    fun observeLedger(): Flow<List<WalletLedgerEntry>> =
        dao.observeLedger(mobileKey).map { list -> list.map { it.toModel() } }

    fun observeVouchers(): Flow<List<ShopVoucher>> =
        dao.observeVouchers(mobileKey).map { list -> list.map { it.toModel() } }

    fun observeCscTokens(): Flow<List<CscToken>> =
        dao.observeCscTokens(mobileKey).map { list -> list.map { it.toModel() } }

    suspend fun ensureUserProfile(): Result<Boolean> {
        return try {
            val key = requireMobileKey()
            val existing = dao.getProfileOnce(key)
            if (existing != null) {
                return Result.success(false)
            }
            val now = System.currentTimeMillis()
            val walletId = "GG-${key.takeLast(4)}"
            dao.upsertProfile(
                UserProfileEntity(
                    mobileKey = key,
                    displayName = "Goal Gondia Customer",
                    mobile = key,
                    villageAddress = SHOP_FULL_ADDRESS,
                    walletId = walletId,
                    walletBalance = 5,
                    totalEarned = 5,
                    createdAtMillis = now,
                    updatedAtMillis = now
                )
            )
            dao.insertLedgerEntry(
                WalletLedgerEntity(
                    id = UUID.randomUUID().toString(),
                    mobileKey = key,
                    entryType = "CREDIT",
                    amount = 5,
                    title = "Welcome Registration Coupon Cashback",
                    createdAtMillis = now
                )
            )
            Result.success(true)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateProfile(displayName: String, mobile: String, villageAddress: String): Result<Unit> {
        return try {
            val key = requireMobileKey()
            val cleanName = displayName.trim().take(80)
            require(cleanName.isNotEmpty()) { "Name cannot be empty" }
            val cleanMobile = mobile.filter { it.isDigit() }.take(15).ifBlank { key }
            val cleanAddress = villageAddress.trim().take(200).ifBlank { SHOP_FULL_ADDRESS }
            dao.updateProfileDetails(key, cleanName, cleanMobile, cleanAddress, System.currentTimeMillis())
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun placeOrder(
        itemsSummary: String,
        netPaid: Int,
        walletUsed: Int,
        cashbackEarn: Int,
        orderChannel: String,
        paymentMethod: String,
        deliveryAddress: String,
        currentWalletBalance: Int
    ): Result<String> {
        return try {
            val key = requireMobileKey()
            val now = System.currentTimeMillis()
            val orderCode = "GG-${Random.nextInt(100000, 999999)}"
            val safeChannel = if (orderChannel in listOf("ONLINE_APP", "OFFLINE_SMS", "PARCHI_PHOTO")) {
                orderChannel
            } else "ONLINE_APP"
            val safeWalletUsed = walletUsed.coerceIn(0, currentWalletBalance)

            dao.insertOrder(
                KiranaOrderEntity(
                    id = UUID.randomUUID().toString(),
                    mobileKey = key,
                    orderCode = orderCode,
                    itemsSummary = itemsSummary.trim().take(1000).ifBlank { "Kirana Items" },
                    netPaid = netPaid.coerceAtLeast(0),
                    walletUsed = safeWalletUsed,
                    cashbackEarn = cashbackEarn.coerceIn(0, 5000),
                    cashbackCredited = false,
                    orderChannel = safeChannel,
                    paymentMethod = paymentMethod.trim().take(60).ifBlank { "Cash on Delivery (COD)" },
                    deliveryAddress = deliveryAddress.trim().take(250).ifBlank { SHOP_FULL_ADDRESS },
                    step = 0,
                    createdAtMillis = now,
                    updatedAtMillis = now
                )
            )

            if (safeWalletUsed > 0) {
                val updatedBalance = (currentWalletBalance - safeWalletUsed).coerceAtLeast(0)
                dao.updateWalletBalance(key, updatedBalance, now)
                dao.insertLedgerEntry(
                    WalletLedgerEntity(
                        id = UUID.randomUUID().toString(),
                        mobileKey = key,
                        entryType = "DEBIT",
                        amount = safeWalletUsed,
                        title = "Used in Order $orderCode",
                        createdAtMillis = now
                    )
                )
            }
            Result.success(orderCode)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun advanceOrderStep(order: KiranaOrder, currentProfile: UserProfile): Result<Int> {
        return try {
            val key = requireMobileKey()
            if (order.step >= 4) return Result.success(0)
            val now = System.currentTimeMillis()
            val nextStep = (order.step + 1).coerceAtMost(4)
            val shouldCredit = nextStep == 4 && !order.cashbackCredited && order.cashbackEarn > 0

            dao.updateOrderProgress(order.id, nextStep, order.cashbackCredited || shouldCredit, now)

            if (shouldCredit) {
                val newBalance = currentProfile.walletBalance + order.cashbackEarn
                val newEarned = currentProfile.totalEarned + order.cashbackEarn
                dao.updateWalletStats(key, newBalance, newEarned, now)
                dao.insertLedgerEntry(
                    WalletLedgerEntity(
                        id = UUID.randomUUID().toString(),
                        mobileKey = key,
                        entryType = "CREDIT",
                        amount = order.cashbackEarn,
                        title = "Coupon Cashback from ${order.orderCode}",
                        createdAtMillis = now
                    )
                )
            }
            Result.success(if (shouldCredit) order.cashbackEarn else 0)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createShopVoucher(
        amount: Int,
        redeemChoice: String,
        currentWalletBalance: Int
    ): Result<String> {
        return try {
            val key = requireMobileKey()
            require(amount >= 10) { "Minimum ₹10 voucher required" }
            require(amount <= currentWalletBalance) { "Insufficient wallet balance" }
            val now = System.currentTimeMillis()
            val choice = if (redeemChoice == "KIRANA_SAMAN") "KIRANA_SAMAN" else "HAND_CASH"
            val code = "GGCB-${Random.nextInt(1000, 9999)}"

            dao.insertVoucher(
                ShopVoucherEntity(
                    id = UUID.randomUUID().toString(),
                    mobileKey = key,
                    voucherCode = code,
                    amount = amount,
                    redeemChoice = choice,
                    status = "ACTIVE",
                    createdAtMillis = now,
                    updatedAtMillis = now
                )
            )
            dao.updateWalletBalance(key, (currentWalletBalance - amount).coerceAtLeast(0), now)
            dao.insertLedgerEntry(
                WalletLedgerEntity(
                    id = UUID.randomUUID().toString(),
                    mobileKey = key,
                    entryType = "DEBIT",
                    amount = amount,
                    title = "Shop Voucher $code (${if (choice == "HAND_CASH") "Hand Cash" else "Kirana Saman"})",
                    createdAtMillis = now
                )
            )
            Result.success(code)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun markVoucherRedeemed(voucherId: String): Result<Unit> {
        return try {
            requireMobileKey()
            dao.updateVoucherStatus(voucherId, "REDEEMED", System.currentTimeMillis())
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun submitCscToken(
        service: CscService,
        applicantName: String,
        mobile: String,
        village: String,
        referenceNo: String,
        documentLabel: String
    ): Result<String> {
        return try {
            val key = requireMobileKey()
            val now = System.currentTimeMillis()
            val tokenCode = "CSC-${Random.nextInt(10000, 99999)}"
            dao.insertCscToken(
                CscTokenEntity(
                    id = UUID.randomUUID().toString(),
                    mobileKey = key,
                    tokenCode = tokenCode,
                    serviceId = service.id,
                    serviceTitle = service.title,
                    applicantName = applicantName.trim().take(80).ifBlank { "Applicant" },
                    mobile = mobile.filter { it.isDigit() }.take(15).ifBlank { key },
                    village = village.trim().take(80).ifBlank { "Mehatakheda" },
                    referenceNo = referenceNo.trim().take(120).ifBlank { "Counter Verification" },
                    documentLabel = documentLabel.trim().take(120),
                    status = "SUBMITTED",
                    createdAtMillis = now,
                    updatedAtMillis = now
                )
            )
            Result.success(tokenCode)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

private fun UserProfileEntity.toModel() = UserProfile(
    id = mobileKey,
    userId = mobileKey,
    displayName = displayName,
    mobile = mobile,
    villageAddress = villageAddress,
    walletId = walletId,
    walletBalance = walletBalance,
    totalEarned = totalEarned,
    createdAtMillis = createdAtMillis,
    updatedAtMillis = updatedAtMillis
)

private fun KiranaOrderEntity.toModel() = KiranaOrder(
    id = id,
    userId = mobileKey,
    orderCode = orderCode,
    itemsSummary = itemsSummary,
    netPaid = netPaid,
    walletUsed = walletUsed,
    cashbackEarn = cashbackEarn,
    cashbackCredited = cashbackCredited,
    orderChannel = orderChannel,
    paymentMethod = paymentMethod,
    deliveryAddress = deliveryAddress,
    step = step,
    createdAtMillis = createdAtMillis,
    updatedAtMillis = updatedAtMillis
)

private fun WalletLedgerEntity.toModel() = WalletLedgerEntry(
    id = id,
    userId = mobileKey,
    entryType = entryType,
    amount = amount,
    title = title,
    createdAtMillis = createdAtMillis
)

private fun ShopVoucherEntity.toModel() = ShopVoucher(
    id = id,
    userId = mobileKey,
    voucherCode = voucherCode,
    amount = amount,
    redeemChoice = redeemChoice,
    status = status,
    createdAtMillis = createdAtMillis,
    updatedAtMillis = updatedAtMillis
)

private fun CscTokenEntity.toModel() = CscToken(
    id = id,
    userId = mobileKey,
    tokenCode = tokenCode,
    serviceId = serviceId,
    serviceTitle = serviceTitle,
    applicantName = applicantName,
    mobile = mobile,
    village = village,
    referenceNo = referenceNo,
    documentLabel = documentLabel,
    status = status,
    createdAtMillis = createdAtMillis,
    updatedAtMillis = updatedAtMillis
)
