package com.exceedog.kingkebab.ui.admin

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.exceedog.kingkebab.R
import com.exceedog.kingkebab.data.DetailItem
import com.exceedog.kingkebab.data.DummyMenu
import com.exceedog.kingkebab.data.Menu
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
fun AdminScreen(
    modifier: Modifier = Modifier,
    pesanan: List<Pesanan> = emptyList(),
    onLanjutStatus: (Int) -> Unit = {},
    onBatal: (Int) -> Unit = {},
    onLunas: (Int) -> Unit = {},
    onKeluar: () -> Unit = {},
    error: String? = null,
    onTutupError: () -> Unit = {},
    onRefresh: () -> Unit = {},
    onUbahMenu: (Int, Int?, Int?, Boolean?) -> Unit = { _, _, _, _ -> }
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var showKeluar by remember { mutableStateOf(false) }

    BackHandler { showKeluar = true }

    // Muat ulang pesanan setiap tab Pesanan dibuka
    LaunchedEffect(tab) { if (tab == 0) onRefresh() }

    if (showKeluar) {
        AlertDialog(
            onDismissRequest = { showKeluar = false },
            containerColor = Color.White,
            title = {
                Text(
                    "Keluar dari panel admin?",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 17.sp,
                    color = DarkText
                )
            },
            confirmButton = {
                TextButton(onClick = { showKeluar = false; onKeluar() }) {
                    Text("Ya, keluar", fontFamily = Poppins, fontWeight = FontWeight.SemiBold, color = BrandRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showKeluar = false }) {
                    Text("Batal", fontFamily = Poppins, color = GrayText)
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // ===== Header =====
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(BrandRed)
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Panel Admin",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 20.sp,
                    color = Color.White
                )
                Text(
                    "Stand Burger",
                    fontFamily = Poppins,
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
            Text(
                "KELUAR",
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = Color.White,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.25f))
                    .clickable { showKeluar = true }
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        if (error != null) {
            Text(
                text = "$error  (ketuk untuk menutup)",
                fontFamily = Poppins,
                fontSize = 12.sp,
                color = BrandRed,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFFFE5E7))
                    .clickable { onTutupError() }
                    .padding(12.dp)
            )
        }

        Box(modifier = Modifier.weight(1f)) {
            when (tab) {
                0 -> AdminPesananTab(pesanan, onLanjutStatus, onBatal, onLunas)
                1 -> AdminMenuTab(onUbahMenu)
                else -> AdminLaporanTab(pesanan)
            }
        }

        // ===== Navigasi bawah =====
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .border(1.dp, FieldBg)
                .navigationBarsPadding()
                .height(62.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(
                R.drawable.ic_orders to "Pesanan",
                R.drawable.ic_burger to "Menu",
                R.drawable.ic_chart to "Laporan"
            ).forEachIndexed { i, (ikon, label) ->
                val aktif = tab == i
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { tab = i },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        painter = painterResource(id = ikon),
                        contentDescription = label,
                        tint = Color.Unspecified,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        label,
                        fontFamily = Poppins,
                        fontWeight = if (aktif) FontWeight.SemiBold else FontWeight.Normal,
                        fontSize = 11.sp,
                        color = if (aktif) BrandRed else GrayText
                    )
                }
            }
        }
    }
}

// =====================================================================
// TAB PESANAN
// =====================================================================

