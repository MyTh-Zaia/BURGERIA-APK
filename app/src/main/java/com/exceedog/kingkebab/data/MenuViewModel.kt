package com.exceedog.kingkebab.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class MenuViewModel : ViewModel() {

    var isLoading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    fun muat() {
        viewModelScope.launch {
            isLoading = true
            error = null
            try {
                val kategori = ApiClient.api.getKategori()
                val menu = ApiClient.api.getMenu()
                DummyMenu.isi(kategori, menu)
            } catch (e: Exception) {
                error = "Tidak dapat terhubung ke server. Pastikan backend sudah menyala."
            }
            isLoading = false
        }
    }

    // Admin: ubah harga, stok, atau ketersediaan di database, lalu muat ulang menu
    fun ubah(idMenu: Int, harga: Int? = null, stok: Int? = null, tersedia: Boolean? = null) {
        viewModelScope.launch {
            OrderRepository.adminUbahMenu(idMenu, harga, stok, tersedia)
                .onSuccess { muat() }
                .onFailure { error = it.message }
        }
    }
}