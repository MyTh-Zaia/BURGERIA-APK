package com.exceedog.kingkebab.ui.orders

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.painterResource
import com.exceedog.kingkebab.R
import com.exceedog.kingkebab.data.DetailItem
import com.exceedog.kingkebab.data.Pesanan
import com.exceedog.kingkebab.data.statusBerikut
import com.exceedog.kingkebab.ui.splash.Poppins
import com.exceedog.kingkebab.ui.theme.KingKebabTheme
import java.text.NumberFormat
import java.util.Locale

private val BrandRed = Color(0xFFEF2A39)
private val DarkText = Color(0xFF32343E)
private val GrayText = Color(0xFF6B6B6B)
private val FieldBg = Color(0xFFF0F5FA)
private val Green = Color(0xFF2E9E5B)
private val Orange = Color(0xFFFF9633)
private val Blue = Color(0xFF1A5FB4)

@Composable
fun OrdersContent(
    modifier: Modifier = Modifier,
    pesanan: List<Pesanan>,
    onBatal: (Int) -> Unit,
    onLanjutStatus: (Int) -> Unit,
    onReview: (Int, Int, String) -> Unit,
    onBayar: (String) -> Unit = {}
) {
    var batalId by remember { mutableStateOf<Int?>(null) }
    var reviewId by remember { mutableStateOf<Int?>(null) }

    // ===== Dialog konfirmasi batal =====
    batalId?.let { id ->
        AlertDialog(
            onDismissRequest = { batalId = null },
            containerColor = Color.White,
            title = {
                Text(
                    "Batalkan pesanan #$id?",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 17.sp,
                    color = DarkText
                )
            },
            text = {
                Text(
                    "Pesanan yang dibatalkan tidak dapat dikembalikan.",
                    fontFamily = Poppins,
                    fontSize = 13.sp,
                    color = GrayText
                )
            },
            confirmButton = {
                TextButton(onClick = { onBatal(id); batalId = null }) {
                    Text("Ya, batalkan", fontFamily = Poppins, fontWeight = FontWeight.SemiBold, color = BrandRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { batalId = null }) {
                    Text("Tidak", fontFamily = Poppins, color = GrayText)
                }
            }
        )
    }

    // ===== Dialog ulasan =====
    reviewId?.let { id ->
        ReviewDialog(
            idPesanan = id,
            onDismiss = { reviewId = null },
            onKirim = { rating, komentar ->
                onReview(id, rating, komentar)
                reviewId = null
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
    ) {
        Text(
            text = "Pesanan Saya",
            fontFamily = Poppins,
            fontWeight = FontWeight.SemiBold,
            fontSize = 22.sp,
            color = DarkText,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 8.dp)
        )

        if (pesanan.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.receipt),
                    contentDescription = "Belum ada pesanan",
                    modifier = Modifier.size(80.dp)
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    "Belum ada pesanan",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    color = DarkText
                )
                Text(
                    "Pesanan yang kamu buat akan muncul di sini",
                    fontFamily = Poppins,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    color = GrayText
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(pesanan, key = { it.idPesanan }) { p ->
                    OrderCard(
                        p = p,
                        onBatal = { batalId = p.idPesanan },
                        onReview = { reviewId = p.idPesanan },
                        onBayar = { p.redirectUrl?.let(onBayar) },
                        onLanjutStatus = { onLanjutStatus(p.idPesanan) }
                    )
                }
            }
        }
    }
}

