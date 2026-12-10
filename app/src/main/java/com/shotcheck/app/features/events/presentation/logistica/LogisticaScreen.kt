package com.shotcheck.app.features.events.presentation.logistica

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shotcheck.app.core.ui.components.BarraEvento
import com.shotcheck.app.core.ui.components.BarraSuperior
import com.shotcheck.app.core.ui.components.BotonAccion
import com.shotcheck.app.core.ui.components.SeccionEvento
import com.shotcheck.app.core.ui.theme.AzulPetroleo
import com.shotcheck.app.core.ui.theme.FondoGeneral
import com.shotcheck.app.core.ui.theme.FondoTarjeta
import com.shotcheck.app.core.ui.theme.NaranjaAccion
import com.shotcheck.app.core.ui.theme.RojoEstado
import com.shotcheck.app.core.ui.theme.TextoPrincipal
import com.shotcheck.app.core.ui.theme.TextoSecundario
import com.shotcheck.app.core.ui.theme.VerdeOscuro
import com.shotcheck.app.core.ui.theme.VerdePrimario
import com.shotcheck.app.core.util.Formatos

/** UbicaciÃ³n del evento (contenido de la pantalla oscura "Event Location & Info", ya en paleta clara y en espaÃ±ol). */
@Composable
fun LogisticaScreen(viewModel: LogisticaViewModel, onAtras: () -> Unit, onIr: (SeccionEvento) -> Unit) {
    val s by viewModel.uiState.collectAsStateWithLifecycle()
    val contexto = LocalContext.current

    Column(Modifier.fillMaxSize().background(FondoGeneral)) {
        BarraSuperior("UbicaciÃ³n del evento", onAtras = onAtras)

        Box(Modifier.weight(1f).fillMaxWidth()) {
            val evento = s.evento
            when {
                s.cargando -> CircularProgressIndicator(color = AzulPetroleo, modifier = Modifier.align(Alignment.Center))
                s.mensajeError != null -> Text(s.mensajeError!!, color = RojoEstado, modifier = Modifier.padding(16.dp))
                evento == null -> Text("No se encontrÃ³ el evento", color = TextoSecundario, modifier = Modifier.padding(16.dp))
                else -> Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        DatoCaja("Hora de inicio", Formatos.horaCortaMayus(evento.horaMinutos), Icons.Filled.AccessTime, Modifier.weight(1f))
                        DatoCaja("Fecha", Formatos.fechaLarga(evento.fechaMillis), Icons.Filled.CalendarMonth, Modifier.weight(1f))
                    }

                    Etiqueta("DETALLES DEL LUGAR", Icons.Filled.Place)
                    Column(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(FondoTarjeta).padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // No hay foto aÃ©rea en los datos: se muestra un bloque con el pin y la etiqueta
                        Box(
                            Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(8.dp)).background(AzulPetroleo),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Place, contentDescription = null, tint = Color.White, modifier = Modifier.size(48.dp))
                            Text(
                                "Evento privado",
                                color = Color.White,
                                fontSize = 11.sp,
                                modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
                                    .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(50))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Text(s.nombreLugar, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextoPrincipal)
                        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.Place, contentDescription = null, tint = AzulPetroleo)
                            Text(s.direccion, fontSize = 14.sp, color = TextoSecundario)
                        }

                        Text("INSTRUCCIONES DE LLEGADA", fontSize = 11.sp, color = TextoSecundario, fontWeight = FontWeight.Bold)
                        Text(
                            evento.notas.ifBlank { "Sin instrucciones de llegada" },
                            fontSize = 14.sp,
                            color = TextoPrincipal,
                            modifier = Modifier.fillMaxWidth().border(1.dp, TextoSecundario, RoundedCornerShape(6.dp)).padding(10.dp)
                        )

                        // La alerta de clima va ARRIBA del botÃ³n de Maps
                        AlertaClima()

                        BotonAccion(
                            "Abrir en Google Maps", AzulPetroleo,
                            { abrirMaps(contexto, evento.ubicacion) },
                            Modifier.fillMaxWidth().height(50.dp)
                        )
                    }

                    Etiqueta("CONTACTO PRINCIPAL", Icons.Filled.Person)
                    Column(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(FondoTarjeta).padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(
                                Modifier.size(56.dp).clip(RoundedCornerShape(50)).background(VerdeOscuro),
                                contentAlignment = Alignment.Center
                            ) { Icon(Icons.Filled.Person, contentDescription = null, tint = Color.White) }
                            Column {
                                Text(evento.cliente, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextoPrincipal)
                                Text("Organizador principal del evento", fontSize = 13.sp, color = TextoSecundario)
                            }
                        }
                        BotonAccion(
                            "Llamar a cliente", VerdePrimario,
                            { llamar(contexto, evento.telefono, s.telefonoValido) },
                            Modifier.fillMaxWidth().height(50.dp)
                        )
                        BotonAccion(
                            "Emergencia: 911", RojoEstado,
                            { llamar(contexto, "911", true) },
                            Modifier.fillMaxWidth().height(44.dp)
                        )
                    }
                }
            }
        }

        // Barra inferior siempre visible
        BarraEvento(SeccionEvento.LOGISTICA, onIr)
    }
}

@Composable
private fun DatoCaja(titulo: String, valor: String, icono: ImageVector, modifier: Modifier) {
    Column(modifier.clip(RoundedCornerShape(10.dp)).background(FondoTarjeta).padding(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(icono, contentDescription = null, tint = AzulPetroleo, modifier = Modifier.size(16.dp))
            Text(titulo.uppercase(), fontSize = 11.sp, color = TextoSecundario, fontWeight = FontWeight.Bold)
        }
        Text(valor, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextoPrincipal)
    }
}

@Composable
private fun Etiqueta(texto: String, icono: ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(icono, contentDescription = null, tint = AzulPetroleo, modifier = Modifier.size(20.dp))
        Text(texto, fontSize = 12.sp, color = TextoSecundario, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun AlertaClima() {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color(0xFFE8F1F5)).padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(Icons.Filled.Warning, contentDescription = null, tint = AzulPetroleo)
        Column {
            Text("Alerta de clima", color = AzulPetroleo, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(
                "Parcialmente nublado, 24Â°C. 20% de probabilidad de lluvia durante la ceremonia. " +
                    "Equipo recomendado: protectores contra lluvia para exteriores.",
                fontSize = 13.sp,
                color = TextoSecundario
            )
        }
    }
}

private fun abrirMaps(contexto: Context, direccion: String) {
    val consulta = Uri.encode(direccion)
    val intentMaps = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$consulta")).setPackage("com.google.android.apps.maps")
    try {
        contexto.startActivity(intentMaps)
    } catch (e: ActivityNotFoundException) {
        try {
            contexto.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=$consulta"))
            )
        } catch (e2: ActivityNotFoundException) {
            Toast.makeText(contexto, "No se encontrÃ³ una app para abrir mapas", Toast.LENGTH_SHORT).show()
        }
    }
}

private fun llamar(contexto: Context, telefono: String, valido: Boolean) {
    if (telefono.isBlank()) {
        Toast.makeText(contexto, "No hay número de teléfono del cliente", Toast.LENGTH_SHORT).show()
        return
    }
    if (!valido) {
        Toast.makeText(contexto, "Ingresa 10 dígitos", Toast.LENGTH_SHORT).show()
        return
    }
    try {
        // ACTION_DIAL abre el marcador con el número; no llama directo ni pide permisos.
        contexto.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$telefono")))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(contexto, "No se encontró una app para llamar", Toast.LENGTH_SHORT).show()
    }
}
