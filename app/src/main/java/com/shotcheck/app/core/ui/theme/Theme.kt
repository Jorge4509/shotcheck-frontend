package com.shotcheck.app.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = VerdeOscuro,
    secondary = NaranjaAccion,
    background = FondoGeneral,
    surface = FondoTarjeta,
    error = RojoEstado,
)

@Composable
fun ShotCheckTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = Typography,
        content = content
    )
}