@Composable
private fun AdminPesananTab(
    pesanan: List<Pesanan>,
    onLanjutStatus: (Int) -> Unit,
    onBatal: (Int) -> Unit,
    onLunas: (Int) -> Unit
) {
    var filter by remember { mutableStateOf("semua") }
    var batalId by remember { mutableStateOf<Int?>(null) }
    val opsi = listOf("semua", "menunggu", "diproses", "siap", "diantar", "selesai", "dibatalkan")
    val daftar = if (filter == "semua") pesanan else pesanan.filter { it.status == filter }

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
                    "Stok menu akan dikembalikan.",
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

    Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(opsi) { s ->
                val jumlah = if (s == "semua") pesanan.size else pesanan.count { it.status == s }
                val aktif = filter == s
                Text(
                    "${if (s == "semua") "Semua" else labelStatus(s)} ($jumlah)",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    color = if (aktif) Color.White else GrayText,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (aktif) BrandRed else FieldBg)
                        .clickable { filter = s }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }

        if (daftar.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    "Belum ada pesanan",
                    fontFamily = Poppins,
                    fontSize = 14.sp,
                    color = GrayText
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(daftar, key = { it.idPesanan }) { p ->
                    AdminOrderCard(
                        p = p,
                        onLanjut = { onLanjutStatus(p.idPesanan) },
                        onBatal = { batalId = p.idPesanan },
                        onLunas = { onLunas(p.idPesanan) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminOrderCard(
    p: Pesanan,
    onLanjut: () -> Unit,
    onBatal: () -> Unit,
    onLunas: () -> Unit
) {
    val berikut = statusBerikut(p.tipe, p.status)
    val bisaBatal = p.status in listOf("menunggu", "diproses", "siap", "diantar")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(FieldBg)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Pesanan #${p.idPesanan}",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = DarkText
                )
                Text(
                    "${p.namaPemesan.ifBlank { "-" }} · ${p.waktu}",
                    fontFamily = Poppins,
                    fontSize = 12.sp,
                    color = GrayText
                )
            }
            val warna = warnaStatus(p.status)
            Text(
                labelStatus(p.status),
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = warna,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(warna.copy(alpha = 0.15f))
                    .padding(horizontal = 12.dp, vertical = 5.dp)
            )
        }

        Spacer(Modifier.height(10.dp))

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
                Text(rupiah(item.subtotal), fontFamily = Poppins, fontSize = 13.sp, color = GrayText)
            }
        }

        Spacer(Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.Top) {
            Icon(
                painter = painterResource(
                    id = if (p.tipe == "antar") R.drawable.ic_delivery else R.drawable.ic_store
                ),
                contentDescription = null,
                tint = Color.Unspecified,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.size(6.dp))
            Text(
                if (p.tipe == "antar") "Antar ke: ${p.alamat ?: "-"}" else "Ambil di stand",
                fontFamily = Poppins,
                fontSize = 12.sp,
                color = DarkText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (p.catatan.isNotBlank()) {
            Text("Catatan: ${p.catatan}", fontFamily = Poppins, fontSize = 12.sp, color = GrayText)
        }

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                if (p.metode == "online") "Online (${p.tipePembayaran ?: "-"})" else "Tunai",
                fontFamily = Poppins,
                fontSize = 12.sp,
                color = GrayText
            )
            Text(
                labelBayar(p.statusBayar),
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = warnaBayar(p.statusBayar)
            )
        }

        Spacer(Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Total", fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = DarkText)
            Text(
                rupiah(p.totalHarga),
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                color = BrandRed
            )
        }

        if (p.rating != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                "Ulasan: " + "★".repeat(p.rating) + (p.komentar?.takeIf { it.isNotBlank() }?.let { " · $it" } ?: ""),
                fontFamily = Poppins,
                fontSize = 12.sp,
                color = Orange
            )
        }

        // Tahap terakhir untuk pesanan tunai: harus ditandai lunas dulu sebelum bisa diselesaikan
        val perluLunas = berikut == "selesai" && p.statusBayar != "lunas"

        if (p.waktuBayar != null) {
            Spacer(Modifier.height(6.dp))
            Text(
                "Dibayar: ${p.waktuBayar}",
                fontFamily = Poppins,
                fontSize = 11.sp,
                color = GrayText
            )
        }

        if (berikut != null || bisaBatal) {
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (bisaBatal) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.5.dp, BrandRed, RoundedCornerShape(12.dp))
                            .clickable { onBatal() }
                            .padding(vertical = 11.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "BATALKAN",
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = BrandRed
                        )
                    }
                }

                // Satu tombol utama saja, berganti sesuai tahap
                if (perluLunas) {
                    Box(
                        modifier = Modifier
                            .weight(if (bisaBatal) 1.4f else 1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Green)
                            .clickable { onLunas() }
                            .padding(vertical = 11.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "TANDAI SUDAH DIBAYAR",
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = Color.White
                        )
                    }
                } else if (berikut != null) {
                    Box(
                        modifier = Modifier
                            .weight(if (bisaBatal) 1.4f else 1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(BrandRed)
                            .clickable { onLanjut() }
                            .padding(vertical = 11.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "UBAH KE ${labelStatus(berikut).uppercase()}",
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

// =====================================================================
// TAB MENU
// =====================================================================

@Composable
private fun AdminMenuTab(onUbahMenu: (Int, Int?, Int?, Boolean?) -> Unit) {
    var edit by remember { mutableStateOf<Menu?>(null) }

    edit?.let { m ->
        var harga by remember(m.idMenu) { mutableStateOf(m.harga.toString()) }
        var stok by remember(m.idMenu) { mutableStateOf(m.stok.toString()) }
        val valid = harga.isNotBlank() && stok.isNotBlank()

        AlertDialog(
            onDismissRequest = { edit = null },
            containerColor = Color.White,
            title = {
                Text(
                    m.namaMenu,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    color = DarkText
                )
            },
            text = {
                Column {
                    Text("HARGA (Rp)", fontFamily = Poppins, fontWeight = FontWeight.Medium, fontSize = 12.sp, color = GrayText)
                    Spacer(Modifier.height(6.dp))
                    AngkaField(harga) { if (it.length <= 7) harga = it }
                    Spacer(Modifier.height(14.dp))
                    Text("STOK", fontFamily = Poppins, fontWeight = FontWeight.Medium, fontSize = 12.sp, color = GrayText)
                    Spacer(Modifier.height(6.dp))
                    AngkaField(stok) { if (it.length <= 5) stok = it }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUbahMenu(m.idMenu, harga.toInt(), stok.toInt(), null)
                        edit = null
                    },
                    enabled = valid
                ) {
                    Text(
                        "Simpan",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        color = if (valid) BrandRed else GrayText
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { edit = null }) {
                    Text("Batal", fontFamily = Poppins, color = GrayText)
                }
            }
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "Ketuk menu untuk mengubah harga dan stok.",
                fontFamily = Poppins,
                fontSize = 12.sp,
                color = GrayText
            )
        }
        items(DummyMenu.menu, key = { it.idMenu }) { m ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(FieldBg)
                    .clickable { edit = m }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    if (m.foto != null) {
                        AsyncImage(
                            model = m.foto,
                            contentDescription = m.namaMenu,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_burger),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Spacer(Modifier.size(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        m.namaMenu,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = DarkText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        rupiah(m.harga),
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = BrandRed
                    )
                    Text(
                        "Stok: ${m.stok}",
                        fontFamily = Poppins,
                        fontSize = 12.sp,
                        color = if (m.stok == 0) BrandRed else GrayText
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Switch(
                        checked = m.tersedia,
                        onCheckedChange = { onUbahMenu(m.idMenu, null, null, it) },
                        colors = SwitchDefaults.colors(
                            checkedTrackColor = BrandRed,
                            checkedThumbColor = Color.White
                        )
                    )
                    Text(
                        if (m.tersedia) "Tersedia" else "Nonaktif",
                        fontFamily = Poppins,
                        fontSize = 10.sp,
                        color = GrayText
                    )
                }
            }
        }
    }
}

@Composable
private fun AngkaField(value: String, onChange: (String) -> Unit) {
    TextField(
        value = value,
        onValueChange = { if (it.all { c -> c.isDigit() }) onChange(it) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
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

// =====================================================================
// TAB LAPORAN
// =====================================================================

@Composable
private fun AdminLaporanTab(pesanan: List<Pesanan>) {
    val aktif = pesanan.filter { it.status != "dibatalkan" }
    val lunas = pesanan.filter { it.statusBayar == "lunas" }
    val omzet = lunas.sumOf { it.totalHarga }

    // Menu terlaris: jumlah terjual dari pesanan yang tidak dibatalkan
    val terlaris = aktif
        .flatMap { it.items }
        .groupBy { it.namaMenu }
        .mapValues { (_, v) -> v.sumOf { it.jumlah } }
        .entries.sortedByDescending { it.value }
        .take(5)
    val maks = terlaris.firstOrNull()?.value ?: 1

    // Rating rata-rata per menu (dari ulasan pesanan yang memuat menu itu)
    val ratingMenu = pesanan
        .flatMap { p ->
            val r = p.rating
            if (r == null) emptyList() else p.items.map { it.namaMenu to r }
        }
        .groupBy({ it.first }, { it.second })
        .mapValues { (_, v) -> v.average() }
        .entries.sortedByDescending { it.value }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            KotakAngka("Omzet (lunas)", rupiah(omzet), Modifier.weight(1.5f))
            KotakAngka("Total pesanan", pesanan.size.toString(), Modifier.weight(1f))
        }

        // Pesanan per status
        BagianLaporan("Pesanan per status") {
            listOf("menunggu", "diproses", "siap", "diantar", "selesai", "dibatalkan").forEach { s ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(labelStatus(s), fontFamily = Poppins, fontSize = 13.sp, color = DarkText)
                    Text(
                        pesanan.count { it.status == s }.toString(),
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = warnaStatus(s)
                    )
                }
            }
        }

        // Menu terlaris
        BagianLaporan("Menu terlaris") {
            if (terlaris.isEmpty()) {
                Text("Belum ada data penjualan", fontFamily = Poppins, fontSize = 13.sp, color = GrayText)
            } else {
                terlaris.forEach { (nama, jumlah) ->
                    Column(modifier = Modifier.padding(vertical = 5.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(nama, fontFamily = Poppins, fontSize = 13.sp, color = DarkText)
                            Text(
                                "$jumlah terjual",
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp,
                                color = GrayText
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(jumlah.toFloat() / maks)
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                                .background(BrandRed)
                        )
                    }
                }
            }
        }

        // Rating rata-rata
        BagianLaporan("Rating rata-rata menu") {
            if (ratingMenu.isEmpty()) {
                Text("Belum ada ulasan", fontFamily = Poppins, fontSize = 13.sp, color = GrayText)
            } else {
                ratingMenu.forEach { (nama, rata) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(nama, fontFamily = Poppins, fontSize = 13.sp, color = DarkText)
                        Text(
                            "★ " + "%.1f".format(rata),
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = Orange
                        )
                    }
                }
            }
        }

        Text(
            "Angka dihitung dari data pesanan, setara dengan query SUM, COUNT, AVG, GROUP BY, dan JOIN pada database.",
            fontFamily = Poppins,
            fontSize = 11.sp,
            color = GrayText,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun KotakAngka(label: String, nilai: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(BrandRed.copy(alpha = 0.08f))
            .padding(14.dp)
    ) {
        Text(label, fontFamily = Poppins, fontSize = 12.sp, color = GrayText)
        Spacer(Modifier.height(4.dp))
        Text(
            nilai,
            fontFamily = Poppins,
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp,
            color = BrandRed
        )
    }
}

@Composable
private fun BagianLaporan(judul: String, isi: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(FieldBg)
            .padding(16.dp)
    ) {
        Text(
            judul,
            fontFamily = Poppins,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            color = DarkText
        )
        Spacer(Modifier.height(8.dp))
        isi()
    }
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
fun AdminScreenPreview() {
    KingKebabTheme {
        AdminScreen(
            pesanan = listOf(
                Pesanan(
                    idPesanan = 1, tipe = "antar", alamat = "Jl. Gatot Subroto No. 12, Medan",
                    status = "menunggu", totalHarga = 86000, catatan = "Jangan terlalu pedas",
                    waktu = "28 Nov 2026, 12:30",
                    items = listOf(DetailItem("Beef Klasik", 2, 28000), DetailItem("Cheeseburger", 1, 30000)),
                    metode = "tunai", tipePembayaran = null, statusBayar = "belum_bayar",
                    orderIdGateway = null, namaPemesan = "Budi"
                )
            )
        )
    }
}