package com.smartwallet.app

object MerchantMatchEngine {
    fun bestMatch(query: String, rewards: List<WalletItem>): WalletItem? {
        val normalized = query.trim().lowercase()
        if (normalized.isEmpty()) return null

        return rewards
            .filter {
                val merchant = it.merchant.lowercase()
                merchant.contains(normalized) || normalized.contains(merchant)
            }
            .sortedWith(
                compareByDescending<WalletItem> { it.favorite }
                    .thenByDescending { it.value }
                    .thenBy { it.expiresAt ?: Long.MAX_VALUE }
            )
            .firstOrNull()
    }
}
