package com.exceedog.kingkebab.ui.checkout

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.exceedog.kingkebab.R
import com.exceedog.kingkebab.data.DummyMenu
import com.exceedog.kingkebab.ui.components.ButtonLabel
import com.exceedog.kingkebab.ui.home.ALAMAT_STAND
import com.exceedog.kingkebab.ui.splash.Poppins
import com.exceedog.kingkebab.ui.theme.KingKebabTheme
import java.text.NumberFormat
import java.util.Locale

private const val MIN_ANTAR = 30000

private val BrandRed = Color(0xFFEF2A39)
private val DarkText = Color(0xFF32343E)
private val GrayText = Color(0xFF6B6B6B)
private val FieldBg = Color(0xFFF0F5FA)

@Composable
fun CheckoutScreen(
    modifier: Modifier = Modifier,
    cart: Map<Int, Int> = emptyMap(),
    tipe: String = "ambil",
    alamat: String = "",
    catatan: String = "",
    onTipeChange: (String) -> Unit = {},
    onPilihAlamat: () -> Unit = {},
    isLoading: Boolean = false,
    errorMessage: String? = null,
    sukses: Boolean = false,
    onBack: () -> Unit = {},
    onBuat: (metode: String, tipePembayaran: String?) -> Unit = { _, _ -> },
    onSelesai: () -> Unit = {}
) {
    var metode by remember { mutableStateOf("tunai") }
    var showMidtrans by remember { mutableStateOf(false) }

    val baris = cart.mapNotNull { (id, qty) ->
        DummyMenu.menu.find { it.idMenu == id }?.let { it to qty }
    }
    val total = baris.sumOf { (m, q) -> m.harga * q }
    val alamatKosong = tipe == "antar" && alamat.isBlank()
    val kurangMinimum = tipe == "antar" && total < MIN_ANTAR

    // ===== Dialog simulasi Midtrans =====
    if (showMidtrans) {
        AlertDialog(
            onDismissRequest = { showMidtrans = false },
            containerColor = Color.White,
            title = {
                Text(
                    "Midtrans Sandbox (simulasi)",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 17.sp,
                    color = DarkText
                )
            },
            text = {
                Text(
                    "Total ${rupiah(total)}. Pada aplikasi sebenarnya, halaman Midtrans " +
                            "akan menampilkan daftar metode pembayaran (QRIS, transfer bank, " +
                            "e-wallet, dan lainnya) untuk dipilih di sana.",
                    fontFamily = Poppins,
                    fontSize = 13.sp,
                    color = GrayText
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showMidtrans = false
                    // Sementara: jenis pembayaran diisi "qris" sebagai hasil simulasi.
                    // Nanti nilainya diambil dari respons Midtrans.
                    onBuat("online", "qris")
                }) {
                    Text("Bayar", fontFamily = Poppins, fontWeight = FontWeight.SemiBold, color = BrandRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showMidtrans = false }) {
                    Text("Batal", fontFamily = Poppins, color = GrayText)
                }
            }
        )
    }

    // ===== Dialog berhasil =====
    if (sukses) {
        AlertDialog(
            onDismissRequest = {},
            containerColor = Color.White,
            title = {
                Text(
                    "Pesanan berhasil dibuat",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    color = DarkText
                )
            },
            text = {
                Text(
                    if (metode == "online") "Pembayaran online diterima. Pesananmu sedang diproses."
                    else "Silakan bayar tunai saat pesanan diambil atau diantar.",
                    fontFamily = Poppins,
                    fontSize = 14.sp,
                    color = GrayText
                )
            },
            confirmButton = {
                TextButton(onClick = onSelesai) {
                    Text("OK", fontFamily = Poppins, fontWeight = FontWeight.SemiBold, color = BrandRed)
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
    ) {
        // ===== Header =====
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(FieldBg)
                    .clickable { onBack() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_back),
                    contentDescription = "Kembali",
                    tint = DarkText,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(Modifier.size(16.dp))
            Text(
                "Pembayaran",
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp,
                color = DarkText
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Ringkasan pesanan
            item { JudulBagian("Pesananmu") }
            items(baris.size) { i ->
                val (menu, qty) = baris[i]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(FieldBg)
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        if (menu.foto != null) {
                            AsyncImage(
                                model = menu.foto,
                                contentDescription = menu.namaMenu,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.logo),
                                contentDescription = menu.namaMenu,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(4.dp)
                            )
                        }
                    }

                    Spacer(Modifier.size(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            menu.namaMenu,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = DarkText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "$qty × ${rupiah(menu.harga)}",
                            fontFamily = Poppins,
                            fontSize = 12.sp,
                            color = GrayText
                        )
                    }

                    Text(
                        rupiah(menu.harga * qty),
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = BrandRed
                    )
                }
            }

            // Jenis pesanan
            item {
                Spacer(Modifier.height(8.dp))
                JudulBagian("Jenis pesanan")
            }
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(BrandRed.copy(alpha = 0.08f))
                        .padding(12.dp)
                ) {
                    TipeToggle(selected = tipe, onSelect = onTipeChange)
                    Spacer(Modifier.height(12.dp))

                    if (tipe == "antar") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onPilihAlamat() },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.location),
                                contentDescription = "Location",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.size(8.dp))
                            Text(
                                alamat.ifBlank { "Pilih alamat pengantaran" },
                                fontFamily = Poppins,
                                fontSize = 13.sp,
                                color = DarkText,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                if (alamat.isBlank()) "Pilih" else "Ubah",
                                fontFamily = Poppins,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = BrandRed
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Estimasi tiba 30-45 menit · Ongkir gratis · Minimal pesanan ${rupiah(MIN_ANTAR)}",
                            fontFamily = Poppins,
                            fontSize = 12.sp,
                            color = GrayText
                        )
                    } else {
                        Row(verticalAlignment = Alignment.Top) {
                            Image(
                                painter = painterResource(id = R.drawable.stand),
                                contentDescription = "Stand",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.size(8.dp))
                            Column {
                                Text(
                                    ALAMAT_STAND,
                                    fontFamily = Poppins,
                                    fontSize = 13.sp,
                                    color = DarkText,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "Siap diambil sekitar 15 menit",
                                    fontFamily = Poppins,
                                    fontSize = 12.sp,
                                    color = GrayText
                                )
                            }
                        }
                    }

                    if (catatan.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Catatan: $catatan",
                            fontFamily = Poppins,
                            fontSize = 12.sp,
                            color = GrayText
                        )
                    }
                }
            }

            // Metode pembayaran
            item {
                Spacer(Modifier.height(8.dp))
                JudulBagian("Metode pembayaran")
            }
            item {
                PayOption(
                    judul = "Tunai",
                    deskripsi = "Bayar langsung saat pesanan diambil atau diantar",
                    aktif = metode == "tunai",
                    onClick = { metode = "tunai" }
                )
            }
            item {
                PayOption(
                    judul = "Online (Midtrans)",
                    deskripsi = "Pilih metode pembayaran di halaman Midtrans",
                    aktif = metode == "online",
                    onClick = { metode = "online" }
                )
            }
        }

        // ===== Total + tombol =====
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(FieldBg)
                .navigationBarsPadding()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Total",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    color = DarkText
                )
                Text(
                    rupiah(total),
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    color = BrandRed
                )
            }
            if (alamatKosong) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Pilih alamat pengantaran dulu, atau ganti ke Ambil.",
                    fontFamily = Poppins,
                    fontSize = 12.sp,
                    color = BrandRed
                )
            } else if (kurangMinimum) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Minimal pesanan antar ${rupiah(MIN_ANTAR)}. Tambah ${rupiah(MIN_ANTAR - total)} lagi, atau pilih Ambil.",
                    fontFamily = Poppins,
                    fontSize = 12.sp,
                    color = BrandRed
                )
            }
            if (errorMessage != null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    errorMessage,
                    fontFamily = Poppins,
                    fontSize = 12.sp,
                    color = BrandRed
                )
            }
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = {
                    if (metode == "online") showMidtrans = true
                    else onBuat("tunai", null)
                },
                enabled = baris.isNotEmpty() && !alamatKosong && !kurangMinimum && !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrandRed,
                    contentColor = Color.White,
                    disabledContainerColor = BrandRed.copy(alpha = 0.4f),
                    disabledContentColor = Color.White
                )
            ) {
                ButtonLabel("BUAT PESANAN", isLoading)
            }
        }
    }
}

