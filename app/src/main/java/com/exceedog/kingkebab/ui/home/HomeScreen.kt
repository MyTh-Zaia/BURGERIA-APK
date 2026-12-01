package com.exceedog.kingkebab.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.activity.compose.BackHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import androidx.compose.runtime.saveable.rememberSaveable
import com.exceedog.kingkebab.R
import com.exceedog.kingkebab.data.DummyMenu
import com.exceedog.kingkebab.data.Menu
import com.exceedog.kingkebab.data.Pesanan
import com.exceedog.kingkebab.ui.orders.OrdersContent
import com.exceedog.kingkebab.ui.profile.ProfileContent
import com.exceedog.kingkebab.ui.splash.Lobster
import com.exceedog.kingkebab.ui.splash.Poppins
import com.exceedog.kingkebab.ui.theme.KingKebabTheme
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale

private const val NAMA_BRAND = "Burger"   // ganti sesuai nama brand

const val ALAMAT_STAND = "Jl. Sudirman No. 88, Menteng, Jakarta Pusat, DKI Jakarta, Indonesia"
private val BrandRed = Color(0xFFEF2A39)
private val DarkText = Color(0xFF32343E)
private val GrayText = Color(0xFF6B6B6B)
private val FieldBg = Color(0xFFF0F5FA)
private val StarOrange = Color(0xFFFF9633)
private val ShadowColor = Color(0x33000000)

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    userName: String = "Budi",
    tipe: String = "ambil",
    alamat: String = "",
    cart: Map<Int, Int> = emptyMap(),
    onTipeChange: (String) -> Unit = {},
    onChangeAddress: () -> Unit = {},
    onTambah: (Int) -> Unit = {},
    onKurang: (Int) -> Unit = {},
    onCartClick: () -> Unit = {},
    onMenuClick: (Int) -> Unit = {},
    pesanan: List<Pesanan> = emptyList(),
    onBatal: (Int) -> Unit = {},
    onLanjutStatus: (Int) -> Unit = {},
    onReview: (Int, Int, String) -> Unit = { _, _, _ -> },
    userEmail: String = "",
    userHp: String = "",
    onUbahProfil: (String, String) -> Unit = { _, _ -> },
    onKeluar: () -> Unit = {},
    menuLoading: Boolean = false,
    menuError: String? = null,
    onRetry: () -> Unit = {}
) {
    var tab by rememberSaveable { mutableStateOf(0) }   // 0 Beranda, 1 Pesanan, 2 Profil

    // Tombol back bawaan HP: dari Pesanan atau Profil kembali ke Beranda
    BackHandler(enabled = tab != 0) { tab = 0 }
    var query by remember { mutableStateOf("") }
    var selectedKategori by remember { mutableIntStateOf(0) }   // 0 = Semua

    val daftarMenu = DummyMenu.menu.filter {
        (selectedKategori == 0 || it.idKategori == selectedKategori) &&
                it.namaMenu.contains(query.trim(), ignoreCase = true)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Box(modifier = Modifier.weight(1f)) {
            when (tab) {
                0 -> LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // ===== Header =====
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = NAMA_BRAND,
                                    fontFamily = Lobster,
                                    fontSize = 36.sp,
                                    color = DarkText
                                )
                                Text(
                                    text = "Halo, $userName! ${sapaan()}",
                                    fontFamily = Poppins,
                                    fontSize = 14.sp,
                                    color = GrayText
                                )
                            }
                            CartButton(count = cart.values.sum(), onClick = onCartClick)
                        }
                    }

                    // ===== Ambil / Antar =====
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        DeliveryCard(
                            tipe = tipe,
                            alamat = alamat,
                            onTipeChange = onTipeChange,
                            onChangeAddress = onChangeAddress
                        )
                    }

                    // ===== Pencarian =====
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        TextField(
                            value = query,
                            onValueChange = { query = it },
                            placeholder = {
                                Text("Cari burger", fontFamily = Poppins, fontSize = 14.sp)
                            },
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_search),
                                    contentDescription = null,
                                    tint = GrayText,
                                    modifier = Modifier.size(22.dp)
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = FieldBg,
                                unfocusedContainerColor = FieldBg,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // ===== Kategori =====
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            item {
                                KategoriChip("Semua", selectedKategori == 0) { selectedKategori = 0 }
                            }
                            items(DummyMenu.kategori) { k ->
                                KategoriChip(k.namaKategori, selectedKategori == k.idKategori) {
                                    selectedKategori = k.idKategori
                                }
                            }
                        }
                    }

                    // ===== Daftar menu =====
                    when {
                        DummyMenu.menu.isEmpty() && menuLoading -> {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 40.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(color = BrandRed)
                                }
                            }
                        }

                        DummyMenu.menu.isEmpty() && menuError != null -> {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 32.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = menuError,
                                        fontFamily = Poppins,
                                        fontSize = 13.sp,
                                        textAlign = TextAlign.Center,
                                        color = GrayText
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    Text(
                                        text = "COBA LAGI",
                                        fontFamily = Poppins,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp,
                                        color = Color.White,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(BrandRed)
                                            .clickable { onRetry() }
                                            .padding(horizontal = 24.dp, vertical = 12.dp)
                                    )
                                }
                            }
                        }

                        daftarMenu.isEmpty() -> {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                Text(
                                    text = "Burger tidak ditemukan",
                                    fontFamily = Poppins,
                                    fontSize = 14.sp,
                                    textAlign = TextAlign.Center,
                                    color = GrayText,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 32.dp)
                                )
                            }
                        }

                        else -> {
                            items(daftarMenu, key = { it.idMenu }) { menu ->
                                MenuCard(
                                    menu = menu,
                                    qty = cart[menu.idMenu] ?: 0,
                                    onTambah = { onTambah(menu.idMenu) },
                                    onKurang = { onKurang(menu.idMenu) },
                                    onClick = { onMenuClick(menu.idMenu) }
                                )
                            }
                        }
                    }
                }

                1 -> OrdersContent(
                    pesanan = pesanan,
                    onBatal = onBatal,
                    onLanjutStatus = onLanjutStatus,
                    onReview = onReview
                )
                else -> ProfileContent(
                    nama = userName,
                    email = userEmail,
                    noHp = userHp,
                    alamat = alamat,
                    jumlahPesanan = pesanan.size,
                    jumlahSelesai = pesanan.count { it.status == "selesai" },
                    onBack = { tab = 0 },
                    onUbahProfil = onUbahProfil,
                    onUbahAlamat = onChangeAddress,
                    onKeluar = onKeluar
                )
            }
        }

        BottomNav(selected = tab, onSelect = { tab = it })
    }
}

