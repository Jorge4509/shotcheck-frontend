package com.shotcheck.app.features.events.presentation.equipo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shotcheck.app.core.ui.components.BarraEvento
import com.shotcheck.app.core.ui.components.BarraSuperior
import com.shotcheck.app.core.ui.components.ChipEstadoEquipo
import com.shotcheck.app.core.ui.components.SeccionEvento
import com.shotcheck.app.core.ui.theme.AzulPetroleo
import com.shotcheck.app.core.ui.theme.FondoGeneral
import com.shotcheck.app.core.ui.theme.FondoTarjeta
import com.shotcheck.app.core.ui.theme.RojoEstado
import com.shotcheck.app.core.ui.theme.TextoPrincipal
import com.shotcheck.app.core.ui.theme.TextoSecundario
import com.shotcheck.app.core.ui.theme.VerdeCompletado

@Composable
fun EquipoScreen(viewModel: EquipoViewModel, onAtras: () -> Unit, onIr: (SeccionEvento) -> Unit) {
    val s by viewModel.uiState.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize().background(FondoGeneral)) {
        BarraSuperior("Conteo de equipo", onAtras = onAtras)

        s.evento?.let { e ->
            Row(
                Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(e.nombre, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextoPrincipal, modifier = Modifier.weight(1f))
                ChipEstadoEquipo(e.estadoEquipo)
            }
        }

        Box(Modifier.weight(1f).fillMaxWidth()) {
            when {
                s.cargando -> CircularProgressIndicator(color = AzulPetroleo, modifier = Modifier.align(Alignment.Center))
                s.mensajeError != null -> Text(s.mensajeError!!, color = RojoEstado, modifier = Modifier.padding(16.dp))
                s.elementos.isEmpty() -> Text("Este evento no tiene equipo asignado", color = TextoSecundario, modifier = Modifier.padding(16.dp))
                else -> LazyColumn(Modifier.padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(s.elementos, key = { it.equipoId }) { eq ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .background(FondoTarjeta)
                                .border(1.dp, Color.Black)
                                .clickable { viewModel.marcar(eq.equipoId, !eq.listo) }
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = eq.listo,
                                onCheckedChange = { viewModel.marcar(eq.equipoId, it) },
                                colors = CheckboxDefaults.colors(checkedColor = VerdeCompletado)
                            )
                            Text(eq.nombre, fontSize = 15.sp, color = TextoPrincipal)
                        }
                    }
                }
            }
        }

        BarraEvento(SeccionEvento.EQUIPO, onIr)
    }
}
