package com.exceedog.kingkebab.ui.payment

import android.content.Intent
import android.graphics.Bitmap
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.exceedog.kingkebab.ui.splash.Poppins

private val BrandRed = Color(0xFFEF2A39)
private val DarkText = Color(0xFF32343E)

@Composable
fun PaymentScreen(
    url: String,
    onTutup: () -> Unit
) {
    var memuat by remember { mutableStateOf(true) }

    BackHandler { onTutup() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Pembayaran",
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp,
                color = DarkText,
                modifier = Modifier.weight(1f)
            )
            Text(
                "SELESAI",
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = Color.White,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(BrandRed)
                    .clickable { onTutup() }
                    .padding(horizontal = 18.dp, vertical = 8.dp)
            )
        }

        if (memuat) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = BrandRed)
        }

        Box(modifier = Modifier.weight(1f)) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        webViewClient = object : WebViewClient() {
                            override fun onPageStarted(view: WebView?, u: String?, favicon: Bitmap?) {
                                memuat = true
                            }

                            override fun onPageFinished(view: WebView?, u: String?) {
                                memuat = false
                            }

                            // Tautan non-web (misalnya aplikasi e-wallet) dibuka di luar WebView
                            override fun shouldOverrideUrlLoading(
                                view: WebView,
                                request: WebResourceRequest
                            ): Boolean {
                                val tujuan = request.url
                                if (tujuan.scheme == "http" || tujuan.scheme == "https") return false
                                try {
                                    ctx.startActivity(Intent(Intent.ACTION_VIEW, tujuan))
                                } catch (_: Exception) {
                                }
                                return true
                            }
                        }
                        loadUrl(url)
                    }
                }
            )
        }
    }
}