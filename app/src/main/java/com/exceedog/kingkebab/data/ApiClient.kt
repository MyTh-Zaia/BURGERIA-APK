package com.exceedog.kingkebab.data

import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// ----- Auth -----
data class RegisterReq(val nama: String, val email: String, val password: String, val noHp: String? = null)
data class VerifyReq(val email: String, val kode: String, val tipe: String)
data class ResendReq(val email: String, val tipe: String)
data class LoginReq(val email: String, val password: String)
data class ForgotReq(val email: String)
data class ResetReq(val email: String, val resetToken: String, val password: String)

data class MessageRes(val message: String? = null)
data class VerifyRes(val message: String? = null, val resetToken: String? = null)
data class UserDto(
    val idUser: Int,
    val nama: String,
    val email: String,
    val noHp: String? = null,
    val role: String
)
data class LoginRes(val message: String? = null, val token: String, val user: UserDto)

// ----- Pesanan -----
data class ItemReq(val idMenu: Int, val jumlah: Int)
data class BuatPesananReq(
    val items: List<ItemReq>,
    val tipe: String,
    val alamat: String,
    val catatan: String,
    val metode: String
)
data class ReviewReq(val rating: Int, val komentar: String)
data class MenuUbahReq(val harga: Int? = null, val stok: Int? = null, val tersedia: Boolean? = null)

data class AlamatDto(
    val idAlamat: Int,
    val label: String,
    val alamatLengkap: String,
    val catatan: String? = null
)
data class AlamatReq(val alamat: String, val label: String? = null)

interface ApiService {
    @GET("api/kategori")
    suspend fun getKategori(): List<Kategori>

    @GET("api/menu")
    suspend fun getMenu(): List<Menu>

    @POST("api/auth/register")
    suspend fun register(@Body body: RegisterReq): Response<MessageRes>

    @POST("api/auth/verify-otp")
    suspend fun verifyOtp(@Body body: VerifyReq): Response<VerifyRes>

    @POST("api/auth/resend-otp")
    suspend fun resendOtp(@Body body: ResendReq): Response<MessageRes>

    @POST("api/auth/login")
    suspend fun login(@Body body: LoginReq): Response<LoginRes>

    @POST("api/auth/forgot-password")
    suspend fun forgotPassword(@Body body: ForgotReq): Response<MessageRes>

    @POST("api/auth/reset-password")
    suspend fun resetPassword(@Body body: ResetReq): Response<MessageRes>

    @POST("api/pesanan")
    suspend fun buatPesanan(@Body body: BuatPesananReq): Response<Pesanan>

    @GET("api/pesanan")
    suspend fun getPesanan(): Response<List<Pesanan>>

    @POST("api/pesanan/{id}/batal")
    suspend fun batalPesanan(@Path("id") id: Int): Response<MessageRes>

    @POST("api/pesanan/{id}/review")
    suspend fun beriReview(@Path("id") id: Int, @Body body: ReviewReq): Response<MessageRes>

    @GET("api/alamat")
    suspend fun getAlamat(): Response<List<AlamatDto>>

    @POST("api/alamat")
    suspend fun simpanAlamat(@Body body: AlamatReq): Response<AlamatDto>

    // ----- Admin -----
    @GET("api/admin/pesanan")
    suspend fun adminPesanan(): Response<List<Pesanan>>

    @POST("api/admin/pesanan/{id}/lanjut")
    suspend fun adminLanjut(@Path("id") id: Int): Response<MessageRes>

    @POST("api/admin/pesanan/{id}/lunas")
    suspend fun adminLunas(@Path("id") id: Int): Response<MessageRes>

    @POST("api/admin/pesanan/{id}/batal")
    suspend fun adminBatal(@Path("id") id: Int): Response<MessageRes>

    @PUT("api/admin/menu/{id}")
    suspend fun adminUbahMenu(@Path("id") id: Int, @Body body: MenuUbahReq): Response<MessageRes>
}

object ApiClient {
    // 10.0.2.2 = "localhost" laptop, dilihat dari emulator Android
    const val BASE_URL = "http://10.0.2.2:3000/"

    // Token login; otomatis dipasang di header setiap permintaan
    @Volatile
    var token: String = ""

    private val client = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val req = chain.request().newBuilder().apply {
                if (token.isNotBlank()) header("Authorization", "Bearer $token")
            }.build()
            chain.proceed(req)
        }
        .build()

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}