package com.shotcheck.app.features.auth.presentation.register

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shotcheck.app.core.ui.components.BotonAccion
import com.shotcheck.app.core.ui.theme.AmarilloCampo
import com.shotcheck.app.core.ui.theme.NaranjaAccion
import com.shotcheck.app.core.ui.theme.RojoEstado
import com.shotcheck.app.core.ui.theme.TextoPrincipal
import com.shotcheck.app.core.ui.theme.TextoSecundario
import com.shotcheck.app.core.ui.theme.VerdeOscuro
import com.shotcheck.app.features.auth.presentation.login.CampoLogin
import com.shotcheck.app.features.auth.presentation.login.MarcoLogin

@Composable
fun RegisterScreen(
    viewModel: RegisterViewModel,
    onIrLogin: () -> Unit,
    onVerTerminos: () -> Unit,
    onRegistroExitoso: (String) -> Unit,
) {
    val s by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(s.registroExitoso) {
        if (s.registroExitoso) onRegistroExitoso(s.correo)
    }

    MarcoLogin {
        Text("Crear cuenta", color = VerdeOscuro, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("Regístrate para continuar", color = TextoSecundario, fontSize = 13.sp)

        CampoLogin(
            valor = s.correo,
            onCambio = viewModel::onCorreo,
            placeholder = "Correo electrónico",
            icono = Icons.Filled.Email,
            error = s.errorCorreo,
            keyboardType = KeyboardType.Email
        )
        CampoLogin(
            valor = s.contrasena,
            onCambio = viewModel::onContrasena,
            placeholder = "Contraseña (mín. 8)",
            icono = Icons.Filled.Lock,
            error = s.errorContrasena,
            keyboardType = KeyboardType.Password,
            visual = if (s.mostrarContrasena) VisualTransformation.None else PasswordVisualTransformation(),
            trailing = {
                IconButton(onClick = viewModel::onMostrarContrasena) {
                    Icon(
                        if (s.mostrarContrasena) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                        contentDescription = null,
                        tint = TextoPrincipal
                    )
                }
            }
        )

        Text("Rol", color = TextoPrincipal, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = s.rol == "MEMBER",
                onClick = { viewModel.onRol("MEMBER") },
                label = { Text("Ayudante") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AmarilloCampo)
            )
            FilterChip(
                selected = s.rol == "ADMIN",
                onClick = { viewModel.onRol("ADMIN") },
                label = { Text("Admin") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AmarilloCampo)
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = s.aceptaTerminos,
                onCheckedChange = viewModel::onTerminos,
                colors = CheckboxDefaults.colors(checkedColor = NaranjaAccion, uncheckedColor = AmarilloCampo, checkmarkColor = Color.White)
            )
            Text(
                "Acepto las Condiciones de uso y Política de Privacidad",
                fontSize = 12.sp,
                color = TextoPrincipal,
                modifier = Modifier.clickable(onClick = onVerTerminos)
            )
        }
        if (s.mensajeError != null) Text(s.mensajeError!!, color = RojoEstado, fontSize = 12.sp)

        BotonAccion(
            texto = "Crear cuenta",
            color = NaranjaAccion,
            onClick = viewModel::registrar,
            enabled = !s.cargando,
            modifier = Modifier.fillMaxWidth().height(52.dp)
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "¿Ya tienes cuenta? Inicia sesión",
            color = TextoSecundario,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.CenterHorizontally).clickable(onClick = onIrLogin).padding(4.dp)
        )
    }
}
