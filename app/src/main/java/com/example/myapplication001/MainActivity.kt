package com.example.myapplication001

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.LinearOutSlowInEasing

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TourGuideTheme {
                MainScreen()
            }
        }
    }
}

private val LightColors = lightColorScheme(
    primary = Color(0xFF006A7A),
    onPrimary = Color.White,
    secondary = Color(0xFF00BFA5),
    background = Color(0xFFF7FEFF),
    surface = Color.White,
)
private val DarkColors = darkColorScheme(
    primary = Color(0xFF66E2FF),
    onPrimary = Color.Black,
    secondary = Color(0xFF4DD0E1),
    background = Color(0xFF071013),
    surface = Color(0xFF0B1720),
)

@Composable
fun TourGuideTheme(content: @Composable () -> Unit) {
    val colors = if (isSystemInDarkTheme()) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colors,
        typography = Typography(),
        content = content
    )
}

@Composable
fun MainScreen() {
    val configuration = LocalConfiguration.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.secondary
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    tonalElevation = 8.dp,
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(0.92f)
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Place,
                            contentDescription = "Icono de ubicación",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                        )

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Guía: Principales atractivos",
                                style = MaterialTheme.typography.headlineLarge,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "Explora fichas con descripciones, fotos, mapas y horarios. Favoritos y notificaciones.",
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Button(
                            onClick = { /* acción futura */ },
                            modifier = Modifier.semantics { contentDescription = "Botón Explorar" }
                        ) {
                            Text("Explorar")
                        }
                    }
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Texto adaptativo — escala actual: ${configuration.fontScale}",
                    style = MaterialTheme.typography.bodySmall
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Este diseño respeta la escala de fuente del sistema (accesibilidad). Se puede cambiar 'Tamaño de fuente' en ajustes para verificar.",
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 5,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- Carrusel de imágenes de atractivos ---
            Text(
                text = "Destinos destacados",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            val imageUrls = listOf(
                "https://www.machupicchuterra.com/wp-content/uploads/museo-santuarios-andinos-full.jpg",
                "https://www.machupicchuterra.com/wp-content/uploads/museo-santa-catalina-arequipaa-full.jpg",
                "https://www.peru.travel/Contenido/Uploads/Museos%20Arequipa%20Interior%20(Museo%20La%20Recoleta)_637411382567049481.jpg",
                "https://www.vivearequipa.com/wp-content/uploads/2022/06/museo-bcrp-arequipa-1.jpeg"
            )

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(imageUrls) { url ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .width(260.dp)
                            .height(160.dp),
                        elevation = CardDefaults.cardElevation(6.dp)
                    ) {
                        AsyncImage(
                            model = url,
                            contentDescription = "Imagen atractivos turísticos",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- Nuevo formulario: Contacto / Sugerencias ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = "Contacto / Sugerencias",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                var nombre by rememberSaveable { mutableStateOf("") }
                var email by rememberSaveable { mutableStateOf("") }
                var mensaje by rememberSaveable { mutableStateOf("") }

                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Text),
                    colors = TextFieldDefaults.colors()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Correo electrónico") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Email),
                    colors = TextFieldDefaults.colors()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = mensaje,
                    onValueChange = { mensaje = it },
                    label = { Text("Mensaje") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    maxLines = 6,
                    keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Text),
                    colors = TextFieldDefaults.colors()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End)
                ) {
                    OutlinedButton(
                        onClick = {
                            nombre = ""
                            email = ""
                            mensaje = ""
                        },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Borrar")
                    }

                    Button(
                        onClick = {
                            val safeName = if (nombre.isBlank()) "Usuario" else nombre
                            scope.launch {
                                snackbarHostState.showSnackbar("Gracias, $safeName — mensaje enviado")
                            }
                            nombre = ""
                            email = ""
                            mensaje = ""
                        },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Enviar")
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                OutlinedButton(
                    onClick = { /* futura acción */ },
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(48.dp)
                ) {
                    Text("Ver favoritos")
                }
            }

            // --- Sección coherente: marcador de ubicación animado ---
            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Vista de ubicación actual",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            var pulsando by remember { mutableStateOf(false) }

            val circleSize by animateDpAsState(
                targetValue = if (pulsando) 180.dp else 100.dp,
                animationSpec = tween(
                    durationMillis = 600,
                    easing = LinearOutSlowInEasing
                ), label = "circlePulseAnim"
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(circleSize)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Place,
                        contentDescription = "Ubicación actual",
                        tint = Color.White,
                        modifier = Modifier.size(48.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(onClick = { pulsando = !pulsando }) {
                    Text(if (pulsando) "Detener pulso" else "Simular ubicación")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800, name = "Teléfono - normal")
@Composable
fun PreviewPhone() {
    TourGuideTheme { MainScreen() }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800, fontScale = 1.5f, name = "Teléfono - fuente grande")
@Composable
fun PreviewPhoneLargeFont() {
    TourGuideTheme { MainScreen() }
}

@Preview(showBackground = true, widthDp = 1280, heightDp = 800, name = "Tableta - landscape")
@Composable
fun PreviewTabletLandscape() {
    TourGuideTheme { MainScreen() }
}
