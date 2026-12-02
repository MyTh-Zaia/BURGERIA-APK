package com.exceedog.kingkebab.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

// Mengikuti tabel detail_pesanan
data class DetailItem(
    val namaMenu: String,
    val jumlah: Int,
    val hargaSatuan: Int
) {
    val subtotal: Int get() = jumlah * hargaSatuan
}

// Mengikuti tabel pesanan + pembayaran (+ review)
data class Pesanan(
    val idPesanan: Int,
    val tipe: String,                 // ambil / antar
    val alamat: String?,              // null jika ambil
    val status: String,               // menunggu, diproses, siap, diantar, selesai, dibatalkan
    val totalHarga: Int,
    val catatan: String,
    val waktu: String,
    val items: List<DetailItem>,
    val metode: String,               // tunai / online
    val tipePembayaran: String?,
    val statusBayar: String,          // belum_bayar, menunggu, lunas, ...
    val orderIdGateway: String?,
    val rating: Int? = null,
    val komentar: String? = null,
    val emailPemesan: String = "",
    val namaPemesan: String = "",
    val waktuBayar: String? = null,
    val redirectUrl: String? = null
)

class OrderViewModel : ViewModel() {

    val daftarPesanan = mutableStateListOf<Pesanan>()

    var isLoading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var sukses by mutableStateOf(false)
        private set
    // Alamat halaman pembayaran Midtrans yang sedang dibuka (null = tidak ada)
    var urlBayar by mutableStateOf<String?>(null)
        private set

    fun bukaBayar(url: String) { urlBayar = url }
    fun tutupBayar() { urlBayar = null }

    fun clearError() { error = null }
    fun tutupSukses() { sukses = false }

    fun reset() {
        daftarPesanan.clear()
        error = null
        sukses = false
    }

    // Ambil pesanan milik pengguna yang login dari database
    fun muat() {
        viewModelScope.launch {
            OrderRepository.daftar().onSuccess {
                daftarPesanan.clear()
                daftarPesanan.addAll(it)
            }
        }
    }

    fun buat(
        cart: Map<Int, Int>,
        tipe: String,
        alamat: String,
        catatan: String,
        metode: String,
        onBerhasil: () -> Unit = {}
    ) {
        viewModelScope.launch {
            isLoading = true
            error = null
            OrderRepository.buat(cart, tipe, alamat, catatan, metode)
                .onSuccess { p ->
                    onBerhasil()
                    // Online: buka halaman Midtrans. Tunai: tampilkan dialog berhasil.
                    if (p.redirectUrl != null) urlBayar = p.redirectUrl else sukses = true
                    muat()
                }
                .onFailure { error = it.message }
            isLoading = false
        }
    }

    fun batalkan(idPesanan: Int) {
        viewModelScope.launch {
            OrderRepository.batal(idPesanan)
                .onSuccess { muat() }
                .onFailure { error = it.message }
        }
    }

    fun beriReview(idPesanan: Int, rating: Int, komentar: String) {
        viewModelScope.launch {
            OrderRepository.review(idPesanan, rating, komentar)
                .onSuccess { muat() }
                .onFailure { error = it.message }
        }
    }

    // ---- Admin: semua lewat server ----
    fun muatSemua() {
        viewModelScope.launch {
            OrderRepository.semua()
                .onSuccess {
                    daftarPesanan.clear()
                    daftarPesanan.addAll(it)
                }
                .onFailure { error = it.message }
        }
    }

    private fun aksiAdmin(panggil: suspend () -> Result<MessageRes>) {
        viewModelScope.launch {
            panggil().onFailure { error = it.message }
            muatSemua()
        }
    }

    fun lanjutStatus(idPesanan: Int) = aksiAdmin { OrderRepository.adminLanjut(idPesanan) }
    fun tandaiLunas(idPesanan: Int) = aksiAdmin { OrderRepository.adminLunas(idPesanan) }
    fun batalkanAdmin(idPesanan: Int) = aksiAdmin { OrderRepository.adminBatal(idPesanan) }
}

// Alur status sesuai jenis pesanan
fun statusBerikut(tipe: String, status: String): String? {
    val alur = if (tipe == "antar")
        listOf("menunggu", "diproses", "diantar", "selesai")
    else
        listOf("menunggu", "diproses", "siap", "selesai")
    val i = alur.indexOf(status)
    return if (i in 0 until alur.lastIndex) alur[i + 1] else null
}