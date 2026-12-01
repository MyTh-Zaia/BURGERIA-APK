package com.exceedog.kingkebab.data

import com.google.gson.Gson
import retrofit2.Response
import java.io.IOException

object AuthRepository {

    private val gson = Gson()

    // Membungkus panggilan API: sukses, pesan error dari server, atau gagal terhubung
    suspend fun <T> panggil(block: suspend () -> Response<T>): Result<T> =
        try {
            val r = block()
            if (r.isSuccessful) {
                val body = r.body()
                if (body != null) Result.success(body)
                else Result.failure(Exception("Respons kosong dari server"))
            } else {
                val pesan = try {
                    gson.fromJson(r.errorBody()?.string(), MessageRes::class.java)?.message
                } catch (e: Exception) {
                    null
                }
                Result.failure(Exception(pesan ?: "Terjadi kesalahan (${r.code()})"))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Pastikan backend menyala."))
        } catch (e: Exception) {
            Result.failure(Exception("Terjadi kesalahan: ${e.message}"))
        }

    suspend fun login(email: String, password: String): Result<LoginRes> =
        panggil { ApiClient.api.login(LoginReq(email.trim(), password)) }

    suspend fun register(nama: String, email: String, password: String): Result<Unit> =
        panggil { ApiClient.api.register(RegisterReq(nama.trim(), email.trim(), password)) }
            .map { }

    suspend fun verifyOtp(email: String, kode: String, tipe: String): Result<VerifyRes> =
        panggil { ApiClient.api.verifyOtp(VerifyReq(email, kode, tipe)) }

    suspend fun resendOtp(email: String, tipe: String): Result<Unit> =
        panggil { ApiClient.api.resendOtp(ResendReq(email, tipe)) }
            .map { }

    suspend fun forgotPassword(email: String): Result<Unit> =
        panggil { ApiClient.api.forgotPassword(ForgotReq(email.trim())) }
            .map { }

    suspend fun resetPassword(email: String, resetToken: String, password: String): Result<Unit> =
        panggil { ApiClient.api.resetPassword(ResetReq(email, resetToken, password)) }
            .map { }
}