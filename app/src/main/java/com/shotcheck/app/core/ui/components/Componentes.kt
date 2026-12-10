package com.shotcheck.app.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shotcheck.app.core.ui.theme.AzulPetroleo
import com.shotcheck.app.core.ui.theme.FondoTarjeta
import com.shotcheck.app.core.ui.theme.GrisCampo
import com.shotcheck.app.core.ui.theme.RojoEstado
import com.shotcheck.app.core.ui.theme.TextoPrincipal
import com.shotcheck.app.core.ui.theme.TextoSecundario
import com.shotcheck.app.core.ui.theme.VerdeCompletado
import com.shotcheck.app.core.ui.theme.VerdeOscuro
import com.shotcheck.app.domain.model.EstadoEquipo

@Composable
fun BarraSuperior(
    titulo: String,
    onAtras: (() -> Unit)? = null,
    onMenu: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(VerdeOscuro)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        when {
            onAtras != null -> IconButton(onClick = onAtras) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás", tint = Color.White)
            }
            onMenu != null -> IconButton(onClick = onMenu) {
                Icon(Icons.Filled.Menu, contentDescription = "Menú", tint = Color.White)
            }
            else -> Box(Modifier.size(48.dp))
        }
        Text(
            text = titulo,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun BotonAccion(
    texto: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(containerColor = color, disabledContainerColor = color.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(4.dp),
        modifier = modifier
    ) {
        Text(texto, color = Color.White, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun TituloSeccion(texto: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(VerdeOscuro)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(texto, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
    }
}

@Composable
fun ChipEstadoEquipo(estado: EstadoEquipo) {
    val (texto, color) = when (estado) {
        is EstadoEquipo.Listo -> "Listo" to VerdeCompletado
        is EstadoEquipo.Parcial -> "${estado.listos} de ${estado.total}" to Color(0xFFFACC15)
        is EstadoEquipo.Incompleto -> "Incompleto" to RojoEstado
    }
    Box(
        modifier = Modifier
            .background(color, RoundedCornerShape(4.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(texto, color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun BarraEvento(seleccionada: SeccionEvento, onIr: (SeccionEvento) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AzulPetroleo)
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        SeccionEvento.entries.forEach { sec ->
            val label = when (sec) {
                SeccionEvento.TOMAS -> "Tomas"
                SeccionEvento.LOGISTICA -> "Logística"
                SeccionEvento.EQUIPO -> "Equipo"
            }
            val seleccionado = sec == seleccionada
            Text(
                text = label,
                color = if (seleccionado) Color.White else Color.White.copy(alpha = 0.7f),
                fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Normal,
                modifier = Modifier
                    .clickable { onIr(sec) }
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
fun CampoFormulario(
    etiqueta: String,
    valor: String,
    onCambio: (String) -> Unit,
    placeholder: String,
    error: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
) {
    Text(etiqueta, fontSize = 12.sp, color = TextoPrincipal)
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        singleLine = true,
        isError = error != null,
        placeholder = { Text(placeholder, color = TextoSecundario, fontSize = 14.sp) },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(2.dp),
        colors = colorCampo(),
        textStyle = TextStyle(fontSize = 14.sp, color = TextoPrincipal),
        modifier = Modifier.fillMaxWidth()
    )
    MensajeError(error)
}

@Composable
fun CajaSeleccion(
    texto: String,
    esPlaceholder: Boolean,
    icono: ImageVector,
    onClick: () -> Unit,
    hayError: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .background(GrisCampo)
            .border(1.dp, if (hayError) RojoEstado else TextoPrincipal, RoundedCornerShape(2.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = texto,
            fontSize = 14.sp,
            color = if (esPlaceholder) TextoSecundario else TextoPrincipal,
            modifier = Modifier.weight(1f)
        )
        Icon(icono, contentDescription = null, tint = TextoPrincipal)
    }
}

@Composable
fun MensajeError(texto: String?) {
    if (texto != null) Text(texto, color = RojoEstado, fontSize = 12.sp)
}

@Composable
fun colorCampo(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = GrisCampo,
    unfocusedContainerColor = GrisCampo,
    errorContainerColor = GrisCampo,
    focusedBorderColor = TextoPrincipal,
    unfocusedBorderColor = TextoPrincipal,
    errorBorderColor = RojoEstado,
)
