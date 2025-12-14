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
import androidx.compose.foundation.lazy.LazyColumn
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
import android.content.Intent
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.work.WorkInfo
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myapplication001.data.FavoritePlace
import com.example.myapplication001.inventory.FavoritesViewModel
import com.example.myapplication001.inventory.FavoritesViewModelFactory
import com.example.myapplication001.service.TourTimerService
import com.example.myapplication001.ui.AppTheme
import com.example.myapplication001.ui.SettingsDataStore
import com.example.myapplication001.ui.ThemeViewModel
import com.example.myapplication001.ui.TravelWorkViewModel
import com.example.myapplication001.ui.TravelWorkViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val settingsDataStore = SettingsDataStore(LocalContext.current)
            val themeViewModel: ThemeViewModel = viewModel(factory = ThemeViewModelFactory(settingsDataStore))
            val themeState by themeViewModel.themeState.collectAsState()
            
            val travelWorkViewModel: TravelWorkViewModel = viewModel(
                factory = TravelWorkViewModelFactory(
                    (LocalContext.current.applicationContext as TourGuideApplication).workRepository
                )
            )

            TourGuideTheme(themeState.theme) {
                val navController = rememberNavController()
                NavHost(navController = navController, startDestination = "main") {
                    composable("main") {
                        MainScreen(
                            themeViewModel = themeViewModel, 
                            travelWorkViewModel = travelWorkViewModel,
                            navController = navController
                        )
                    }
                    composable("favorites") {
                        FavoritesScreen()
                    }
                }
            }
        }
    }
}

