package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey val mobileKey: String,
    val displayName: String,
    val mobile: String,
    val villageAddress: String,
    val walletId: String,
    val walletBalance: Int,
    val totalEarned: Int,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

@Entity(tableName = "kirana_orders")
data class KiranaOrderEntity(
    @PrimaryKey val id: String,
    val mobileKey: String,
    val orderCode: String,
    val itemsSummary: String,
    val netPaid: Int,
    val walletUsed: Int,
    val cashbackEarn: Int,
    val cashbackCredited: Boolean,
    val orderChannel: String,
    val paymentMethod: String,
    val deliveryAddress: String,
    val step: Int,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

@Entity(tableName = "wallet_ledger")
data class WalletLedgerEntity(
    @PrimaryKey val id: String,
    val mobileKey: String,
    val entryType: String,
    val amount: Int,
    val title: String,
    val createdAtMillis: Long
)

@Entity(tableName = "shop_vouchers")
data class ShopVoucherEntity(
    @PrimaryKey val id: String,
    val mobileKey: String,
    val voucherCode: String,
    val amount: Int,
    val redeemChoice: String,
    val status: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

@Entity(tableName = "csc_tokens")
data class CscTokenEntity(
    @PrimaryKey val id: String,
    val mobileKey: String,
    val tokenCode: String,
    val serviceId: String,
    val serviceTitle: String,
    val applicantName: String,
    val mobile: String,
    val village: String,
    val referenceNo: String,
    val documentLabel: String,
    val status: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

@Dao
interface GoalGondiaDao {
    @Query("SELECT * FROM user_profiles WHERE mobileKey = :mobileKey LIMIT 1")
    fun observeProfile(mobileKey: String): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profiles WHERE mobileKey = :mobileKey LIMIT 1")
    suspend fun getProfileOnce(mobileKey: String): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    @Query("UPDATE user_profiles SET displayName = :name, mobile = :mobile, villageAddress = :address, updatedAtMillis = :now WHERE mobileKey = :mobileKey")
    suspend fun updateProfileDetails(mobileKey: String, name: String, mobile: String, address: String, now: Long)

    @Query("UPDATE user_profiles SET walletBalance = :balance, totalEarned = :earned, updatedAtMillis = :now WHERE mobileKey = :mobileKey")
    suspend fun updateWalletStats(mobileKey: String, balance: Int, earned: Int, now: Long)

    @Query("UPDATE user_profiles SET walletBalance = :balance, updatedAtMillis = :now WHERE mobileKey = :mobileKey")
    suspend fun updateWalletBalance(mobileKey: String, balance: Int, now: Long)

    @Query("SELECT * FROM kirana_orders WHERE mobileKey = :mobileKey ORDER BY createdAtMillis DESC")
    fun observeOrders(mobileKey: String): Flow<List<KiranaOrderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: KiranaOrderEntity)

    @Query("UPDATE kirana_orders SET step = :step, cashbackCredited = :credited, updatedAtMillis = :now WHERE id = :orderId")
    suspend fun updateOrderProgress(orderId: String, step: Int, credited: Boolean, now: Long)

    @Query("SELECT * FROM wallet_ledger WHERE mobileKey = :mobileKey ORDER BY createdAtMillis DESC")
    fun observeLedger(mobileKey: String): Flow<List<WalletLedgerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLedgerEntry(entry: WalletLedgerEntity)

    @Query("SELECT * FROM shop_vouchers WHERE mobileKey = :mobileKey ORDER BY createdAtMillis DESC")
    fun observeVouchers(mobileKey: String): Flow<List<ShopVoucherEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVoucher(voucher: ShopVoucherEntity)

    @Query("UPDATE shop_vouchers SET status = :status, updatedAtMillis = :now WHERE id = :voucherId")
    suspend fun updateVoucherStatus(voucherId: String, status: String, now: Long)

    @Query("SELECT * FROM csc_tokens WHERE mobileKey = :mobileKey ORDER BY createdAtMillis DESC")
    fun observeCscTokens(mobileKey: String): Flow<List<CscTokenEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCscToken(token: CscTokenEntity)
}

@Database(
    entities = [
        UserProfileEntity::class,
        KiranaOrderEntity::class,
        WalletLedgerEntity::class,
        ShopVoucherEntity::class,
        CscTokenEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class GoalGondiaDatabase : RoomDatabase() {
    abstract fun dao(): GoalGondiaDao

    companion object {
        @Volatile
        private var INSTANCE: GoalGondiaDatabase? = null

        fun getInstance(context: Context): GoalGondiaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GoalGondiaDatabase::class.java,
                    "goal_gondia_local.db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
        }
    }
}
