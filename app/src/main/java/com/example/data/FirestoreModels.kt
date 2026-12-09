package com.example.data

data class UserProfile(
    val id: String = "",
    val userId: String = "",
    val displayName: String = "Goal Gondia Customer",
    val mobile: String = "",
    val villageAddress: String = SHOP_FULL_ADDRESS,
    val walletId: String = "GG-0000",
    val walletBalance: Int = 0,
    val totalEarned: Int = 0,
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
)

data class KiranaOrder(
    val id: String = "",
    val userId: String = "",
    val orderCode: String = "",
    val itemsSummary: String = "",
    val netPaid: Int = 0,
    val walletUsed: Int = 0,
    val cashbackEarn: Int = 0,
    val cashbackCredited: Boolean = false,
    val orderChannel: String = "ONLINE_APP",
    val paymentMethod: String = "Cash on Delivery (COD)",
    val deliveryAddress: String = SHOP_FULL_ADDRESS,
    val step: Int = 0,
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
)

data class WalletLedgerEntry(
    val id: String = "",
    val userId: String = "",
    val entryType: String = "CREDIT",
    val amount: Int = 0,
    val title: String = "",
    val createdAtMillis: Long = 0L
)

data class ShopVoucher(
    val id: String = "",
    val userId: String = "",
    val voucherCode: String = "",
    val amount: Int = 0,
    val redeemChoice: String = "HAND_CASH",
    val status: String = "ACTIVE",
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
)

data class CscToken(
    val id: String = "",
    val userId: String = "",
    val tokenCode: String = "",
    val serviceId: String = "",
    val serviceTitle: String = "",
    val applicantName: String = "",
    val mobile: String = "",
    val village: String = "",
    val referenceNo: String = "",
    val documentLabel: String = "",
    val status: String = "SUBMITTED",
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
)
