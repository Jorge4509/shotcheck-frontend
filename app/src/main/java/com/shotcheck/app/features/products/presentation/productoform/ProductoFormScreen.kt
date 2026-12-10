package com.shotcheck.app.features.products.presentation.productoform

import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shotcheck.app.core.ui.components.BarraSuperior
import com.shotcheck.app.core.ui.components.BotonAccion
import com.shotcheck.app.core.ui.components.CampoFormulario
import com.shotcheck.app.core.ui.components.MensajeError
import com.shotcheck.app.core.ui.components.TituloSeccion
import com.shotcheck.app.core.ui.theme.AzulPetroleo
import com.shotcheck.app.core.ui.theme.FondoGeneral
import com.shotcheck.app.core.ui.theme.GrisCampo
import com.shotcheck.app.core.ui.theme.GrisSecundario
import com.shotcheck.app.core.ui.theme.RojoEstado
import com.shotcheck.app.core.ui.theme.TextoPrincipal
import com.shotcheck.app.core.ui.theme.TextoSecundario
import com.shotcheck.app.core.ui.theme.VerdePrimario
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.net.URL

@Composable
fun ProductoFormScreen(viewModel: ProductoFormViewModel, onAtras: () -> Unit) {
    val s by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var mostrarSelectorOrigen by remember { mutableStateOf(false) }
    var modoReemplazoIndex by remember { mutableStateOf<Int?>(null) }
    var reemplazarExistente by remember { mutableStateOf(false) }
    var mostrarDetalleExistente by remember { mutableStateOf(false) }

    val galeriaLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            runCatching {
                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                if (bytes != null) {
                    val idx = modoReemplazoIndex
                    when {
                        reemplazarExistente -> viewModel.reemplazarImagenExistente(bytes, "equipo_${System.currentTimeMillis()}.jpg")
                        idx != null -> viewModel.reemplazarImagen(idx, bytes, "equipo_${System.currentTimeMillis()}.jpg")
                        else -> viewModel.agregarImagen(bytes, "equipo_${System.currentTimeMillis()}.jpg")
                    }
                }
            }
        }
        modoReemplazoIndex = null
        reemplazarExistente = false
    }

    val camaraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) {
            val stream = ByteArrayOutputStream()
            bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 90, stream)
            val bytes = stream.toByteArray()
            val idx = modoReemplazoIndex
            when {
                reemplazarExistente -> viewModel.reemplazarImagenExistente(bytes, "equipo_${System.currentTimeMillis()}.jpg")
                idx != null -> viewModel.reemplazarImagen(idx, bytes, "equipo_${System.currentTimeMillis()}.jpg")
                else -> viewModel.agregarImagen(bytes, "equipo_${System.currentTimeMillis()}.jpg")
            }
        }
        modoReemplazoIndex = null
        reemplazarExistente = false
    }

    LaunchedEffect(s.guardado) {
        if (s.guardado) {
            Toast.makeText(context, s.mensajeExito ?: "Equipo guardado exitosamente", Toast.LENGTH_SHORT).show()
            viewModel.limpiarMensajeExito()
            onAtras()
        }
    }

    val detalleIndex = s.indiceDetalle
    if (detalleIndex != null && detalleIndex in s.imagenes.indices) {
        ImageDetailScreen(
            imagen = s.imagenes[detalleIndex],
            imageUrl = null,
            index = detalleIndex,
            total = s.imagenes.size,
            onAtras = viewModel::cerrarDetalle,
            onAnterior = viewModel::irDetalleAnterior,
            onSiguiente = viewModel::irDetalleSiguiente,
            onCambiarImagen = { modoReemplazoIndex = detalleIndex; mostrarSelectorOrigen = true },
            onRenombrar = { nuevoNombre -> viewModel.renombrarImagen(detalleIndex, nuevoNombre) },
            onEliminar = { viewModel.quitarImagen(detalleIndex) }
        )
    } else if (mostrarDetalleExistente && !s.imagenExistenteUrl.isNullOrBlank()) {
        ImageDetailScreen(
            imagen = null,
            imageUrl = s.imagenExistenteUrl,
            titulo = s.titulo.ifBlank { "Imagen" },
            index = 0,
            total = 1,
            onAtras = { mostrarDetalleExistente = false },
            onAnterior = {},
            onSiguiente = {},
            onCambiarImagen = { reemplazarExistente = true; mostrarSelectorOrigen = true },
            onRenombrar = { },
            onEliminar = { viewModel.quitarImagenExistente(); mostrarDetalleExistente = false }
        )
    } else {
        Column(Modifier.fillMaxSize().background(FondoGeneral)) {
            BarraSuperior(if (s.esEdicion) "Editar Equipo" else "Agregar Equipo Nuevo", onAtras = onAtras)

            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CampoFormulario("Título:", s.titulo, viewModel::onTitulo, "Boda básica", error = s.errorTitulo)
                CampoFormulario("Precio:", s.precio, viewModel::onPrecio, "300", error = s.errorPrecio, keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)

                TituloSeccion("Equipamiento")
                Text("Toca + para agregar una imagen (cámara o galería).", color = TextoSecundario, fontSize = 12.sp)

                val tieneExistente = !s.imagenExistenteUrl.isNullOrBlank() && s.imagenes.isEmpty()
                val tarjetas = s.imagenes
                val total = maxOf(3, tarjetas.size + (if (tieneExistente) 1 else 0) + 1)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    (0 until total step 3).forEach { filaInicio ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            (0 until 3).forEach { col ->
                                val index = filaInicio + col
                                Box(Modifier.weight(1f)) {
                                    when {
                                        tieneExistente && index == 0 -> TarjetaImagenUrl(s.imagenExistenteUrl!!, s.titulo.ifBlank { "Imagen" }) { mostrarDetalleExistente = true }
                                        tieneExistente && index == 1 -> TarjetaAgregar { mostrarSelectorOrigen = true }
                                        !tieneExistente && index == tarjetas.size -> TarjetaAgregar { mostrarSelectorOrigen = true }
                                        !tieneExistente && index < tarjetas.size -> TarjetaImagen(tarjetas[index], onClick = { viewModel.abrirDetalle(index) })
                                        tieneExistente && index > 1 && (index - 2) < 0 -> Box(Modifier.fillMaxWidth().aspectRatio(0.95f))
                                        else -> Box(Modifier.fillMaxWidth().aspectRatio(0.95f).background(GrisCampo, RoundedCornerShape(10.dp)).border(1.dp, Color.Black, RoundedCornerShape(10.dp)))
                                    }
                                }
                            }
                        }
                    }
                }

                if (s.subiendoImagen) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator(modifier = Modifier.height(20.dp), color = AzulPetroleo, strokeWidth = 2.dp)
                        Text("Subiendo imagen...", color = TextoSecundario, fontSize = 13.sp)
                    }
                }

                if (s.mensajeError != null) MensajeError(s.mensajeError)
            }

            Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BotonAccion("Cancelar", GrisSecundario, onAtras, Modifier.weight(1f).height(48.dp))
                BotonAccion(if (s.cargando) "Guardando..." else if (s.esEdicion) "Guardar" else "Crear", VerdePrimario, viewModel::guardar, Modifier.weight(1f).height(48.dp), enabled = !s.cargando)
            }
        }
    }

    if (mostrarSelectorOrigen) {
        AlertDialog(
            onDismissRequest = { /* no cerrar al tocar fuera */ },
            properties = DialogProperties(dismissOnClickOutside = false, dismissOnBackPress = false),
            title = { Text("Agregar imagen") },
            text = { Text("Selecciona una opción") },
            confirmButton = {
                TextButton(onClick = { mostrarSelectorOrigen = false; galeriaLauncher.launch("image/*") }) { Text("Elegir de Galería") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { mostrarSelectorOrigen = false; camaraLauncher.launch() }) { Text("Tomar foto con Cámara") }
                    TextButton(onClick = { mostrarSelectorOrigen = false; modoReemplazoIndex = null; reemplazarExistente = false }) { Text("Cancelar") }
                }
            }
        )
    }
}

