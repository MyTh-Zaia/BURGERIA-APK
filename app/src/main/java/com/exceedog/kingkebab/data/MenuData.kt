package com.exceedog.kingkebab.data

import androidx.compose.runtime.mutableStateListOf

// Mengikuti tabel kategori di ERD
data class Kategori(
    val idKategori: Int,
    val namaKategori: String
)

// Mengikuti tabel menu di ERD
data class Menu(
    val idMenu: Int,
    val idKategori: Int,
    val namaMenu: String,
    val deskripsi: String,
    val harga: Int,
    val foto: String? = null,     // URL gambar, nanti dari kolom foto di MySQL
    val stok: Int,
    val tersedia: Boolean = true,
    val rating: Double = 0.0      // dummy; nanti dihitung dari tabel review
)

object DummyMenu {

    // Mulai kosong, diisi dari server (tabel kategori dan menu di MySQL)
    val kategori = mutableStateListOf<Kategori>()
    val menu = mutableStateListOf<Menu>()

    fun isi(k: List<Kategori>, m: List<Menu>) {
        kategori.clear()
        kategori.addAll(k)
        menu.clear()
        menu.addAll(m)
    }

    fun perbarui(idMenu: Int, harga: Int? = null, stok: Int? = null, tersedia: Boolean? = null) {
        val i = menu.indexOfFirst { it.idMenu == idMenu }
        if (i < 0) return
        val m = menu[i]
        menu[i] = m.copy(
            harga = harga ?: m.harga,
            stok = stok ?: m.stok,
            tersedia = tersedia ?: m.tersedia
        )
    }

    fun ubahStok(idMenu: Int, selisih: Int) {
        val i = menu.indexOfFirst { it.idMenu == idMenu }
        if (i < 0) return
        val m = menu[i]
        menu[i] = m.copy(stok = (m.stok + selisih).coerceAtLeast(0))
    }
}