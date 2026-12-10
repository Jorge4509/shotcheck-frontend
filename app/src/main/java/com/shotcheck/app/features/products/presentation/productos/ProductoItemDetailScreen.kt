package com.shotcheck.app.features.products.presentation.productos

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shotcheck.app.core.ui.theme.FondoGeneral
import com.shotcheck.app.core.ui.theme.GrisCampo
import com.shotcheck.app.core.ui.theme.TextoPrincipal
import com.shotcheck.app.core.ui.theme.TextoSecundario
import com.shotcheck.app.core.ui.theme.VerdeOscuro
import com.shotcheck.app.features.products.presentation.productoform.rememberRemoteBitmap

@Composable
fun ProductoItemDetailScreen(
    nombreInicial: String,
    imageUrl: String?,
    onAtras: () -> Unit,
) {
    val nombre = nombreInicial.ifBlank { "Imagen" }
    val bitmap = rememberRemoteBitmap(imageUrl)

    Column(Modifier.fillMaxSize().background(FondoGeneral)) {
        Row(
            modifier = Modifier.fillMaxWidth().background(VerdeOscuro).padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onAtras) { Text("←", color = Color.White, fontSize = 20.sp) }
            Text(nombre, color = Color.White, fontSize = 18.sp, modifier = Modifier.weight(1f))
        }

        Box(Modifier.weight(1f).fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = nombre,
                    modifier = Modifier.fillMaxWidth().fillMaxHeight(),
                    contentScale = ContentScale.Fit
                )
            } else {
                Box(
                    Modifier.fillMaxWidth().height(280.dp).background(GrisCampo, RoundedCornerShape(10.dp)).border(1.dp, Color.Black, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Sin imagen", color = TextoSecundario)
                }
            }
        }

        Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Text("<", color = TextoSecundario)
            Text("1/1", color = TextoPrincipal, modifier = Modifier.padding(horizontal = 16.dp))
            Text(">", color = TextoSecundario)
        }
    }
}
