package com.shotcheck.app.features.events.presentation.eventos

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shotcheck.app.core.ui.components.BarraSuperior
import com.shotcheck.app.core.ui.components.BotonAccion
import com.shotcheck.app.core.ui.components.ChipEstadoEquipo
import com.shotcheck.app.core.ui.components.TituloSeccion
import com.shotcheck.app.core.ui.theme.AzulPetroleo
import com.shotcheck.app.core.ui.theme.FondoGeneral
import com.shotcheck.app.core.ui.theme.FondoTarjeta
import com.shotcheck.app.core.ui.theme.GrisChevron
import com.shotcheck.app.core.ui.theme.NaranjaAccion
import com.shotcheck.app.core.ui.theme.RojoEstado
import com.shotcheck.app.core.ui.theme.TextoPrincipal
import com.shotcheck.app.core.ui.theme.TextoSecundario
import com.shotcheck.app.core.ui.theme.VerdeCompletado
import com.shotcheck.app.core.util.Formatos
import com.shotcheck.app.domain.model.EstadoEquipo
import com.shotcheck.app.domain.model.Evento

@Composable
fun EventosScreen(
    viewModel: EventosViewModel,
    onMenu: () -> Unit,
    onAgregar: () -> Unit,
    onEditar: (Long) -> Unit,
    onIniciarEvento: (Long) -> Unit,
    onConteo: (Long) -> Unit,
    onUbicacion: (Long) -> Unit
) {
    val s by viewModel.uiState.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize().background(FondoGeneral)) {
        BarraSuperior("Lista de tomas", onMenu = onMenu)

        Row(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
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
            // Solo el ADMIN ve el botÃ³n Agregar (se oculta, no se deshabilita)
            if (s.puedeEditar) {
                BotonAccion("Agregar", NaranjaAccion, onAgregar, Modifier.height(48.dp))
            }
        }

        TituloSeccion("Lista de Eventos", Modifier.padding(horizontal = 10.dp))

        when {
            s.cargando -> Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AzulPetroleo)
            }
            s.mensajeError != null -> Text(s.mensajeError!!, color = RojoEstado, modifier = Modifier.padding(16.dp))
            s.elementos.isEmpty() -> Text(
                if (s.busqueda.isBlank()) "No hay eventos registrados" else "Sin resultados",
                color = TextoSecundario,
                modifier = Modifier.padding(16.dp)
            )
            else -> LazyColumn(Modifier.padding(horizontal = 10.dp)) {
                items(s.elementos, key = { it.id }) { evento ->
                    TarjetaEvento(
                        evento = evento,
                        expandido = evento.id in s.expandidos,
                        puedeEditar = s.puedeEditar,
                        onAlternar = { viewModel.alternarExpandido(evento.id) },
                        onEditar = { onEditar(evento.id) },
                        onIniciar = { viewModel.iniciarEvento(evento.id) { onIniciarEvento(evento.id) } },
                        onConteo = { onConteo(evento.id) },
                        onUbicacion = { onUbicacion(evento.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TarjetaEvento(
    evento: Evento,
    expandido: Boolean,
    puedeEditar: Boolean,
    onAlternar: () -> Unit,
    onEditar: () -> Unit,
    onIniciar: () -> Unit,
    onConteo: () -> Unit,
    onUbicacion: () -> Unit
) {
    Column(Modifier.fillMaxWidth().border(BorderStroke(1.dp, Color.Black))) {
        Row(
            modifier = Modifier.fillMaxWidth().background(FondoTarjeta).padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(evento.nombre, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = TextoPrincipal)
                Text(
                    "fecha: ${Formatos.fechaLarga(evento.fechaMillis)}  Hora:${Formatos.horaCorta(evento.horaMinutos)}",
                    fontSize = 13.sp,
                    color = TextoPrincipal
                )
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Equipo:", fontSize = 10.sp, color = TextoPrincipal)
                    ChipEstadoEquipo(evento.estadoEquipo)
                }
                Box(
                    modifier = Modifier
                        .width(48.dp)
                        .height(24.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(GrisChevron)
                        .clickable(onClick = onAlternar),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (expandido) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                        contentDescription = if (expandido) "Contraer" else "Expandir",
                        tint = Color.Black
                    )
                }
            }
        }

        if (expandido) {
            Row(
                modifier = Modifier.fillMaxWidth().background(AzulPetroleo).padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Editar: SOLO ADMIN (oculto para el AYUDANTE)
                if (puedeEditar) {
                    AccionEvento(Icons.Filled.Edit, "Editar", Color.White, onEditar)
                }
                if (evento.estadoEquipo == EstadoEquipo.Listo) {
                    AccionEvento(Icons.Filled.Check, "Iniciar Evento", VerdeCompletado, onIniciar)
                } else {
                    AccionEvento(Icons.Filled.Checklist, "Conteo de equipo", Color.White, onConteo)
                }
                AccionEvento(Icons.Filled.Place, "UbicaciÃ³n", Color.White, onUbicacion)
            }
        }
    }
}

@Composable
private fun AccionEvento(icono: ImageVector, texto: String, colorIcono: Color, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 2.dp)
    ) {
        Icon(icono, contentDescription = texto, tint = colorIcono)
        Text(texto, color = Color.White, fontSize = 12.sp)
    }
}
