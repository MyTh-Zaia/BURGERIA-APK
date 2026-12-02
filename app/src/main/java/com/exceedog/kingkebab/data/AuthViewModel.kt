package com.exceedog.kingkebab.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    var isLoading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    var userName by mutableStateOf("")
        private set
    var userEmail by mutableStateOf("")
        private set
    var userHp by mutableStateOf("")
        private set
    var userRole by mutableStateOf("pelanggan")
        private set
    var alamat by mutableStateOf("")
        private set

    // Token login dari server (dipakai endpoint yang butuh login, tahap berikutnya)
    var token by mutableStateOf("")
        private set

    // Email yang sedang menjalani verifikasi OTP, dan token reset dari server
    private var otpEmail = ""
    private var resetToken = ""

    fun clearError() { error = null }

    fun simpanAlamat(a: String) {
        alamat = a
        if (token.isNotBlank()) {
            viewModelScope.launch { OrderRepository.alamatSimpan(a) }
        }
    }

    private fun <T> jalankan(
        panggil: suspend () -> Result<T>,
        aksi: (T) -> Unit
    ) {
        viewModelScope.launch {
            isLoading = true
            error = null
            panggil()
                .onSuccess { aksi(it) }
                .onFailure { error = it.message }
            isLoading = false
        }
    }

    // from = "signup" -> OTP "daftar", selain itu -> OTP "reset"
    private fun tipeOtp(from: String) = if (from == "signup") "daftar" else "reset"

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            error = null

            val r = AuthRepository.login(email, password)
            r.onSuccess {
                ApiClient.token = it.token
                token = it.token
                userName = it.user.nama
                userEmail = it.user.email
                userHp = it.user.noHp.orEmpty()
                userRole = it.user.role
            }

            if (r.isSuccess) {
                // Pelanggan: ambil alamat terakhir dari database supaya tidak ditanya lagi
                if (userRole != "admin") {
                    OrderRepository.alamatDaftar().getOrNull()?.firstOrNull()?.let {
                        alamat = it.alamatLengkap
                    }
                }
                onSuccess()
            } else {
                error = r.exceptionOrNull()?.message
            }
            isLoading = false
        }
    }

    fun register(nama: String, email: String, password: String, onSuccess: () -> Unit) =
        jalankan({ AuthRepository.register(nama, email, password) }) {
            otpEmail = email.trim().lowercase()
            onSuccess()
        }

    fun verifyOtp(kode: String, from: String, onSuccess: () -> Unit) {
        val tipe = tipeOtp(from)
        jalankan({ AuthRepository.verifyOtp(otpEmail, kode, tipe) }) {
            if (tipe == "reset") resetToken = it.resetToken.orEmpty()
            onSuccess()
        }
    }

    fun resendOtp(from: String) =
        jalankan({ AuthRepository.resendOtp(otpEmail, tipeOtp(from)) }) { }

    fun forgotPassword(email: String, onSuccess: () -> Unit) =
        jalankan({ AuthRepository.forgotPassword(email) }) {
            otpEmail = email.trim().lowercase()
            onSuccess()
        }

    fun resetPassword(newPassword: String, onSuccess: () -> Unit) =
        jalankan({ AuthRepository.resetPassword(otpEmail, resetToken, newPassword) }) {
            resetToken = ""
            onSuccess()
        }

    // Sementara hanya mengubah data di aplikasi. Penyimpanan ke tabel users menyusul.
    fun ubahProfil(nama: String, hp: String) {
        userName = nama
        userHp = hp
    }

    fun keluar() {
        ApiClient.token = ""
        token = ""
        userName = ""
        userEmail = ""
        userHp = ""
        userRole = "pelanggan"
        alamat = ""
    }
}