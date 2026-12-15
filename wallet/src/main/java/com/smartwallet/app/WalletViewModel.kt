package com.smartwallet.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WalletViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = WalletDatabase.get(application).walletDao()

    val items = dao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun add(item: WalletItem) = viewModelScope.launch { dao.insert(item) }

    fun delete(id: Long) = viewModelScope.launch { dao.delete(id) }

    fun toggleFavorite(item: WalletItem) =
        viewModelScope.launch { dao.setFavorite(item.id, !item.favorite) }

    fun bestMatch(merchant: String): WalletItem? =
        MerchantMatchEngine.bestMatch(merchant, items.value)
}
