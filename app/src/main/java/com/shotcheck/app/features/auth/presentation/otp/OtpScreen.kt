package com.shotcheck.app.features.auth.presentation.otp

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shotcheck.app.core.ui.components.BotonAccion
import com.shotcheck.app.core.ui.theme.NaranjaAccion
import com.shotcheck.app.core.ui.theme.RojoEstado
import com.shotcheck.app.core.ui.theme.TextoSecundario
import com.shotcheck.app.core.ui.theme.VerdeOscuro
import com.shotcheck.app.core.ui.theme.VerdePrimario
import com.shotcheck.app.features.auth.presentation.login.CampoLogin
import com.shotcheck.app.features.auth.presentation.login.MarcoLogin

@Composable
fun OtpScreen(
    viewModel: OtpViewModel,
    onVerificado: () -> Unit,
) {
    val s by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(s.verificado) {
        if (s.verificado) onVerificado()
    }

    MarcoLogin {
        Text("Verifica tu correo", color = VerdeOscuro, fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        Text(
            "Ingresa el código OTP enviado a\n${s.email}",
            color = TextoSecundario,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        CampoLogin(
            valor = s.codigo,
            onCambio = viewModel::onCodigo,
            placeholder = "Código OTP",
            icono = Icons.Filled.Lock,
            error = null,
            keyboardType = KeyboardType.Number
        )

        if (s.mensajeError != null) Text(s.mensajeError!!, color = RojoEstado, fontSize = 12.sp)
        if (s.mensajeInfo != null) Text(s.mensajeInfo!!, color = VerdePrimario, fontSize = 12.sp)

        BotonAccion(
            texto = "Verificar",
            color = NaranjaAccion,
            onClick = viewModel::verificar,
            enabled = !s.cargando,
            modifier = Modifier.fillMaxWidth().height(52.dp)
        )
        Spacer(Modifier.height(4.dp))
        BotonAccion(
            texto = "Reenviar código",
            color = VerdeOscuro,
            onClick = viewModel::reenviar,
            enabled = !s.cargando,
            modifier = Modifier.fillMaxWidth().height(48.dp)
        )
    }
}

