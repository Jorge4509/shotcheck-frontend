package com.shotcheck.app.features.auth.presentation.login

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shotcheck.app.core.ui.components.BotonAccion
import com.shotcheck.app.core.ui.theme.AmarilloCampo
import com.shotcheck.app.core.ui.theme.BeigeLogin
import com.shotcheck.app.core.ui.theme.NaranjaAccion
import com.shotcheck.app.core.ui.theme.RojoEstado
import com.shotcheck.app.core.ui.theme.TextoPrincipal
import com.shotcheck.app.core.ui.theme.TextoSecundario
import com.shotcheck.app.core.ui.theme.VerdeOscuro

/** Marco común de Login y Recuperar contraseña: fondo blanco, barras verdes arriba y abajo, tarjeta beige al centro. */
@Composable
fun MarcoLogin(contenido: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().background(Color.White)) {
        Box(Modifier.fillMaxWidth().height(56.dp).background(VerdeOscuro))
        Box(
            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 28.dp, vertical = 16.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(BeigeLogin)
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) { contenido() }
        }
        Box(Modifier.fillMaxWidth().height(56.dp).background(VerdeOscuro))
    }
}

@Composable
fun CampoLogin(
    valor: String,
    onCambio: (String) -> Unit,
    placeholder: String,
    icono: ImageVector,
    error: String?,
    keyboardType: KeyboardType = KeyboardType.Text,
    visual: VisualTransformation = VisualTransformation.None,
    trailing: @Composable (() -> Unit)? = null
) {
    Column {
        OutlinedTextField(
            value = valor,
            onValueChange = onCambio,
            singleLine = true,
            isError = error != null,
            placeholder = { Text(placeholder, color = TextoSecundario, fontWeight = FontWeight.Bold) },
            leadingIcon = { Icon(icono, contentDescription = null, tint = TextoPrincipal) },
            trailingIcon = trailing,
            visualTransformation = visual,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            shape = RoundedCornerShape(12.dp),
            textStyle = TextStyle(fontSize = 15.sp, color = TextoPrincipal),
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
        if (error != null) Text(error, color = RojoEstado, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onOlvideContrasena: () -> Unit,
    onCrearCuenta: () -> Unit,
    onLoginExitoso: () -> Unit
) {
    val s by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(s.sesionIniciada) {
        if (s.sesionIniciada) onLoginExitoso()
    }

    MarcoLogin {
        CampoLogin(
            valor = s.usuario,
            onCambio = viewModel::onUsuario,
            placeholder = "Usuario",
            icono = Icons.Filled.Person,
            error = null
        )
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
            placeholder = "Contraseña",
            icono = Icons.Filled.Lock,
            error = s.errorContrasena,
            keyboardType = KeyboardType.Password,
            visual = if (s.mostrarContrasena) VisualTransformation.None else PasswordVisualTransformation(),
            trailing = {
                IconButton(onClick = viewModel::onMostrarContrasena) {
                    Icon(
                        if (s.mostrarContrasena) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                        contentDescription = if (s.mostrarContrasena) "Ocultar contraseña" else "Mostrar contraseña",
                        tint = TextoPrincipal
                    )
                }
            }
        )

        Text(
            "¿Olvidaste tu contraseña?",
            color = TextoSecundario,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.End).clickable(onClick = onOlvideContrasena).padding(4.dp)
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = s.aceptaTerminos,
                onCheckedChange = viewModel::onTerminos,
                colors = CheckboxDefaults.colors(
                    checkedColor = NaranjaAccion,
                    uncheckedColor = AmarilloCampo,
                    checkmarkColor = Color.White
                )
            )
            Text("Acepto las Condiciones de uso y Política de Privacidad", fontSize = 12.sp, color = TextoPrincipal)
        }
        if (s.mostrarErrorTerminos) {
            Text("Debes aceptar los Términos y Condiciones para continuar", color = RojoEstado, fontSize = 12.sp)
        }
        if (s.mensajeError != null) {
            Text(s.mensajeError!!, color = RojoEstado, fontSize = 12.sp)
        }

        BotonAccion(
            texto = "Acceder",
            color = NaranjaAccion,
            onClick = viewModel::acceder,
            enabled = s.aceptaTerminos && !s.cargando,
            modifier = Modifier.fillMaxWidth().height(52.dp)
        )
        Text(
            "¿No tienes cuenta? Crear cuenta",
            color = TextoSecundario,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.CenterHorizontally).clickable(onClick = onCrearCuenta).padding(4.dp)
        )
        Spacer(Modifier.height(2.dp))
    }
}
