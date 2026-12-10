package com.shotcheck.app.features.events.presentation.tomas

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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shotcheck.app.core.ui.components.BarraEvento
import com.shotcheck.app.core.ui.components.BarraSuperior
import com.shotcheck.app.core.ui.components.SeccionEvento
import com.shotcheck.app.core.ui.theme.AzulPetroleo
import com.shotcheck.app.core.ui.theme.FondoGeneral
import com.shotcheck.app.core.ui.theme.FondoTarjeta
import com.shotcheck.app.core.ui.theme.RojoEstado
import com.shotcheck.app.core.ui.theme.TextoPrincipal
import com.shotcheck.app.core.ui.theme.TextoSecundario
import com.shotcheck.app.core.ui.theme.VerdeCompletado
import com.shotcheck.app.domain.model.EstadoEvento

@Composable
fun TomasScreen(viewModel: TomasViewModel, onAtras: () -> Unit, onIr: (SeccionEvento) -> Unit) {
    val s by viewModel.uiState.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize().background(FondoGeneral)) {
        BarraSuperior("Tomas del evento", onAtras = onAtras)

        s.evento?.let { e ->
            Column(Modifier.fillMaxWidth().padding(12.dp)) {
                Text(e.nombre, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextoPrincipal)
                Text(
                    (if (e.estado == EstadoEvento.EN_CURSO) "Evento en curso Â· " else "") + "${s.hechas} de ${s.elementos.size} tomas hechas",
                    fontSize = 13.sp,
                    color = TextoSecundario
                )
            }
        }

        Box(Modifier.weight(1f).fillMaxWidth()) {
            when {
                s.cargando -> CircularProgressIndicator(color = AzulPetroleo, modifier = Modifier.align(Alignment.Center))
                s.mensajeError != null -> Text(s.mensajeError!!, color = RojoEstado, modifier = Modifier.padding(16.dp))
                s.elementos.isEmpty() -> Text("Este evento no tiene tomas registradas", color = TextoSecundario, modifier = Modifier.padding(16.dp))
                else -> LazyColumn(Modifier.padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(s.elementos, key = { it.id }) { toma ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .background(FondoTarjeta)
                                .border(1.dp, Color.Black)
                                .clickable { viewModel.marcar(toma.id, !toma.hecha) }
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = toma.hecha,
                                onCheckedChange = { viewModel.marcar(toma.id, it) },
                                colors = CheckboxDefaults.colors(checkedColor = VerdeCompletado)
                            )
                            Text(
                                toma.texto,
                                fontSize = 15.sp,
                                color = if (toma.hecha) TextoSecundario else TextoPrincipal,
                                textDecoration = if (toma.hecha) TextDecoration.LineThrough else TextDecoration.None
                            )
                        }
                    }
                }
            }
        }

        BarraEvento(SeccionEvento.TOMAS, onIr)
    }
}
