package com.exceedog.kingkebab.data

object OrderRepository {

    suspend fun semua(): Result<List<Pesanan>> =
        AuthRepository.panggil { ApiClient.api.adminPesanan() }

    suspend fun adminLanjut(id: Int): Result<MessageRes> =
        AuthRepository.panggil { ApiClient.api.adminLanjut(id) }

    suspend fun adminLunas(id: Int): Result<MessageRes> =
        AuthRepository.panggil { ApiClient.api.adminLunas(id) }

    suspend fun adminBatal(id: Int): Result<MessageRes> =
        AuthRepository.panggil { ApiClient.api.adminBatal(id) }

    suspend fun adminUbahMenu(id: Int, harga: Int?, stok: Int?, tersedia: Boolean?): Result<MessageRes> =
        AuthRepository.panggil { ApiClient.api.adminUbahMenu(id, MenuUbahReq(harga, stok, tersedia)) }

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

    suspend fun alamatDaftar(): Result<List<AlamatDto>> =
        AuthRepository.panggil { ApiClient.api.getAlamat() }

    suspend fun alamatSimpan(alamat: String): Result<AlamatDto> =
        AuthRepository.panggil { ApiClient.api.simpanAlamat(AlamatReq(alamat)) }
}