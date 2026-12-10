package com.shotcheck.app.features.auth.presentation.recuperar

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shotcheck.app.core.ui.components.BotonAccion
import com.shotcheck.app.core.ui.theme.AmarilloCampo
import com.shotcheck.app.core.ui.theme.NaranjaAccion
import com.shotcheck.app.core.ui.theme.RojoEstado
import com.shotcheck.app.core.ui.theme.TextoSecundario
import com.shotcheck.app.core.ui.theme.VerdeOscuro
import com.shotcheck.app.core.ui.theme.VerdePrimario
import com.shotcheck.app.features.auth.presentation.login.MarcoLogin

@Composable
fun RecuperarScreen(
    viewModel: RecuperarViewModel,
    onVolverLogin: () -> Unit,
) {
    val s by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(s.navegarALogin) {
        if (s.navegarALogin) onVolverLogin()
    }

    MarcoLogin {
        Text(
            "Recuperar Contraseña",
            color = VerdeOscuro,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            "Ingresa tu email y te enviamos un enlace para restablecer tu contraseña",
            color = TextoSecundario,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = s.correo,
            onValueChange = viewModel::onCorreo,
            singleLine = true,
            isError = s.errorCorreo != null,
            placeholder = { Text("tu@gmail.com", color = TextoSecundario) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = AmarilloCampo,
                unfocusedContainerColor = AmarilloCampo,
                errorContainerColor = AmarilloCampo,
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                errorBorderColor = RojoEstado
            ),
            modifier = Modifier.fillMaxWidth()
        )
        if (s.errorCorreo != null) Text(s.errorCorreo!!, color = RojoEstado, fontSize = 12.sp)
        if (s.mensajeError != null) Text(s.mensajeError!!, color = RojoEstado, fontSize = 12.sp)
        if (s.mensajeExito != null) Text(s.mensajeExito!!, color = VerdePrimario, fontSize = 12.sp)

        BotonAccion(
            texto = "Enviar Enlace",
            color = NaranjaAccion,
            onClick = viewModel::enviarEnlace,
            enabled = !s.cargando,
            modifier = Modifier.fillMaxWidth().height(52.dp)
        )

        if (s.mensajeExito != null) {
            BotonAccion(
                texto = "Reenviar enlace",
                color = VerdeOscuro,
                onClick = viewModel::enviarEnlace,
                enabled = !s.cargando,
                modifier = Modifier.fillMaxWidth().height(48.dp)
            )
        }
    }
}
