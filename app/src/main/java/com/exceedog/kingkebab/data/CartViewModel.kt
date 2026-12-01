package com.exceedog.kingkebab.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class CartViewModel : ViewModel() {

    // idMenu -> jumlah
    val items = mutableStateMapOf<Int, Int>()

    // "ambil" atau "antar" (sesuai pesanan.tipe_pesanan)
    var tipe by mutableStateOf("ambil")
        private set

    var catatan by mutableStateOf("")
        private set

    val totalItem: Int get() = items.values.sum()

    val totalHarga: Int
        get() = items.entries.sumOf { (id, qty) ->
            (DummyMenu.menu.find { it.idMenu == id }?.harga ?: 0) * qty
        }

    fun pilihTipe(t: String) { tipe = t }

    fun ubahCatatan(c: String) { catatan = c }

    fun tambah(idMenu: Int) {
        val menu = DummyMenu.menu.find { it.idMenu == idMenu } ?: return
        val sekarang = items[idMenu] ?: 0
        if (sekarang < menu.stok) items[idMenu] = sekarang + 1   // tidak melebihi stok
    }

    fun kurang(idMenu: Int) {
        val sekarang = items[idMenu] ?: return
        if (sekarang <= 1) items.remove(idMenu) else items[idMenu] = sekarang - 1
    }

    fun kosongkan() {
        items.clear()
        catatan = ""
    }
}