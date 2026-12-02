package com.exceedog.kingkebab.ui.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.exceedog.kingkebab.R
import com.exceedog.kingkebab.ui.splash.Poppins
import com.exceedog.kingkebab.ui.theme.KingKebabTheme

private val BrandRed = Color(0xFFEF2A39)
private val DarkText = Color(0xFF32343E)
private val GrayText = Color(0xFF6B6B6B)
private val FieldBg = Color(0xFFF0F5FA)

@Composable
fun ProfileContent(
    modifier: Modifier = Modifier,
    nama: String,
    email: String,
    noHp: String,
    alamat: String,
    jumlahPesanan: Int,
    jumlahSelesai: Int,
    onBack: () -> Unit,
    onUbahProfil: (String, String) -> Unit,
    onUbahAlamat: () -> Unit,
    onKeluar: () -> Unit
) {
    var showEdit by remember { mutableStateOf(false) }
    var showKeluar by remember { mutableStateOf(false) }

    // ===== Dialog ubah profil =====
    if (showEdit) {
        var namaBaru by remember { mutableStateOf(nama) }
        var hpBaru by remember { mutableStateOf(noHp) }

        AlertDialog(
            onDismissRequest = { showEdit = false },
            containerColor = Color.White,
            title = {
                Text(
                    "Ubah profil",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    color = DarkText
                )
            },
            text = {
                Column {
                    Text("NAMA", fontFamily = Poppins, fontWeight = FontWeight.Medium, fontSize = 12.sp, color = GrayText)
                    Spacer(Modifier.height(6.dp))
                    FieldProfil(
                        value = namaBaru,
                        onChange = { if (it.length <= 100) namaBaru = it },
                        placeholder = "Nama lengkap",
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
                    )
                    Spacer(Modifier.height(14.dp))
                    Text("NOMOR HP", fontFamily = Poppins, fontWeight = FontWeight.Medium, fontSize = 12.sp, color = GrayText)
                    Spacer(Modifier.height(6.dp))
                    FieldProfil(
                        value = hpBaru,
                        onChange = { if (it.length <= 20 && it.all { c -> c.isDigit() }) hpBaru = it },
                        placeholder = "08xxxxxxxxxx",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUbahProfil(namaBaru.trim(), hpBaru)
                        showEdit = false
                    },
                    enabled = namaBaru.isNotBlank()
                ) {
                    Text(
                        "Simpan",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        color = if (namaBaru.isNotBlank()) BrandRed else GrayText
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showEdit = false }) {
                    Text("Batal", fontFamily = Poppins, color = GrayText)
                }
            }
        )
    }

    // ===== Dialog konfirmasi keluar =====
    if (showKeluar) {
        AlertDialog(
            onDismissRequest = { showKeluar = false },
            containerColor = Color.White,
            title = {
                Text(
                    "Keluar dari akun?",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    color = DarkText
                )
            },
            text = {
                Text(
                    "Kamu perlu masuk lagi untuk memesan.",
                    fontFamily = Poppins,
                    fontSize = 13.sp,
                    color = GrayText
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
            .verticalScroll(rememberScrollState())
    ) {
        // ===== Header banner + foto profil =====
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.banneracc),
                contentDescription = "Banner Profil",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
            )

            // Tombol kembali + judul
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.25f))
                        .clickable { onBack() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_back),
                        contentDescription = "Kembali",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(Modifier.size(16.dp))
                Text(
                    "Profil",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 20.sp,
                    color = Color.White
                )
            }

            // Foto profil bawaan (sama untuk semua user)
            Image(
                painter = painterResource(id = R.drawable.defaultpfp),
                contentDescription = "Foto profil",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .size(100.dp)
                    .clip(CircleShape)
                    .border(4.dp, Color.White, CircleShape)
            )
        }

        Column(
            modifier = Modifier.padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(12.dp))
            Text(
                nama,
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 22.sp,
                color = DarkText
            )
            Text(
                email,
                fontFamily = Poppins,
                fontSize = 13.sp,
                color = GrayText
            )

            Spacer(Modifier.height(20.dp))

            // ===== Ringkasan =====
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatKotak("Total pesanan", jumlahPesanan, Modifier.weight(1f))
                StatKotak("Pesanan selesai", jumlahSelesai, Modifier.weight(1f))
            }

            Spacer(Modifier.height(20.dp))

            // ===== Data akun =====
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(FieldBg)
                    .padding(vertical = 8.dp)
            ) {
                InfoBaris(iconRes = R.drawable.profile, label = "Nama", nilai = nama)
                InfoBaris(iconRes = R.drawable.ic_email, label = "Email", nilai = email)
                InfoBaris(iconRes = R.drawable.phone, label = "Nomor HP", nilai = noHp.ifBlank { "Belum diisi" })
                InfoBaris(
                    iconRes = R.drawable.location,
                    label = "Alamat pengantaran",
                    nilai = alamat.ifBlank { "Belum ada alamat" },
                    aksi = if (alamat.isBlank()) "Pilih" else "Ubah",
                    onAksi = onUbahAlamat
                )
            }

            Spacer(Modifier.height(24.dp))

            // ===== Tombol =====
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.5.dp, BrandRed, RoundedCornerShape(12.dp))
                    .clickable { showEdit = true }
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "UBAH PROFIL",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = BrandRed
                )
            }

            Spacer(Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(BrandRed)
                    .clickable { showKeluar = true }
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "KELUAR",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = Color.White
                )
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun StatKotak(label: String, nilai: Int, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(BrandRed.copy(alpha = 0.08f))
            .padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            nilai.toString(),
            fontFamily = Poppins,
            fontWeight = FontWeight.SemiBold,
            fontSize = 24.sp,
            color = BrandRed
        )
        Text(
            label,
            fontFamily = Poppins,
            fontSize = 12.sp,
            color = GrayText
        )
    }
}

@Composable
private fun InfoBaris(
    icon: String = "",
    label: String,
    nilai: String,
    aksi: String? = null,
    iconRes: Int? = null,
    onAksi: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (aksi != null) Modifier.clickable { onAksi() } else Modifier)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            if (iconRes != null) {
                Image(
                    painter = painterResource(id = iconRes),
                    contentDescription = label,
                    modifier = Modifier.size(18.dp)
                )
            } else {
                Text(icon, fontSize = 17.sp)
            }
        }
        Spacer(Modifier.size(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label, fontFamily = Poppins, fontSize = 11.sp, color = GrayText)
            Text(
                nilai,
                fontFamily = Poppins,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                color = DarkText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (aksi != null) {
            Spacer(Modifier.size(8.dp))
            Text(
                aksi,
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = BrandRed
            )
        }
    }
}

@Composable
private fun FieldProfil(
    value: String,
    onChange: (String) -> Unit,
    placeholder: String,
    keyboardOptions: KeyboardOptions
) {
    TextField(
        value = value,
        onValueChange = onChange,
        placeholder = { Text(placeholder, fontFamily = Poppins, fontSize = 14.sp) },
        singleLine = true,
        keyboardOptions = keyboardOptions,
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

@Preview(showBackground = true)
@Composable
fun ProfileContentPreview() {
    KingKebabTheme {
        ProfileContent(
            nama = "Budi",
            email = "budi@gmail.com",
            noHp = "",
            alamat = "Jl. Gatot Subroto No. 12, Medan",
            jumlahPesanan = 3,
            jumlahSelesai = 1,
            onBack = {},
            onUbahProfil = { _, _ -> },
            onUbahAlamat = {},
            onKeluar = {}
        )
    }
}