@Composable
fun ThemeSettings(viewModel: ThemeViewModel) {
    val themeState by viewModel.themeState.collectAsState()

    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = "Theme", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(
                selected = themeState.theme == AppTheme.LIGHT,
                onClick = { viewModel.onThemeChange(AppTheme.LIGHT) }
            )
            Text(text = "Light")
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(
                selected = themeState.theme == AppTheme.DARK,
                onClick = { viewModel.onThemeChange(AppTheme.DARK) }
            )
            Text(text = "Dark")
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(
                selected = themeState.theme == AppTheme.SYSTEM,
                onClick = { viewModel.onThemeChange(AppTheme.SYSTEM) }
            )
            Text(text = "System")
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
fun TourGuideTheme(theme: AppTheme, content: @Composable () -> Unit) {
    val colors = when (theme) {
        AppTheme.LIGHT -> LightColors
        AppTheme.DARK -> DarkColors
        AppTheme.SYSTEM -> if (isSystemInDarkTheme()) DarkColors else LightColors
    }
    MaterialTheme(
        colorScheme = colors,
        typography = Typography(),
        content = content
    )
}

@Composable
fun TourTimerControl() {
    val context = LocalContext.current
    var isTimerRunning by rememberSaveable { mutableStateOf(false) }
    
    // Permission request logic for Android 13+ Notification permission
    // For simplicity in this lab, we assume permissions are handled or user grants them manually if needed,
    // but ideally we should use rememberLauncherForActivityResult.
    // Given the constraints and context, we will focus on the service interaction.
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Seguimiento de Recorrido",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (isTimerRunning) "Estado: En curso (Ver notificaciones)" else "Estado: Inactivo",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        val intent = Intent(context, TourTimerService::class.java).apply {
                            action = TourTimerService.ACTION_START
                        }
                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                            context.startForegroundService(intent)
                        } else {
                            context.startService(intent)
                        }
                        isTimerRunning = true
                    },
                    enabled = !isTimerRunning
                ) {
                    Text("Iniciar")
                }
                OutlinedButton(
                    onClick = {
                        val intent = Intent(context, TourTimerService::class.java).apply {
                            action = TourTimerService.ACTION_STOP
                        }
                        context.startService(intent)
                        isTimerRunning = false
                    },
                    enabled = isTimerRunning
                ) {
                    Text("Detener")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    themeViewModel: ThemeViewModel,
    travelWorkViewModel: TravelWorkViewModel?, // Made nullable
    navController: NavController
) {
    val configuration = LocalConfiguration.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState()
    var showBottomSheet by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tour Guide") },
                actions = {
                    IconButton(onClick = { showBottomSheet = true }) {
                        Icon(Icons.Default.Settings, contentDescription = "Theme Settings")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            // --- Cabecera: Box + Surface + Row ---
            item {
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
                                onClick = { navController.navigate("favorites") },
                                modifier = Modifier.semantics { contentDescription = "Botón Explorar" }
                            ) {
                                Text("Agregar favoritos")
                            }
                        }
                    }
                }
            }

            // --- Texto adaptativo ---
            item {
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
            }

            // --- Carrusel de imágenes ---
            item {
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
            }

            // --- Control de Notificaciones (Worker) ---
            item {
                travelWorkViewModel?.let {
                    TravelTipsControl(viewModel = it)
                }
            }

            // --- Temporizador Persistente (Service) ---
            item {
                TourTimerControl()
            }

            // --- Lista dinámica de atractivos ---
            item {
                Text(
                    text = "Atractivos turísticos - Lista dinámica",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            val atractivos = List(20) { index ->
                mapOf(
                    "titulo" to "Atractivo #${index + 1}",
                    "descripcion" to "Descripción del atractivo #${index + 1}",
                    "imagen" to "https://www.peru.travel/Contenido/Uploads/Museos%20Arequipa%20Interior%20(Museo%20La%20Recoleta)_637411382567049481.jpg",
                    "ubicacion" to "Ubicación #${index + 1}"
                )
            }

            item {
                LazyColumn(
                    modifier = Modifier
                        .height(600.dp)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(atractivos) { item ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .padding(horizontal = 16.dp),
                            elevation = CardDefaults.cardElevation(6.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AsyncImage(
                                    model = item["imagen"],
                                    contentDescription = "Imagen del atractivo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(140.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = item["titulo"] ?: "",
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = item["descripcion"] ?: "",
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = item["ubicacion"] ?: "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    Button(
                                        onClick = { /* acción futura */ },
                                        modifier = Modifier.height(36.dp)
                                    ) {
                                        Text("Ver detalle")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // --- Formulario de contacto y botones ---
            item {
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
                        ) { Text("Borrar") }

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
                        ) { Text("Enviar") }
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
            }

            // --- Marcador de ubicación animado ---
            item {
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
        if (showBottomSheet) {
            ModalBottomSheet(
                onDismissRequest = { showBottomSheet = false },
                sheetState = sheetState
            ) {
                ThemeSettings(themeViewModel)
            }
        }
    }
}

@Composable
fun TravelTipsControl(viewModel: TravelWorkViewModel) {
    val workInfo by viewModel.workInfo.collectAsState()
    val isWorkActive = workInfo?.state == WorkInfo.State.ENQUEUED || workInfo?.state == WorkInfo.State.RUNNING

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Consejos Diarios",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (isWorkActive) "Estado: Activo (Recibirás consejos periódicamente)" else "Estado: Inactivo",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { viewModel.scheduleWork() },
                    enabled = !isWorkActive
                ) {
                    Text("Activar")
                }
                OutlinedButton(
                    onClick = { viewModel.cancelWork() },
                    enabled = isWorkActive
                ) {
                    Text("Desactivar")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    viewModel: FavoritesViewModel = viewModel(
        factory = FavoritesViewModelFactory(
            (androidx.compose.ui.platform.LocalContext.current.applicationContext as TourGuideApplication).repository
        )
    )
) {
    val uiState by viewModel.favoritesUiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Lugares Favoritos") }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            item {
                AddFavoritePlaceForm(onFavoritePlaceAdded = { viewModel.addFavoritePlace(it) })
            }
            items(uiState.favoritePlaceList) { favoritePlace ->
                FavoritePlaceItem(favoritePlace = favoritePlace)
            }
        }
    }
}

@Composable
fun AddFavoritePlaceForm(onFavoritePlaceAdded: (FavoritePlace) -> Unit) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }

    Column(modifier = Modifier.padding(16.dp)) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nombre") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Descripción") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = imageUrl,
            onValueChange = { imageUrl = it },
            label = { Text("URL de la imagen") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = location,
            onValueChange = { location = it },
            label = { Text("Ubicación") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = {
                if (name.isNotBlank() && description.isNotBlank()) {
                    onFavoritePlaceAdded(FavoritePlace(name = name, description = description, imageUrl = imageUrl, location = location))
                    name = ""
                    description = ""
                    imageUrl = ""
                    location = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Agregar Lugar Favorito")
        }
    }
}

@Composable
fun FavoritePlaceItem(favoritePlace: FavoritePlace) {
    Card(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = favoritePlace.imageUrl,
                contentDescription = "Imagen del lugar favorito",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(12.dp))
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = favoritePlace.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = favoritePlace.description,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = favoritePlace.location,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800, name = "Teléfono - normal")
@Composable
fun PreviewPhone() {
    val context = LocalContext.current
    val settingsDataStore = SettingsDataStore(context)
    val themeViewModel: ThemeViewModel = viewModel(factory = ThemeViewModelFactory(settingsDataStore))
    val navController = rememberNavController()
    TourGuideTheme(AppTheme.LIGHT) {
        // For preview, we pass null as TravelWorkViewModel is not fully supported in preview without mocking.
        MainScreen(themeViewModel, null, navController)
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800, fontScale = 1.5f, name = "Teléfono - fuente grande")
@Composable
fun PreviewPhoneLargeFont() {
    val context = LocalContext.current
    val settingsDataStore = SettingsDataStore(context)
    val themeViewModel: ThemeViewModel = viewModel(factory = ThemeViewModelFactory(settingsDataStore))
    val navController = rememberNavController()
    TourGuideTheme(AppTheme.LIGHT) {
        MainScreen(themeViewModel, null, navController)
    }
}

@Preview(showBackground = true, widthDp = 1280, heightDp = 800, name = "Tableta - landscape")
@Composable
fun PreviewTabletLandscape() {
    val context = LocalContext.current
    val settingsDataStore = SettingsDataStore(context)
    val themeViewModel: ThemeViewModel = viewModel(factory = ThemeViewModelFactory(settingsDataStore))
    val navController = rememberNavController()
    TourGuideTheme(AppTheme.LIGHT) {
        MainScreen(themeViewModel, null, navController)
    }
}
