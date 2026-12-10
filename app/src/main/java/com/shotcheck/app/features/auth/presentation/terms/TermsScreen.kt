package com.shotcheck.app.features.auth.presentation.terms

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shotcheck.app.core.ui.components.BarraSuperior
import com.shotcheck.app.core.ui.theme.FondoGeneral
import com.shotcheck.app.core.ui.theme.TextoPrincipal
import com.shotcheck.app.core.ui.theme.TextoSecundario

@Composable
fun TermsScreen(onAtras: () -> Unit) {
    Column(Modifier.fillMaxSize().background(FondoGeneral)) {
        BarraSuperior("Términos y Condiciones", onAtras = onAtras)
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            TextoTitulo("Términos y Condiciones de Uso")
            TextoCuerpo(
                "Al crear una cuenta y usar ShotCheck, aceptas estos términos. " +
                    "La aplicación está destinada a la gestión de eventos, tomas y equipamiento fotográfico."
            )

            TextoTitulo("Uso de la cuenta")
            TextoCuerpo(
                "Eres responsable de mantener la confidencialidad de tus credenciales. " +
                    "Debes proporcionar información veraz y usar la aplicación de forma lícita."
            )

            TextoTitulo("Privacidad")
            TextoCuerpo(
                "Los datos que ingresas (correo, eventos y equipamiento) se usan para operar el servicio. " +
                    "No compartimos tu información con terceros, salvo obligación legal."
            )

            TextoTitulo("Contenido y responsabilidad")
            TextoCuerpo(
                "Eres responsable de la información registrada en la app. " +
                    "ShotCheck se ofrece \"tal cual\" y puede actualizarse o modificarse en cualquier momento."
            )

            TextoTitulo("Contacto")
            TextoCuerpo("Si tienes dudas sobre estos términos, contacta al administrador de la aplicación.")
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun TextoTitulo(texto: String) {
    Text(texto, color = TextoPrincipal, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp, bottom = 4.dp))
}

@Composable
private fun TextoCuerpo(texto: String) {
    Text(texto, color = TextoSecundario, fontSize = 14.sp, lineHeight = 20.sp, modifier = Modifier.fillMaxWidth())
}
