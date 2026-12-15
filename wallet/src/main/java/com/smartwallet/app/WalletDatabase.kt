package com.smartwallet.app

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Room
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import kotlinx.coroutines.flow.Flow

class WalletConverters {
    @TypeConverter
    fun fromRewardType(type: RewardType): String = type.name

    @TypeConverter
    fun toRewardType(value: String): RewardType = RewardType.valueOf(value)
}

@Dao
interface WalletDao {
    @Query("SELECT * FROM wallet_items ORDER BY favorite DESC, merchant ASC, title ASC")
    fun observeAll(): Flow<List<WalletItem>>

    @Insert
    suspend fun insert(item: WalletItem)

    @Query("DELETE FROM wallet_items WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("UPDATE wallet_items SET favorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: Long, favorite: Boolean)
}

@Database(entities = [WalletItem::class], version = 1, exportSchema = false)
@TypeConverters(WalletConverters::class)
abstract class WalletDatabase : androidx.room.RoomDatabase() {
    abstract fun walletDao(): WalletDao

    companion object {
        @Volatile private var INSTANCE: WalletDatabase? = null

        fun get(context: Context): WalletDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    WalletDatabase::class.java,
                    "smart-wallet.db"
                ).build().also { INSTANCE = it }
            }
    }
}
