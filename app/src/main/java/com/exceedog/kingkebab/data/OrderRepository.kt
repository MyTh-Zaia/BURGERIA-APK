package com.exceedog.kingkebab.data

object OrderRepository {

    suspend fun buat(
        cart: Map<Int, Int>,
        tipe: String,
        alamat: String,
        catatan: String,
        metode: String
    ): Result<Pesanan> =
        AuthRepository.panggil {
            ApiClient.api.buatPesanan(
                BuatPesananReq(
                    items = cart.map { ItemReq(it.key, it.value) },
                    tipe = tipe,
                    alamat = alamat,
                    catatan = catatan,
                    metode = metode
                )
            )
        }

    suspend fun daftar(): Result<List<Pesanan>> =
        AuthRepository.panggil { ApiClient.api.getPesanan() }

    suspend fun batal(id: Int): Result<MessageRes> =
        AuthRepository.panggil { ApiClient.api.batalPesanan(id) }

    suspend fun review(id: Int, rating: Int, komentar: String): Result<MessageRes> =
        AuthRepository.panggil { ApiClient.api.beriReview(id, ReviewReq(rating, komentar)) }
}