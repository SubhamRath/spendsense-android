package com.smartwallet.app

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class RewardType(val label: String) {
    GIFT_CARD("Gift card"),
    COUPON("Coupon"),
    VOUCHER("Voucher"),
    LOYALTY_CARD("Loyalty card"),
    STORE_CREDIT("Store credit"),
    REWARD_POINTS("Reward points"),
    CASHBACK("Cashback")
}

@Entity(tableName = "wallet_items")
data class WalletItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val merchant: String,
    val title: String,
    val type: RewardType,
    val code: String = "",
    val pin: String = "",
    val value: Double = 0.0,
    val currency: String = "INR",
    val expiresAt: Long? = null,
    val notes: String = "",
    val favorite: Boolean = false
)