// ---------- Komponen ----------

@Composable
private fun CartButton(count: Int, onClick: () -> Unit) {
    Box(modifier = Modifier.clickable { onClick() }) {
        // Ditampilkan apa adanya (tanpa tint) karena PNG sudah berwarna
        Image(
            painter = painterResource(id = R.drawable.ic_cart),
            contentDescription = "Keranjang",
            modifier = Modifier
                .padding(6.dp)
                .size(44.dp)
        )
        if (count > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(BrandRed),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (count > 99) "99+" else count.toString(),
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun DeliveryCard(
    tipe: String,
    alamat: String,
    onTipeChange: (String) -> Unit,
    onChangeAddress: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(BrandRed.copy(alpha = 0.08f))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(50))
                .background(Color.White)
                .padding(4.dp)
        ) {
            listOf("ambil" to "Ambil di Stand", "antar" to "Antar").forEach { (key, label) ->
                val active = tipe == key
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .background(if (active) BrandRed else Color.Transparent)
                        .clickable { onTipeChange(key) }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = if (active) Color.White else GrayText
                    )
                }
            }
        }

        if (tipe == "antar") {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onChangeAddress() },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.location),
                    contentDescription = "Location",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.size(8.dp))
                Text(
                    text = alamat.ifBlank { "Pilih alamat pengantaran" },
                    fontFamily = Poppins,
                    fontSize = 13.sp,
                    color = DarkText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "Ubah",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = BrandRed
                )
            }
        } else {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Image(
                    painter = painterResource(id = R.drawable.stand),
                    contentDescription = "Stand",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.size(8.dp))
                Column {
                    Text(
                        text = ALAMAT_STAND,
                        fontFamily = Poppins,
                        fontSize = 13.sp,
                        color = DarkText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Siap di ambil saat di kabari oleh penjual\natau tunggu 15 menit",
                        fontFamily = Poppins,
                        fontSize = 12.sp,
                        color = GrayText
                    )
                }
            }
        }
    }
}

