package com.exceedog.kingkebab.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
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
    val waktuBayar: String? = null
)

class OrderViewModel : ViewModel() {

    val daftarPesanan = mutableStateListOf<Pesanan>()

    var isLoading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var sukses by mutableStateOf(false)
        private set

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
                .onSuccess {
                    sukses = true
                    onBerhasil()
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

    // ---- Sementara: fungsi admin masih lokal, diganti endpoint admin di langkah berikutnya ----
    fun batalkanAdmin(idPesanan: Int) {
        val i = daftarPesanan.indexOfFirst { it.idPesanan == idPesanan }
        if (i < 0) return
        val p = daftarPesanan[i]
        if (p.status !in listOf("menunggu", "diproses", "siap", "diantar")) return
        daftarPesanan[i] = p.copy(status = "dibatalkan")
    }

    fun lanjutStatus(idPesanan: Int) {
        val i = daftarPesanan.indexOfFirst { it.idPesanan == idPesanan }
        if (i < 0) return
        val p = daftarPesanan[i]
        val baru = statusBerikut(p.tipe, p.status) ?: return
        if (baru == "selesai" && p.statusBayar != "lunas") return
        daftarPesanan[i] = p.copy(status = baru)
    }

    fun tandaiLunas(idPesanan: Int) {
        val i = daftarPesanan.indexOfFirst { it.idPesanan == idPesanan }
        if (i < 0) return
        val p = daftarPesanan[i]
        if (p.metode != "tunai" || p.statusBayar != "belum_bayar" || p.status == "dibatalkan") return
        daftarPesanan[i] = p.copy(
            statusBayar = "lunas",
            waktuBayar = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")).format(Date())
        )
    }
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