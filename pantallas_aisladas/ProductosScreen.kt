package com.shotcheck.app.features.products.presentation.productos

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shotcheck.app.core.ui.components.BarraSuperior
import com.shotcheck.app.core.ui.components.BotonAccion
import com.shotcheck.app.core.ui.components.TituloSeccion
import com.shotcheck.app.core.ui.theme.AzulPetroleo
import com.shotcheck.app.core.ui.theme.FondoGeneral
import com.shotcheck.app.core.ui.theme.FondoTarjeta
import com.shotcheck.app.core.ui.theme.GrisCampo
import com.shotcheck.app.core.ui.theme.NaranjaAccion
import com.shotcheck.app.core.ui.theme.RojoEstado
import com.shotcheck.app.core.ui.theme.TextoPrincipal
import com.shotcheck.app.core.ui.theme.TextoSecundario
import com.shotcheck.app.core.ui.theme.VerdeOscuro
import com.shotcheck.app.core.util.Formatos
import com.shotcheck.app.domain.model.Equipo
import com.shotcheck.app.domain.model.Producto
import com.shotcheck.app.domain.model.Roles

/** GestiÃ³n de Productos y CatÃ¡logo. SOLO ADMIN. */
@Composable
fun ProductosScreen(
    viewModel: ProductosViewModel,
    onMenu: () -> Unit,
    onAgregar: () -> Unit,
    onSinPermiso: () -> Unit
) {
    val s by viewModel.uiState.collectAsStateWithLifecycle()
    var productoAEliminar by remember { mutableStateOf<Producto?>(null) }

    LaunchedEffect(s.rol) { if (s.rol != null && s.rol != Roles.ADMIN) onSinPermiso() }

    Column(Modifier.fillMaxSize().background(FondoGeneral)) {
        BarraSuperior("GestiÃ³n de Productos y CatÃ¡logo", onMenu = onMenu)

        Row(
            Modifier.fillMaxWidth().padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = s.busqueda,
                onValueChange = viewModel::onBusqueda,
                singleLine = true,
                placeholder = { Text("Buscar...", color = TextoSecundario) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Buscar", tint = TextoSecundario) },
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = FondoTarjeta,
                    unfocusedContainerColor = FondoTarjeta,
                    focusedBorderColor = TextoPrincipal,
                    unfocusedBorderColor = TextoPrincipal
                ),
                modifier = Modifier.weight(1f)
            )
            if (s.puedeEditar) BotonAccion("Agregar", NaranjaAccion, onAgregar, Modifier.height(48.dp))
        }

        TituloSeccion("Equipamiento TÃ©cnico", Modifier.padding(horizontal = 10.dp))

        when {
            s.cargando -> Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AzulPetroleo)
            }
            s.mensajeError != null -> Text(s.mensajeError!!, color = RojoEstado, modifier = Modifier.padding(16.dp))
            s.elementos.isEmpty() -> Text("No hay productos registrados", color = TextoSecundario, modifier = Modifier.padding(16.dp))
            else -> LazyColumn(Modifier.padding(horizontal = 10.dp)) {
                items(s.elementos, key = { it.id }) { producto ->
                    val abierto = producto.id in s.expandidos
                    Column(Modifier.fillMaxWidth().border(1.dp, Color.Black)) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .background(FondoTarjeta)
                                .clickable { viewModel.alternarExpandido(producto.id) }
                                .padding(horizontal = 10.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(producto.titulo, fontSize = 17.sp, color = TextoPrincipal)
                            Text(
                                Formatos.precio(producto.precio),
                                fontSize = 12.sp,
                                color = TextoPrincipal,
                                modifier = Modifier.padding(start = 8.dp).weight(1f)
                            )
                            Icon(if (abierto) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown, contentDescription = null)
                        }
                        if (abierto) {
                            TituloSeccion("Equipamiento")
                            CuadriculaEquipos(producto.equipos)
                            if (s.puedeEditar) {
                                Row(
                                    Modifier.fillMaxWidth().background(Color(0xFFDCDCDC)).padding(horizontal = 8.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(onClick = { productoAEliminar = producto }) {
                                        Icon(Icons.Filled.Delete, contentDescription = null, tint = RojoEstado)
                                        Text(" Eliminar", color = RojoEstado)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    productoAEliminar?.let { p ->
        AlertDialog(
            onDismissRequest = { productoAEliminar = null },
            title = { Text("Eliminar producto") },
            text = { Text("Â¿Seguro que quieres eliminar \"${p.titulo}\"?") },
            confirmButton = {
                TextButton(onClick = { viewModel.eliminar(p.id); productoAEliminar = null }) { Text("Eliminar", color = RojoEstado) }
            },
            dismissButton = { TextButton(onClick = { productoAEliminar = null }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun CuadriculaEquipos(equipos: List<Equipo>) {
    Column(
        Modifier.fillMaxWidth().background(Color(0xFFDCDCDC)).padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (equipos.isEmpty()) Text("Sin equipamiento", color = TextoSecundario, fontSize = 13.sp)
        equipos.chunked(3).forEach { fila ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                fila.forEach { e -> Box(Modifier.weight(1f)) { TarjetaEquipo(e.nombre) } }
                repeat(3 - fila.size) { Box(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
fun TarjetaEquipo(nombre: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxWidth()
            .aspectRatio(0.95f)
            .background(GrisCampo, RoundedCornerShape(10.dp))
            .border(1.dp, Color.Black, RoundedCornerShape(10.dp))
    ) {
        Box(Modifier.weight(1f))
        Text(
            nombre,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 2,
            modifier = Modifier.fillMaxWidth().background(VerdeOscuro).padding(vertical = 3.dp)
        )
    }
}
