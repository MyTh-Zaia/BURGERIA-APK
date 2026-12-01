package com.exceedog.kingkebab.ui.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.exceedog.kingkebab.R
import com.exceedog.kingkebab.ui.splash.Poppins
import com.exceedog.kingkebab.ui.theme.KingKebabTheme
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapListener
import org.osmdroid.events.ScrollEvent
import org.osmdroid.events.ZoomEvent
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import java.util.Locale

private val BrandRed = Color(0xFFEF2A39)
private val DarkText = Color(0xFF32343E)
private val GrayText = Color(0xFF6B6B6B)
private val CardBg = Color(0xFFF0F5FA)
private val DefaultCenter = GeoPoint(-2.5, 118.0)   // tengah Indonesia, sebelum lokasi ditemukan
private const val SEARCHING = "Mencari alamat..."

private fun hasLocationPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

private suspend fun getAddress(context: Context, p: GeoPoint): String? =
    withContext(Dispatchers.IO) {
        try {
            val geocoder = Geocoder(context, Locale("id", "ID"))
            @Suppress("DEPRECATION")
            geocoder.getFromLocation(p.latitude, p.longitude, 1)
                ?.firstOrNull()
                ?.getAddressLine(0)
        } catch (e: Exception) {
            null
        }
    }

@SuppressLint("MissingPermission")
@Composable
fun LocationScreen(
    modifier: Modifier = Modifier,
    onConfirm: (alamat: String, lat: Double, lng: Double) -> Unit = { _, _, _ -> }
) {
    val context = LocalContext.current

    // osmdroid wajib diberi user agent agar peta mau dimuat
    remember { Configuration.getInstance().userAgentValue = context.packageName }

    var showDialog by remember { mutableStateOf(false) }
    var permissionDenied by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var target by remember { mutableStateOf<GeoPoint?>(null) }   // hasil GPS
    var pin by remember { mutableStateOf<GeoPoint?>(null) }      // titik di tengah peta
    var address by remember { mutableStateOf("") }
    val located = target != null

    fun fetchLocation() {
        loading = true
        errorMsg = null
        LocationServices.getFusedLocationProviderClient(context)
            .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { loc ->
                loading = false
                if (loc != null) {
                    val p = GeoPoint(loc.latitude, loc.longitude)
                    target = p
                    pin = p
                } else {
                    errorMsg = "Lokasi tidak ditemukan. Pastikan GPS aktif."
                }
            }
            .addOnFailureListener {
                loading = false
                errorMsg = "Gagal mengambil lokasi. Coba lagi."
            }
    }

    // Popup izin bawaan Android
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            permissionDenied = false
            fetchLocation()
        } else {
            permissionDenied = true
        }
    }

    // Saat layar dibuka: kalau sudah diizinkan langsung cari lokasi, kalau belum tampilkan dialog
    LaunchedEffect(Unit) {
        if (hasLocationPermission(context)) fetchLocation() else showDialog = true
    }

    // Cari alamat setiap titik tengah peta berubah (ditunda 0,7 detik supaya tidak boros)
    LaunchedEffect(pin) {
        val p = pin ?: return@LaunchedEffect
        address = SEARCHING
        delay(700)
        address = getAddress(context, p) ?: "%.5f, %.5f".format(p.latitude, p.longitude)
    }

    // ===== Dialog izin =====
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            containerColor = Color.White,
            title = {
                Text(
                    "Izinkan akses lokasi?",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    color = DarkText
                )
            },
            text = {
                Text(
                    "Lokasimu dipakai untuk menentukan alamat pengantaran pesanan.",
                    fontFamily = Poppins,
                    fontSize = 14.sp,
                    color = GrayText
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showDialog = false
                    launcher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                }) {
                    Text("Izinkan", fontFamily = Poppins, fontWeight = FontWeight.SemiBold, color = BrandRed)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showDialog = false
                    permissionDenied = true
                }) {
                    Text("Nanti saja", fontFamily = Poppins, color = GrayText)
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // ===== Judul =====
        Column(modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 24.dp)) {
            Text(
                text = "Tentukan Lokasimu",
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 24.sp,
                color = DarkText
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Geser peta untuk menyesuaikan titik pengantaran",
                fontFamily = Poppins,
                fontSize = 14.sp,
                color = GrayText
            )
        }

        // ===== Peta =====
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(24.dp)
                .clip(RoundedCornerShape(24.dp))
        ) {
            OsmMap(
                target = target,
                onCenterChanged = { if (located) pin = it },
                modifier = Modifier.fillMaxSize()
            )

            // Pin tetap di tengah
            if (located) {
                Image(
                    painter = painterResource(id = R.drawable.location),
                    contentDescription = "Pin Location",
                    modifier = Modifier
                        .size(44.dp)
                        .align(Alignment.Center)
                        .offset(y = (-22).dp)
                )
            }

            if (loading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White.copy(alpha = 0.6f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = BrandRed)
                }
            }
        }

        // ===== Kartu alamat + tombol =====
        Column(modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 24.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CardBg)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.location),
                    contentDescription = "Location",
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.size(12.dp))
                Column {
                    Text(
                        text = "LOKASI PENGANTARAN",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp,
                        color = GrayText
                    )
                    Text(
                        text = when {
                            located -> address
                            loading -> "Mencari lokasimu..."
                            errorMsg != null -> errorMsg!!
                            permissionDenied -> "Akses lokasi belum diizinkan"
                            else -> "Lokasi belum ditentukan"
                        },
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        color = DarkText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (permissionDenied && !located) {
                TextButton(
                    onClick = {
                        context.startActivity(
                            Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.fromParts("package", context.packageName, null)
                            )
                        )
                    }
                ) {
                    Text(
                        "Buka Pengaturan",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = BrandRed
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    val p = pin
                    when {
                        located && p != null -> onConfirm(address, p.latitude, p.longitude)
                        hasLocationPermission(context) -> fetchLocation()
                        else -> showDialog = true
                    }
                },
                enabled = !loading && (!located || address != SEARCHING),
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
                Text(
                    text = if (located) "KONFIRMASI LOKASI" else "AKTIFKAN LOKASI",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
private fun OsmMap(
    target: GeoPoint?,
    onCenterChanged: (GeoPoint) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentOnChange by rememberUpdatedState(onCenterChanged)

    val mapView = remember {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
            controller.setZoom(4.5)
            controller.setCenter(DefaultCenter)
        }
    }

    DisposableEffect(Unit) {
        mapView.onResume()
        onDispose {
            mapView.onPause()
            mapView.onDetach()
        }
    }

    DisposableEffect(mapView) {
        val listener = object : MapListener {
            override fun onScroll(event: ScrollEvent?): Boolean {
                val c = mapView.mapCenter
                currentOnChange(GeoPoint(c.latitude, c.longitude))
                return false
            }

            override fun onZoom(event: ZoomEvent?): Boolean = false
        }
        mapView.addMapListener(listener)
        onDispose { mapView.removeMapListener(listener) }
    }

    // Saat lokasi GPS ditemukan, peta zoom dan berpindah ke sana
    LaunchedEffect(target) {
        target?.let {
            mapView.controller.setZoom(17.0)
            mapView.controller.animateTo(it)
        }
    }

    AndroidView(factory = { mapView }, modifier = modifier)
}

@Preview(showBackground = true)
@Composable
fun LocationScreenPreview() {
    KingKebabTheme {
        LocationScreen()
    }
}