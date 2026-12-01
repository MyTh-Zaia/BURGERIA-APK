
package com.exceedog.kingkebab.ui.splash

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.exceedog.kingkebab.R
import com.exceedog.kingkebab.ui.theme.KingKebabTheme

// Custom Font: Lobster
val Lobster = FontFamily(
    Font(R.font.lobster_regular, FontWeight.Normal)
)

// Custom Font: Poppins
val Poppins = FontFamily(
    Font(R.font.poppins_regular, FontWeight.Normal),
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_semibold, FontWeight.SemiBold)
)

@Composable
fun SplashScreen(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {

        // Logo
        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = "Logo",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth(0.65f)
                .align(Alignment.Center)
                .offset(y = (-100).dp)
        )

        // Gambar burger
        Image(
            painter = painterResource(
                id = R.drawable.img_burger_splash
            ),
            contentDescription = "KingKebab Burger",
            contentScale = ContentScale.FillWidth,
            alignment = Alignment.BottomStart,
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .align(Alignment.BottomStart)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SplashScreenPreview() {
    KingKebabTheme {
        SplashScreen()
    }
}