@Composable
private fun KategoriChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) BrandRed else FieldBg)
            .clickable { onClick() }
            .padding(horizontal = 22.dp, vertical = 11.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontFamily = Poppins,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            color = if (selected) Color.White else GrayText
        )
    }
}

@Composable
private fun MenuCard(
    menu: Menu,
    qty: Int,
    onTambah: () -> Unit,
    onKurang: () -> Unit,
    onClick: () -> Unit
) {
    val habis = !menu.tersedia || menu.stok == 0
    val shape = RoundedCornerShape(20.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, shape, ambientColor = ShadowColor, spotColor = ShadowColor)
            .clip(shape)
            .background(Color.White)
            .clickable { onClick() }
            .padding(12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.15f),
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
                        .padding(16.dp)
                )
            }

            if (habis) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White.copy(alpha = 0.7f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Habis",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = GrayText
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        Text(
            text = menu.namaMenu,
            fontFamily = Poppins,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = DarkText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = menu.deskripsi,
            fontFamily = Poppins,
            fontSize = 11.sp,
            color = GrayText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = rupiah(menu.harga),
            fontFamily = Poppins,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = BrandRed
        )

        Spacer(Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "★", fontSize = 16.sp, color = StarOrange)
                Spacer(Modifier.size(3.dp))
                Text(
                    text = menu.rating.toString(),
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    color = DarkText
                )
            }

            when {
                habis -> RoundButton("+", Color(0xFFD0D0D0), enabled = false) {}
                qty == 0 -> RoundButton("+", BrandRed, onClick = onTambah)
                else -> Stepper(qty = qty, onTambah = onTambah, onKurang = onKurang)
            }
        }
    }
}

@Composable
private fun RoundButton(label: String, color: Color, enabled: Boolean = true, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(color)
            .clickable(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontFamily = Poppins,
            fontWeight = FontWeight.Medium,
            fontSize = 18.sp,
            color = Color.White
        )
    }
}

@Composable
private fun Stepper(qty: Int, onTambah: () -> Unit, onKurang: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(BrandRed),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "−",
            fontFamily = Poppins,
            fontSize = 18.sp,
            color = Color.White,
            modifier = Modifier
                .clickable { onKurang() }
                .padding(horizontal = 9.dp, vertical = 3.dp)
        )
        Text(
            text = qty.toString(),
            fontFamily = Poppins,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            color = Color.White
        )
        Text(
            text = "+",
            fontFamily = Poppins,
            fontSize = 18.sp,
            color = Color.White,
            modifier = Modifier
                .clickable { onTambah() }
                .padding(horizontal = 9.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun BottomNav(selected: Int, onSelect: (Int) -> Unit) {
    val tabs = listOf(
        Triple(R.drawable.ic_home, "Beranda", 0),
        Triple(R.drawable.ic_orders, "Pesanan", 1),
        Triple(R.drawable.ic_person, "Profil", 2)
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(12.dp, ambientColor = ShadowColor, spotColor = ShadowColor)
            .background(Color.White)
            .navigationBarsPadding()
            .height(64.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEach { (icon, label, index) ->
            val active = selected == index
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onSelect(index) },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    painter = painterResource(id = icon),
                    contentDescription = label,
                    tint = if (active) BrandRed else GrayText,
                    modifier = Modifier.size(26.dp)
                )
                Text(
                    text = label,
                    fontFamily = Poppins,
                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                    fontSize = 11.sp,
                    color = if (active) BrandRed else GrayText
                )
            }
        }
    }
}

// ---------- Fungsi bantu ----------

private fun rupiah(angka: Int): String =
    "Rp " + NumberFormat.getInstance(Locale("id", "ID")).format(angka)

private fun sapaan(): String {
    val jam = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when {
        jam < 11 -> "Selamat pagi"
        jam < 15 -> "Selamat siang"
        jam < 18 -> "Selamat sore"
        else -> "Selamat malam"
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    KingKebabTheme {
        HomeScreen()
    }
}