@Composable
private fun OrderCard(
    p: Pesanan,
    onBatal: () -> Unit,
    onReview: () -> Unit,
    onBayar: () -> Unit,
    onLanjutStatus: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(FieldBg)
            .padding(16.dp)
    ) {
        // Judul + status
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Pesanan #${p.idPesanan}",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    color = DarkText
                )
                Text(
                    p.waktu,
                    fontFamily = Poppins,
                    fontSize = 12.sp,
                    color = GrayText
                )
            }
            StatusChip(p.status)
        }

        Spacer(Modifier.height(12.dp))

        // Isi pesanan
        p.items.forEach { item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "${item.jumlah}× ${item.namaMenu}",
                    fontFamily = Poppins,
                    fontSize = 13.sp,
                    color = DarkText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    rupiah(item.subtotal),
                    fontFamily = Poppins,
                    fontSize = 13.sp,
                    color = GrayText
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Jenis pesanan
        if (p.tipe == "antar") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.ic_delivery),
                    contentDescription = "Delivery",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.size(6.dp))
                Text(
                    text = "Diantar ke: ${p.alamat ?: "-"}",
                    fontFamily = Poppins,
                    fontSize = 12.sp,
                    color = DarkText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.stand),
                    contentDescription = "Stand",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.size(6.dp))
                Text(
                    text = "Ambil di stand",
                    fontFamily = Poppins,
                    fontSize = 12.sp,
                    color = DarkText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (p.catatan.isNotBlank()) {
            Text(
                "Catatan: ${p.catatan}",
                fontFamily = Poppins,
                fontSize = 12.sp,
                color = GrayText
            )
        }

        Spacer(Modifier.height(10.dp))

        // Pembayaran
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (p.metode == "online")
                    "Online (${p.tipePembayaran ?: "-"})"
                else "Tunai",
                fontFamily = Poppins,
                fontSize = 12.sp,
                color = GrayText
            )
            Text(
                if (p.metode == "tunai" && p.statusBayar == "belum_bayar") "Bayar saat diterima"
                else labelBayar(p.statusBayar),
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = warnaBayar(p.statusBayar)
            )
        }
        if (p.orderIdGateway != null) {
            Text(
                "ID transaksi: ${p.orderIdGateway}",
                fontFamily = Poppins,
                fontSize = 11.sp,
                color = GrayText
            )
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Total",
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = DarkText
            )
            Text(
                rupiah(p.totalHarga),
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                color = BrandRed
            )
        }

        // Ulasan yang sudah ada
        if (p.rating != null) {
            Spacer(Modifier.height(10.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .padding(12.dp)
            ) {
                Text(
                    "Ulasanmu",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    color = GrayText
                )
                Row {
                    (1..5).forEach { n ->
                        Text(
                            "★",
                            fontSize = 18.sp,
                            color = if (n <= p.rating) Orange else Color(0xFFD0D0D0)
                        )
                    }
                }
                if (!p.komentar.isNullOrBlank()) {
                    Text(
                        p.komentar,
                        fontFamily = Poppins,
                        fontSize = 13.sp,
                        color = DarkText
                    )
                }
            }
        }

        if (p.redirectUrl != null && p.status == "menunggu") {
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = onBayar,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrandRed,
                    contentColor = Color.White
                )
            ) {
                Text(
                    "BAYAR SEKARANG",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
            }
        }

        // Tombol aksi
        val bisaBatal = p.status == "menunggu"
        val bisaReview = p.status == "selesai" && p.rating == null
        if (bisaBatal || bisaReview) {
            Spacer(Modifier.height(12.dp))
            if (bisaBatal) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.5.dp, BrandRed, RoundedCornerShape(12.dp))
                        .clickable { onBatal() }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "BATALKAN PESANAN",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = BrandRed
                    )
                }
            }
            if (bisaReview) {
                Button(
                    onClick = onReview,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandRed,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        "BERI ULASAN",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusChip(status: String) {
    val warna = warnaStatus(status)
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(warna.copy(alpha = 0.15f))
            .padding(horizontal = 12.dp, vertical = 5.dp)
    ) {
        Text(
            labelStatus(status),
            fontFamily = Poppins,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            color = warna
        )
    }
}

@Composable
private fun ReviewDialog(
    idPesanan: Int,
    onDismiss: () -> Unit,
    onKirim: (Int, String) -> Unit
) {
    var rating by remember { mutableIntStateOf(0) }
    var komentar by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Text(
                "Ulasan pesanan #$idPesanan",
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 17.sp,
                color = DarkText
            )
        },
        text = {
            Column {
                Text(
                    "Bagaimana pesananmu?",
                    fontFamily = Poppins,
                    fontSize = 13.sp,
                    color = GrayText
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (1..5).forEach { n ->
                        Text(
                            "★",
                            fontSize = 36.sp,
                            color = if (n <= rating) Orange else Color(0xFFD0D0D0),
                            modifier = Modifier.clickable { rating = n }
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                TextField(
                    value = komentar,
                    onValueChange = { if (it.length <= 300) komentar = it },
                    placeholder = {
                        Text("Tulis komentar (opsional)", fontFamily = Poppins, fontSize = 13.sp)
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = FieldBg,
                        unfocusedContainerColor = FieldBg,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onKirim(rating, komentar.trim()) },
                enabled = rating >= 1
            ) {
                Text(
                    "Kirim",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    color = if (rating >= 1) BrandRed else GrayText
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", fontFamily = Poppins, color = GrayText)
            }
        }
    )
}

// ---------- Label dan warna ----------

private fun labelStatus(s: String) = when (s) {
    "menunggu" -> "Menunggu"
    "diproses" -> "Diproses"
    "siap" -> "Siap diambil"
    "diantar" -> "Diantar"
    "selesai" -> "Selesai"
    "dibatalkan" -> "Dibatalkan"
    else -> s
}

private fun warnaStatus(s: String) = when (s) {
    "menunggu" -> Orange
    "diproses", "diantar" -> Blue
    "siap", "selesai" -> Green
    else -> GrayText
}

private fun labelBayar(s: String) = when (s) {
    "belum_bayar" -> "Belum dibayar"
    "menunggu" -> "Menunggu pembayaran"
    "lunas" -> "Lunas"
    "kedaluwarsa" -> "Kedaluwarsa"
    "gagal" -> "Gagal"
    "dibatalkan" -> "Dibatalkan"
    else -> s
}

private fun warnaBayar(s: String) = when (s) {
    "lunas" -> Green
    "belum_bayar", "menunggu" -> Orange
    else -> GrayText
}

private fun rupiah(angka: Int): String =
    "Rp " + NumberFormat.getInstance(Locale("id", "ID")).format(angka)

@Preview(showBackground = true)
@Composable
fun OrdersContentPreview() {
    KingKebabTheme {
        OrdersContent(
            pesanan = listOf(
                Pesanan(
                    idPesanan = 1, tipe = "antar", alamat = "Jl. Gatot Subroto No. 12, Medan",
                    status = "menunggu", totalHarga = 86000, catatan = "Jangan terlalu pedas",
                    waktu = "28 Nov 2026, 12:30",
                    items = listOf(DetailItem("Beef Klasik", 2, 28000), DetailItem("Cheeseburger", 1, 30000)),
                    metode = "tunai", tipePembayaran = null, statusBayar = "belum_bayar", orderIdGateway = null
                )
            ),
            onBatal = {}, onLanjutStatus = {}, onReview = { _, _, _ -> }
        )
    }
}