@Composable
private fun ImageDetailScreen(
    imagen: ImagenPendiente?,
    imageUrl: String?,
    titulo: String = imagen?.nombre ?: "Imagen",
    index: Int,
    total: Int,
    onAtras: () -> Unit,
    onAnterior: () -> Unit,
    onSiguiente: () -> Unit,
    onCambiarImagen: () -> Unit,
    onRenombrar: (String) -> Unit,
    onEliminar: () -> Unit,
) {
    var mostrarRenombrar by remember { mutableStateOf(false) }
    var mostrarEliminar by remember { mutableStateOf(false) }
    var nombreEditado by remember(titulo) { mutableStateOf(titulo) }

    val bitmap = remember(imagen?.bytes) {
        imagen?.bytes?.let { runCatching { BitmapFactory.decodeByteArray(it, 0, it.size)?.asImageBitmap() }.getOrNull() }
    }
    val remoteBitmap = rememberRemoteBitmap(imageUrl.takeIf { bitmap == null })

    Column(Modifier.fillMaxSize().background(FondoGeneral)) {
        Row(
            modifier = Modifier.fillMaxWidth().background(com.shotcheck.app.core.ui.theme.VerdeOscuro).padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onAtras) { Text("←", color = Color.White, fontSize = 20.sp) }
            Text(titulo, color = Color.White, fontSize = 18.sp, modifier = Modifier.weight(1f))
            IconButton(onClick = onCambiarImagen) { Icon(Icons.Filled.CameraAlt, contentDescription = "Cambiar imagen", tint = Color.White) }
            IconButton(onClick = { nombreEditado = titulo; mostrarRenombrar = true }) { Icon(Icons.Filled.Edit, contentDescription = "Renombrar", tint = Color.White) }
            IconButton(onClick = { mostrarEliminar = true }) { Icon(Icons.Filled.Delete, contentDescription = "Eliminar", tint = Color.White) }
        }

        Box(Modifier.weight(1f).fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
            val bmp = bitmap ?: remoteBitmap
            if (bmp != null) {
                Image(bitmap = bmp, contentDescription = titulo, modifier = Modifier.fillMaxWidth().fillMaxHeight(), contentScale = ContentScale.Fit)
            } else {
                Box(Modifier.fillMaxWidth().aspectRatio(1f).background(GrisCampo, RoundedCornerShape(10.dp)).border(1.dp, Color.Black, RoundedCornerShape(10.dp)))
            }
        }

        Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onAnterior, enabled = index > 0) { Text("<", color = if (index > 0) TextoPrincipal else TextoSecundario) }
            Text("${index + 1}/$total", color = TextoPrincipal, modifier = Modifier.padding(horizontal = 16.dp))
            TextButton(onClick = onSiguiente, enabled = index < total - 1) { Text(">", color = if (index < total - 1) TextoPrincipal else TextoSecundario) }
        }
    }

    if (mostrarRenombrar) {
        AlertDialog(
            onDismissRequest = { /* no cerrar al tocar fuera */ },
            properties = DialogProperties(dismissOnClickOutside = false, dismissOnBackPress = false),
            title = { Text("Renombrar") },
            text = { OutlinedTextField(value = nombreEditado, onValueChange = { nombreEditado = it }, singleLine = true, label = { Text("Nombre") }) },
            confirmButton = { TextButton(onClick = { onRenombrar(nombreEditado); mostrarRenombrar = false }) { Text("Guardar") } },
            dismissButton = { TextButton(onClick = { mostrarRenombrar = false }) { Text("Cancelar") } }
        )
    }

    if (mostrarEliminar) {
        AlertDialog(
            onDismissRequest = { /* no cerrar al tocar fuera */ },
            properties = DialogProperties(dismissOnClickOutside = false, dismissOnBackPress = false),
            title = { Text("Eliminar foto") },
            text = { Text("¿Deseas borrar esta foto de forma permanente?") },
            confirmButton = { TextButton(onClick = { mostrarEliminar = false; onEliminar() }) { Text("Eliminar", color = RojoEstado) } },
            dismissButton = { TextButton(onClick = { mostrarEliminar = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun TarjetaAgregar(onClick: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .aspectRatio(0.95f)
            .background(GrisCampo, RoundedCornerShape(10.dp))
            .border(1.dp, Color.Black, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Filled.Add, contentDescription = "Agregar imagen", tint = AzulPetroleo)
            Text("Agregar", color = TextoSecundario, fontSize = 12.sp)
        }
    }
}

@Composable
private fun TarjetaImagen(imagen: ImagenPendiente, onClick: () -> Unit) {
    val bitmap = remember(imagen.bytes) {
        runCatching { BitmapFactory.decodeByteArray(imagen.bytes, 0, imagen.bytes.size)?.asImageBitmap() }.getOrNull()
    }
    Box(
        Modifier
            .fillMaxWidth()
            .aspectRatio(0.95f)
            .background(GrisCampo, RoundedCornerShape(10.dp))
            .border(1.dp, Color.Black, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        if (bitmap != null) {
            Image(bitmap = bitmap, contentDescription = imagen.nombre, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        } else {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Imagen", color = TextoSecundario, fontSize = 12.sp) }
        }
        Text(
            imagen.nombre,
            color = Color.White,
            fontSize = 10.sp,
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(com.shotcheck.app.core.ui.theme.VerdeOscuro).padding(4.dp)
        )
    }
}

@Composable
private fun TarjetaImagenUrl(url: String, nombre: String, onClick: () -> Unit) {
    val bitmap = rememberRemoteBitmap(url)
    Box(
        Modifier
            .fillMaxWidth()
            .aspectRatio(0.95f)
            .background(GrisCampo, RoundedCornerShape(10.dp))
            .border(1.dp, Color.Black, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        if (bitmap != null) {
            Image(bitmap = bitmap, contentDescription = nombre, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        } else {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Imagen", color = TextoSecundario, fontSize = 12.sp) }
        }
        Text(
            nombre,
            color = Color.White,
            fontSize = 10.sp,
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(com.shotcheck.app.core.ui.theme.VerdeOscuro).padding(4.dp)
        )
    }
}

@Composable
fun rememberRemoteBitmap(url: String?): ImageBitmap? {
    val resolved = resolveImageUrl(url)
    val state = produceState<ImageBitmap?>(initialValue = null, key1 = resolved) {
        value = if (resolved.isNullOrBlank()) null else withContext(Dispatchers.IO) {
            runCatching {
                URL(resolved).openStream().use { BitmapFactory.decodeStream(it)?.asImageBitmap() }
            }.getOrNull()
        }
    }
    return state.value
}

private fun resolveImageUrl(url: String?): String? {
    val raw = url?.trim().orEmpty()
    if (raw.isBlank()) return null
    if (raw.startsWith("http://") || raw.startsWith("https://")) return raw
    val base = "https://shotcheck-backend-production.up.railway.app/"
    return base + raw.removePrefix("/")
}
