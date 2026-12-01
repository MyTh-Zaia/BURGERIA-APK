package com.exceedog.kingkebab.ui.login

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.exceedog.kingkebab.R
import com.exceedog.kingkebab.ui.components.AuthErrorText
import com.exceedog.kingkebab.ui.components.ButtonLabel
import com.exceedog.kingkebab.ui.splash.Poppins
import com.exceedog.kingkebab.ui.theme.KingKebabTheme

private val BrandRed = Color(0xFFEF2A39)
private val FieldBg = Color(0xFFF0F5FA)
private const val MIN_PASSWORD = 6

@Composable
fun ResetPasswordScreen(
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onBack: () -> Unit = {},
    onSave: (String) -> Unit = {}
) {
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var showConfirm by remember { mutableStateOf(false) }
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { visible = true }

    val tooShort = password.isNotEmpty() && password.length < MIN_PASSWORD
    val notMatch = confirm.isNotEmpty() && confirm != password
    val canSave = password.length >= MIN_PASSWORD && confirm == password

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
                    text = "Atur Ulang",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 30.sp,
                    color = Color.White
                )
                Text(
                    text = "Buat kata sandi barumu",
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
                    .padding(horizontal = 24.dp, vertical = 32.dp)
            ) {
                FieldLabel("KATA SANDI BARU")
                Spacer(Modifier.height(10.dp))
                PasswordField(
                    value = password,
                    onValueChange = { password = it },
                    show = showPassword,
                    onToggle = { showPassword = !showPassword },
                    isError = tooShort
                )
                if (tooShort) {
                    Spacer(Modifier.height(6.dp))
                    ErrorText("Minimal $MIN_PASSWORD karakter")
                }

                Spacer(Modifier.height(28.dp))

                FieldLabel("KONFIRMASI KATA SANDI")
                Spacer(Modifier.height(10.dp))
                PasswordField(
                    value = confirm,
                    onValueChange = { confirm = it },
                    show = showConfirm,
                    onToggle = { showConfirm = !showConfirm },
                    isError = notMatch
                )
                if (notMatch) {
                    Spacer(Modifier.height(6.dp))
                    ErrorText("Kata sandi tidak sama")
                }

                Spacer(Modifier.height(36.dp))

                AuthErrorText(errorMessage)

                Button(
                    onClick = { onSave(password) },
                    enabled = canSave && !isLoading,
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
                    ButtonLabel("SIMPAN", isLoading)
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
private fun FieldLabel(text: String) {
    Text(
        text = text,
        fontFamily = Poppins,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        color = Color(0xFF32343E)
    )
}

@Composable
private fun ErrorText(text: String) {
    Text(
        text = text,
        fontFamily = Poppins,
        fontSize = 12.sp,
        color = BrandRed
    )
}

@Composable
private fun PasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    show: Boolean,
    onToggle: () -> Unit,
    isError: Boolean
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text("••••••••••", fontFamily = Poppins, fontSize = 14.sp) },
        singleLine = true,
        isError = isError,
        visualTransformation = if (show) VisualTransformation.None
        else PasswordVisualTransformation(),
        trailingIcon = {
            Icon(
                painter = painterResource(
                    id = if (show) R.drawable.ic_visibility else R.drawable.ic_visibility_off
                ),
                contentDescription = if (show) "Sembunyikan kata sandi" else "Tampilkan kata sandi",
                tint = Color(0xFF9AA5B1),
                modifier = Modifier
                    .padding(end = 12.dp)
                    .size(22.dp)
                    .clickable { onToggle() }
            )
        },
        shape = RoundedCornerShape(12.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = FieldBg,
            unfocusedContainerColor = FieldBg,
            errorContainerColor = FieldBg,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            errorIndicatorColor = Color.Transparent
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

@Preview(showBackground = true)
@Composable
fun ResetPasswordScreenPreview() {
    KingKebabTheme {
        ResetPasswordScreen()
    }
}
