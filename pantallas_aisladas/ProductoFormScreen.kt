package com.shotcheck.app.features.products.presentation.productoform

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shotcheck.app.core.ui.components.BarraSuperior
import com.shotcheck.app.core.ui.components.BotonAccion
import com.shotcheck.app.core.ui.components.CampoFormulario
import com.shotcheck.app.core.ui.components.MensajeError
import com.shotcheck.app.core.ui.components.TituloSeccion
import com.shotcheck.app.core.ui.theme.AzulPetroleo
import com.shotcheck.app.core.ui.theme.FondoGeneral
import com.shotcheck.app.core.ui.theme.VerdePrimario
import com.shotcheck.app.core.ui.theme.GrisCampo
import com.shotcheck.app.core.ui.theme.TextoPrincipal
import com.shotcheck.app.core.ui.theme.TextoSecundario
import com.shotcheck.app.domain.model.Roles
import com.shotcheck.app.features.products.presentation.productos.TarjetaEquipo

/** Agregar Producto Nuevo. SOLO ADMIN: para el AYUDANTE esta pantalla no existe en la navegaciÃ³n. */
@Composable
fun ProductoFormScreen(viewModel: ProductoFormViewModel, onAtras: () -> Unit) {
    val s by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(s.guardado) { if (s.guardado) onAtras() }
    LaunchedEffect(s.rol) { if (s.rol != null && s.rol != Roles.ADMIN) onAtras() }

    Column(Modifier.fillMaxSize().background(FondoGeneral)) {
        BarraSuperior("Agregar Producto Nuevo", onAtras = onAtras)

        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CampoFormulario("TÃ­tulo:", s.titulo, viewModel::onTitulo, "Boda bÃ¡sica", error = s.errorTitulo)
            CampoFormulario(
                "Precio", s.precio, viewModel::onPrecio, "300",
                error = s.errorPrecio, keyboardType = KeyboardType.Number
            )
            TituloSeccion("Equipamiento")

            // CuadrÃ­cula de 3 columnas: primera tarjeta gris "+ Agregar", luego los equipos elegidos
            val tarjetas = s.equiposSeleccionados
            val total = maxOf(9, tarjetas.size + 1)
            val filas = (0 until ((total + 2) / 3)).toList()
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                filas.forEach { fila ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        (0 until 3).forEach { col ->
                            val posicion = fila * 3 + col
                            Box(Modifier.weight(1f)) {
                                when {
                                    posicion == 0 -> TarjetaAgregar(viewModel::abrirSelector)
                                    posicion - 1 < tarjetas.size -> {
                                        val equipo = tarjetas[posicion - 1]
                                        Box {
                                            TarjetaEquipo(equipo.nombre)
                                            Icon(
                                                Icons.Filled.Close,
                                                contentDescription = "Quitar ${equipo.nombre}",
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(4.dp)
                                                    .size(20.dp)
                                                    .clip(CircleShape)
                                                    .background(Color.White)
                                                    .clickable { viewModel.alternarEquipo(equipo.id) }
                                            )
                                        }
                                    }
                                    else -> TarjetaEquipo("")
                                }
                            }
                        }
                    }
                }
            }
            if (s.mensajeError != null) MensajeError(s.mensajeError)
        }

        // Barra inferior: botÃ³n azul "+" (crear equipo nuevo) y botÃ³n verde "Crear"
        Row(
            Modifier.fillMaxWidth().background(Color(0xFF5F636C)).padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                Modifier.size(52.dp).clip(CircleShape).background(AzulPetroleo).clickable { viewModel.abrirNuevoEquipo() },
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Filled.Add, contentDescription = "Crear equipo nuevo", tint = Color.White) }
            BotonAccion("Crear", VerdePrimario, viewModel::crear, Modifier.weight(1f).height(48.dp), enabled = !s.cargando)
        }
    }

    if (s.selectorVisible) {
        AlertDialog(
            onDismissRequest = viewModel::cerrarSelector,
            title = { Text("Equipamiento") },
            text = {
                Column(Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState())) {
                    if (s.elementos.isEmpty()) Text("No hay equipos. Crea uno con el botÃ³n +.", color = TextoSecundario)
                    s.elementos.forEach { e ->
                        Row(
                            Modifier.fillMaxWidth().clickable { viewModel.alternarEquipo(e.id) },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(checked = e.id in s.seleccionados, onCheckedChange = { viewModel.alternarEquipo(e.id) })
                            Text(e.nombre, fontSize = 15.sp, color = TextoPrincipal)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = viewModel::cerrarSelector) { Text("Listo") } },
            dismissButton = {
                TextButton(onClick = { viewModel.cerrarSelector(); viewModel.abrirNuevoEquipo() }) { Text("Crear equipo nuevo") }
            }
        )
    }

    if (s.nuevoEquipoVisible) {
        AlertDialog(
            onDismissRequest = viewModel::cerrarNuevoEquipo,
            title = { Text("Equipo nuevo") },
            text = {
                Column {
                    OutlinedTextField(
                        value = s.nombreNuevoEquipo,
                        onValueChange = viewModel::onNombreNuevoEquipo,
                        singleLine = true,
                        isError = s.errorNuevoEquipo != null,
                        placeholder = { Text("Nombre del equipo") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    MensajeError(s.errorNuevoEquipo)
                }
            },
            confirmButton = { TextButton(onClick = viewModel::crearEquipo) { Text("Crear") } },
            dismissButton = { TextButton(onClick = viewModel::cerrarNuevoEquipo) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun TarjetaAgregar(onClick: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .aspectRatio(0.95f)
            .background(Color(0xFF9BA1AF), RoundedCornerShape(10.dp))
            .border(1.dp, Color.Black, RoundedCornerShape(10.dp))
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Filled.Add, contentDescription = "Agregar equipamiento", modifier = Modifier.size(36.dp))
        Text("Agregar", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}
