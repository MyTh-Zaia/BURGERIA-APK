package com.exceedog.kingkebab.ui.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.exceedog.kingkebab.ui.splash.Poppins

@Composable
fun AuthErrorText(message: String?) {
    if (message != null) {
        Text(
            text = message,
            fontFamily = Poppins,
            fontSize = 13.sp,
            color = Color(0xFFEF2A39)
        )
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
fun ButtonLabel(text: String, isLoading: Boolean) {
    if (isLoading) {
        CircularProgressIndicator(
            modifier = Modifier.size(22.dp),
            color = Color.White,
            strokeWidth = 2.5.dp
        )
    } else {
        Text(
            text = text,
            fontFamily = Poppins,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp
        )
    }
}
