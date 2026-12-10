package com.shotcheck.app.features.events.presentation.eventoform

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shotcheck.app.core.ui.components.BarraSuperior
import com.shotcheck.app.core.ui.components.BotonAccion
import com.shotcheck.app.core.ui.components.CajaSeleccion
import com.shotcheck.app.core.ui.components.CampoFormulario
import com.shotcheck.app.core.ui.components.MensajeError
import com.shotcheck.app.core.ui.components.colorCampo
import com.shotcheck.app.core.ui.theme.AzulPetroleo
import com.shotcheck.app.core.ui.theme.FondoGeneral
import com.shotcheck.app.core.ui.theme.FondoTarjeta
import com.shotcheck.app.core.ui.theme.GrisCampo
import com.shotcheck.app.core.ui.theme.GrisSecundario
import com.shotcheck.app.core.ui.theme.RojoEstado
import com.shotcheck.app.core.ui.theme.TextoPrincipal
import com.shotcheck.app.core.ui.theme.TextoSecundario
import com.shotcheck.app.core.ui.theme.VerdePrimario
import com.shotcheck.app.core.util.Formatos
import com.shotcheck.app.domain.model.Roles

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventoFormScreen(viewModel: EventoFormViewModel, onAtras: () -> Unit) {
    val s by viewModel.uiState.collectAsStateWithLifecycle()
    var mostrarFecha by remember { mutableStateOf(false) }
    var mostrarHora by remember { mutableStateOf(false) }
    var mostrarPeriodo by remember { mutableStateOf(false) }
    var confirmarEliminar by remember { mutableStateOf(false) }

    LaunchedEffect(s.guardado) { if (s.guardado) onAtras() }
    // El AYUDANTE no puede estar aquÃ­: si llega, se regresa.
    LaunchedEffect(s.rol) { if (s.rol != null && s.rol != Roles.ADMIN) onAtras() }

    Column(Modifier.fillMaxSize().background(FondoGeneral)) {
        BarraSuperior(if (s.esEdicion) "Editar evento" else "Agregar evento", onAtras = onAtras)

        if (s.cargando && s.esEdicion && s.nombre.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = AzulPetroleo) }
            return@Column
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(12.dp)
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(FondoTarjeta)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CampoFormulario("Nombre del evento", s.nombre, viewModel::onNombre, "Nombre del Evento", error = s.errores.nombre)
                CampoFormulario("Nombre del cliente", s.cliente, viewModel::onCliente, "Nombre del contacto", error = s.errores.cliente)
                CampoFormulario(
                    "NÃºmero telefÃ³nico", s.telefono, viewModel::onTelefono, "NÃºm. telefÃ³nico",
                    error = s.errores.telefono, keyboardType = KeyboardType.Number
                )
                CampoFormulario("UbicaciÃ³n", s.ubicacion, viewModel::onUbicacion, "UbicaciÃ³n del evento", error = s.errores.ubicacion)

                // ---- Tipo de equipamiento ----
                Text("Tipo de equipamiento", fontSize = 12.sp, color = TextoPrincipal)
                SelectorTipoEquipo(s, viewModel)
                MensajeError(s.errores.tipoEquipo)

                // ---- Fecha y hora ----
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.weight(1f)) {
                        Text("Fecha", fontSize = 12.sp, color = TextoPrincipal)
                        CajaSeleccion(
                            texto = s.fechaMillis?.let { Formatos.fechaCorta(it) } ?: "dd/mm/aa",
                            esPlaceholder = s.fechaMillis == null,
                            icono = Icons.Filled.CalendarMonth,
                            onClick = { mostrarFecha = true },
                            hayError = s.errores.fecha != null,
                            modifier = Modifier.fillMaxWidth()
                        )
                        MensajeError(s.errores.fecha)
                    }
                    Column(Modifier.weight(1f)) {
                        Text("Hora", fontSize = 12.sp, color = TextoPrincipal)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            CajaSeleccion(
                                texto = if (s.horaMinutos != null) String.format("%02d:%02d", s.hora12, s.minuto) else "HH:MM",
                                esPlaceholder = s.horaMinutos == null,
                                icono = Icons.Filled.KeyboardArrowDown,
                                onClick = { mostrarHora = true },
                                hayError = s.errores.hora != null,
                                modifier = Modifier.weight(1f)
                            )
                            Box {
                                CajaSeleccion(
                                    texto = if (s.esPm) "PM" else "AM",
                                    esPlaceholder = false,
                                    icono = Icons.Filled.KeyboardArrowDown,
                                    onClick = { mostrarPeriodo = true }
                                )
                                DropdownMenu(expanded = mostrarPeriodo, onDismissRequest = { mostrarPeriodo = false }) {
                                    DropdownMenuItem(text = { Text("AM") }, onClick = { viewModel.onPeriodo(false); mostrarPeriodo = false })
                                    DropdownMenuItem(text = { Text("PM") }, onClick = { viewModel.onPeriodo(true); mostrarPeriodo = false })
                                }
                            }
                        }
                        MensajeError(s.errores.hora)
                    }
                }

                // ---- Notas adicionales (texto) ----
                Text("Notas Adicionales", fontSize = 12.sp, color = TextoPrincipal)
                OutlinedTextField(
                    value = s.notas,
                    onValueChange = viewModel::onNotas,
                    shape = RoundedCornerShape(2.dp),
                    colors = colorCampo(),
                    textStyle = TextStyle(fontSize = 14.sp, color = TextoPrincipal),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 100.dp)
                )

                // ---- Notas adicionales con botÃ³n + (tomas) ----
                Text("Notas Adicionales", fontSize = 12.sp, color = TextoPrincipal)
                CajaTomas(s, viewModel)

                if (s.mensajeError != null) MensajeError(s.mensajeError)

                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    // Cancelar: no guarda nada; al salir se descarta el estado del formulario
                    BotonAccion("Cancelar", GrisSecundario, onAtras, Modifier.weight(1f).height(48.dp))
                    BotonAccion("Registrar", VerdePrimario, viewModel::registrar, Modifier.weight(1f).height(48.dp), enabled = !s.cargando)
                }
                if (s.esEdicion) {
                    BotonAccion("Eliminar evento", RojoEstado, { confirmarEliminar = true }, Modifier.fillMaxWidth().height(48.dp))
                }
            }
        }
    }

    if (mostrarFecha) {
        val hoy = Formatos.hoyUtcMillis()
        val permitirPasado = s.esEdicion
        val estadoFecha = rememberDatePickerState(
            initialSelectedDateMillis = s.fechaMillis,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean = permitirPasado || utcTimeMillis >= hoy
            }
        )
        DatePickerDialog(
            onDismissRequest = { mostrarFecha = false },
            confirmButton = {
                TextButton(onClick = {
                    estadoFecha.selectedDateMillis?.let { viewModel.onFecha(it) }
                    mostrarFecha = false
                }) { Text("Aceptar") }
            },
            dismissButton = { TextButton(onClick = { mostrarFecha = false }) { Text("Cancelar") } }
        ) { DatePicker(state = estadoFecha) }
    }

    if (mostrarHora) {
        val minutos = s.horaMinutos
        val estadoHora = rememberTimePickerState(
            initialHour = if (minutos != null) minutos / 60 else if (s.esPm) 12 else 8,
            initialMinute = minutos?.rem(60) ?: 0,
            is24Hour = false
        )
        AlertDialog(
            onDismissRequest = { mostrarHora = false },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.onHora(estadoHora.hour, estadoHora.minute)
                    mostrarHora = false
                }) { Text("Aceptar") }
            },
            dismissButton = { TextButton(onClick = { mostrarHora = false }) { Text("Cancelar") } },
            text = { TimePicker(state = estadoHora) }
        )
    }

    if (s.dialogoTomaVisible) {
        AlertDialog(
            onDismissRequest = viewModel::cerrarDialogoToma,
            title = { Text("Agregar toma") },
            text = {
                Column {
                    OutlinedTextField(
                        value = s.nuevaToma,
                        onValueChange = viewModel::onNuevaToma,
                        singleLine = true,
                        isError = s.errorToma != null,
                        placeholder = { Text("Foto a la novia individualmente", fontSize = 13.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                        modifier = Modifier.fillMaxWidth()
                    )
                    MensajeError(s.errorToma)
                }
            },
            confirmButton = { TextButton(onClick = viewModel::agregarToma) { Text("Agregar") } },
            dismissButton = { TextButton(onClick = viewModel::cerrarDialogoToma) { Text("Cancelar") } }
        )
    }

    if (confirmarEliminar) {
        AlertDialog(
            onDismissRequest = { confirmarEliminar = false },
            title = { Text("Eliminar evento") },
            text = { Text("Â¿Seguro que quieres eliminar este evento? Esta acciÃ³n no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = { confirmarEliminar = false; viewModel.eliminar() }) { Text("Eliminar", color = RojoEstado) }
            },
            dismissButton = { TextButton(onClick = { confirmarEliminar = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun SelectorTipoEquipo(s: EventoFormUiState, viewModel: EventoFormViewModel) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(GrisCampo)
            .border(1.dp, if (s.errores.tipoEquipo != null) RojoEstado else TextoPrincipal, RoundedCornerShape(2.dp))
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable { viewModel.onDropdown(!s.dropdownAbierto) }
                .padding(horizontal = 10.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                if (s.productoId != null) s.productoTitulo else "Tipo de Equipo",
                fontSize = 15.sp,
                color = if (s.productoId != null) TextoPrincipal else TextoSecundario
            )
            Icon(if (s.dropdownAbierto) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown, contentDescription = null)
        }
        if (s.dropdownAbierto) {
            Row(
                Modifier.fillMaxWidth().border(1.dp, TextoPrincipal),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.background(Color(0xFFBFD3F2)).padding(10.dp)) {
                    Icon(Icons.Filled.Search, contentDescription = "Buscar", tint = TextoSecundario)
                }
                OutlinedTextField(
                    value = s.busquedaProducto,
                    onValueChange = viewModel::onBusquedaProducto,
                    singleLine = true,
                    placeholder = { Text("Buscar...", fontSize = 14.sp) },
                    colors = colorCampo(),
                    shape = RoundedCornerShape(0.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Column(Modifier.heightIn(max = 220.dp).verticalScroll(rememberScrollState())) {
                if (s.productosFiltrados.isEmpty()) {
                    Text("Sin resultados", color = TextoSecundario, modifier = Modifier.padding(12.dp), fontSize = 14.sp)
                }
                s.productosFiltrados.forEach { p ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .border(0.5.dp, TextoPrincipal)
                            .clickable { viewModel.onProducto(p) }
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(p.titulo, fontSize = 15.sp, color = TextoPrincipal)
                        Text(Formatos.precio(p.precio), fontSize = 11.sp, color = TextoPrincipal)
                    }
                }
            }
        }
    }
}

@Composable
private fun CajaTomas(s: EventoFormUiState, viewModel: EventoFormViewModel) {
    Column(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 180.dp)
            .background(GrisCampo)
            .border(1.dp, TextoPrincipal)
            .padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(40.dp)
                .background(Color(0xFFB3B3B3))
                .border(1.dp, TextoPrincipal)
                .clickable { viewModel.abrirDialogoToma() },
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Filled.Add, contentDescription = "Agregar toma") }

        s.tomas.forEachIndexed { indice, toma ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF8F8F8))
                    .border(1.dp, TextoPrincipal)
                    .padding(start = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(toma, fontSize = 13.sp, color = TextoPrincipal, modifier = Modifier.weight(1f).padding(vertical = 10.dp))
                IconButton(onClick = { viewModel.quitarToma(indice) }, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Filled.Close, contentDescription = "Quitar toma")
                }
            }
        }
    }
}
