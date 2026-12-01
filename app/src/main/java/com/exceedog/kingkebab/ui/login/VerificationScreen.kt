package com.exceedog.kingkebab.ui.login

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.exceedog.kingkebab.R
import com.exceedog.kingkebab.ui.components.AuthErrorText
import com.exceedog.kingkebab.ui.components.ButtonLabel
import com.exceedog.kingkebab.ui.splash.Poppins
import com.exceedog.kingkebab.ui.theme.KingKebabTheme
import kotlinx.coroutines.delay

private val BrandRed = Color(0xFFEF2A39)
private val FieldBg = Color(0xFFF0F5FA)
private const val OTP_LENGTH = 4
private const val RESEND_SECONDS = 60

@Composable
fun VerificationScreen(
    modifier: Modifier = Modifier,
    email: String = "",
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onBack: () -> Unit = {},
    onVerify: (String) -> Unit = {},
    onResend: () -> Unit = {}
) {
    var code by remember { mutableStateOf("") }
    var secondsLeft by remember { mutableIntStateOf(RESEND_SECONDS) }
    var timerKey by remember { mutableIntStateOf(0) }
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { visible = true }

    // Timer mundur, diulang setiap timerKey berubah (saat kirim ulang)
    LaunchedEffect(timerKey) {
        secondsLeft = RESEND_SECONDS
        while (secondsLeft > 0) {
            delay(1000)
            secondsLeft--
        }
    }

    val canResend = secondsLeft == 0

    BackHandler(onBack = onBack)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BrandRed.copy(alpha = 0.85f))
    ) {
        // ===== Header =====
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(500)) + slideInHorizontally(
                    animationSpec = tween(500),
                    initialOffsetX = { -it }
                ),
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.loginimgkiri),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    alignment = Alignment.CenterStart,
                    modifier = Modifier.height(150.dp)
                )
            }

            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(500)) + slideInHorizontally(
                    animationSpec = tween(500),
                    initialOffsetX = { it }
                ),
                modifier = Modifier.align(Alignment.CenterEnd)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.loginimgkanan),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    alignment = Alignment.CenterEnd,
                    modifier = Modifier.height(150.dp)
                )
            }

            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Verifikasi",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 30.sp,
                    color = Color.White
                )
                Text(
                    text = "Masukkan kode yang kami kirim",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    color = Color.White
                )
            }
        }

        // ===== Card putih =====
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(500)) + slideInVertically(
                animationSpec = tween(500),
                initialOffsetY = { it / 4 }
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 150.dp)
                    .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                    .background(Color.White)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (email.isNotBlank()) "Kode dikirim ke $email" else "Kode dikirim ke emailmu",
                    fontFamily = Poppins,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    color = Color(0xFF4A4A4A)
                )

                Spacer(Modifier.height(28.dp))

                OtpInput(
                    code = code,
                    onCodeChange = { code = it }
                )

                Spacer(Modifier.height(28.dp))

                // Kirim ulang + timer (teks biasa, bukan tombol)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Belum menerima kode? ",
                        fontFamily = Poppins,
                        fontSize = 13.sp,
                        color = Color(0xFF4A4A4A)
                    )
                    Text(
                        text = "Kirim ulang",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        textDecoration = TextDecoration.Underline,
                        color = if (canResend) BrandRed else Color(0xFFB0B0B0),
                        modifier = Modifier.clickable(enabled = canResend) {
                            code = ""
                            timerKey++
                            onResend()
                        }
                    )
                }

                if (!canResend) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "%02d:%02d".format(secondsLeft / 60, secondsLeft % 60),
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        color = BrandRed
                    )
                }

                Spacer(Modifier.height(36.dp))

                AuthErrorText(errorMessage)

                Button(
                    onClick = { onVerify(code) },
                    enabled = code.length == OTP_LENGTH && !isLoading,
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
                    ButtonLabel("VERIFIKASI", isLoading)
                }
            }
        }

        // ===== Tombol kembali =====
        Icon(
            painter = painterResource(id = R.drawable.ic_back),
            contentDescription = "Kembali",
            tint = Color.White,
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(start = 16.dp, top = 8.dp)
                .size(28.dp)
                .clickable { onBack() }
        )
    }
}

@Composable
private fun OtpInput(
    code: String,
    onCodeChange: (String) -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    BasicTextField(
        value = code,
        onValueChange = {
            if (it.length <= OTP_LENGTH && it.all { c -> c.isDigit() }) onCodeChange(it)
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        modifier = Modifier.focusRequester(focusRequester),
        decorationBox = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                modifier = Modifier.fillMaxWidth()
            ) {
                repeat(OTP_LENGTH) { index ->
                    val char = code.getOrNull(index)?.toString() ?: ""
                    val isActive = index == code.length.coerceAtMost(OTP_LENGTH - 1)

                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(FieldBg)
                            .border(
                                width = if (isActive) 1.5.dp else 0.dp,
                                color = if (isActive) BrandRed else Color.Transparent,
                                shape = RoundedCornerShape(12.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = char,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 24.sp,
                            color = Color(0xFF32343E)
                        )
                    }
                }
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun VerificationScreenPreview() {
    KingKebabTheme {
        VerificationScreen(email = "example@gmail.com")
    }
}