@Composable
private fun JudulBagian(teks: String) {
    Text(
        teks,
        fontFamily = Poppins,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        color = DarkText
    )
}

@Composable
private fun RadioDot(aktif: Boolean) {
    Box(
        modifier = Modifier
            .size(20.dp)
            .clip(CircleShape)
            .border(2.dp, if (aktif) BrandRed else Color(0xFFB0B0B0), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (aktif) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(BrandRed)
            )
        }
    }
}

@Composable
private fun PayOption(judul: String, deskripsi: String, aktif: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (aktif) BrandRed.copy(alpha = 0.08f) else FieldBg)
            .border(
                1.5.dp,
                if (aktif) BrandRed else Color.Transparent,
                RoundedCornerShape(14.dp)
            )
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioDot(aktif)
        Spacer(Modifier.size(12.dp))
        Column {
            Text(
                judul,
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = DarkText
            )
            Text(
                deskripsi,
                fontFamily = Poppins,
                fontSize = 12.sp,
                color = GrayText
            )
        }
    }
}

@Composable
private fun TipeToggle(selected: String, onSelect: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50))
            .background(Color.White)
            .padding(4.dp)
    ) {
        listOf("ambil" to "Ambil di Stand", "antar" to "Antar").forEach { (key, label) ->
            val aktif = selected == key
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(50))
                    .background(if (aktif) BrandRed else Color.Transparent)
                    .clickable { onSelect(key) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    label,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = if (aktif) Color.White else GrayText
                )
            }
        }
    }
}

private fun rupiah(angka: Int): String =
    "Rp " + NumberFormat.getInstance(Locale("id", "ID")).format(angka)

@Preview(showBackground = true)
@Composable
fun CheckoutScreenPreview() {
    KingKebabTheme {
        CheckoutScreen(cart = mapOf(1 to 2, 5 to 1), tipe = "ambil")
    }
}