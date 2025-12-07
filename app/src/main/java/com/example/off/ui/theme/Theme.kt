package com.example.off.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    // NOU: Schimbăm Primary pentru a fi Verde Deschis pe fundal închis
    primary = CustomGreenLight,       // Verde Deschis pentru butoane
    onPrimary = TextColorDark,        // Text Negru pe Verde Deschis

    // NOU: Fundalul va fi Verde Închis
    background = CustomGreenDark,     // Fundalul principal (Verde Închis)
    onBackground = TextColorLight,    // Alb pe fundal închis

    surface = CustomGreenDark,        // Suprafețe (Carduri, etc.)
    onSurface = TextColorLight,       // Alb pe suprafața închisă

    secondary = CustomRed,
    onSecondary = TextColorLight,
    tertiary = CustomRed,
    onTertiary = TextColorLight,
    error = CustomRed,
    onError = TextColorLight
)

private val LightColorScheme = lightColorScheme(
    // butoane log in register
    primary = CustomGreenDark,        // Verde Închis pentru butoane
    onPrimary = TextColorLight,       // Text Alb pe Verde Închis

    // fundal
    background = CustomGreenLight,    // Fundalul principal (Verde Deschis)
    onBackground = TextColorDark,     // scris rosu pe fundal

    surface = CustomGreenLight,       // Suprafețe
    onSurface = TextColorDark,        // Negru pe suprafața deschisă

    secondary = CustomRed,
    onSecondary = TextColorLight,
    tertiary = CustomRed,
    onTertiary = TextColorLight,
    error = CustomRed,
    onError = TextColorLight
)

@Composable
fun OffTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Lăsăm dynamicColor, dar nu o mai folosim în logică
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        // AM ELIMINAT condiția Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

        // Acum se trece direct la DarkTheme sau LightTheme
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}