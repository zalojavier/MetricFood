package com.example.metricfood

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.osmdroid.config.Configuration
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

// IMPORTACIONES REALES DE SUPABASE
import com.example.metricfood.data.SupabaseConfig
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.gotrue.providers.builtin.Email

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Configuration.getInstance().load(applicationContext, getSharedPreferences("osmdroid", Context.MODE_PRIVATE))
        setContent {
            Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFF4F7F5)) {
                AppNavigation()
            }
        }
    }
}

// Modelos de datos
data class ResenaSimulada(val local: String, val comentario: String, val nota: String)
data class LocalMapa(val nombre: String, val categoria: String, val ubicacion: GeoPoint)

@Composable
fun AppNavigation() {
    var currentScreen by remember { mutableStateOf("SPLASH") }
    var usuarioLogueado by remember { mutableStateOf("Usuario") }

    var biografia by remember { mutableStateOf("Amante de la buena mesa en la región.") }
    var dietaSelected by remember { mutableStateOf("Normal") }
    var alergiaLactosa by remember { mutableStateOf(false) }
    var alergiaFrutosSecos by remember { mutableStateOf(false) }
    var presupuestoSelected by remember { mutableStateOf("$$") }
    var nivelCritico by remember { mutableStateOf("🏅 Crítico Sibarita (Nivel 3)") }
    var localPreseleccionado by remember { mutableStateOf("") }

    var misResenas by remember {
        mutableStateOf(listOf(
            ResenaSimulada("Burger Place", "Excelente servicio y acústica controlada. Las mesas siempre están impecables y la atención es bastante rápida. Sin duda volvería a venir.", "4.5"),
            ResenaSimulada("Pizzería Bella Italia", "Espectacular higiene en las mesas. La masa de las pizzas es a la piedra, muy bien lograda y con ingredientes frescos. El ambiente es un poco ruidoso, pero vale la pena.", "4.0")
        ))
    }

    when (currentScreen) {
        "SPLASH" -> SplashScreen(onTimeout = { currentScreen = "LOGIN" })
        "LOGIN" -> LoginScreen(
            onNavigateToRegister = { currentScreen = "REGISTER" },
            onLoginSuccess = { email ->
                usuarioLogueado = email.split("@")[0].replaceFirstChar { it.uppercase() }
                currentScreen = "HOME"
            }
        )
        "REGISTER" -> RegisterScreen(
            onNavigateToLogin = { currentScreen = "LOGIN" },
            onRegisterSuccess = { currentScreen = "LOGIN" }
        )
        "HOME" -> HomeScreen(
            usuario = usuarioLogueado, nivelCritico = nivelCritico, listaResenas = misResenas,
            onLogout = { currentScreen = "LOGIN" }, onNavigateToProfile = { currentScreen = "PROFILE" },
            onNavigateToReview = { nombreLocalSeleccionado -> localPreseleccionado = nombreLocalSeleccionado ?: ""; currentScreen = "REVIEW" }
        )
        "PROFILE" -> ProfileScreen(
            usuarioActual = usuarioLogueado, bioActual = biografia, dietaActual = dietaSelected,
            lactosaActual = alergiaLactosa, frutosSecosActual = alergiaFrutosSecos, presupuestoActual = presupuestoSelected,
            nivelCritico = nivelCritico, listaResenas = misResenas, onBack = { currentScreen = "HOME" },
            onSave = { nuevoNombre, nuevaBio, nuevaDieta, nuevoLactosa, nuevoFrutos, nuevoPresupuesto ->
                usuarioLogueado = nuevoNombre; biografia = nuevaBio; dietaSelected = nuevaDieta
                alergiaLactosa = nuevoLactosa; alergiaFrutosSecos = nuevoFrutos; presupuestoSelected = nuevoPresupuesto
                currentScreen = "HOME"
            }
        )
        "REVIEW" -> ReviewScreen(
            localInicial = localPreseleccionado, onBack = { currentScreen = "HOME" },
            onSaveReview = { nuevaResena -> misResenas = listOf(nuevaResena) + misResenas; currentScreen = "HOME" }
        )
    }
}

@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    LaunchedEffect(Unit) { delay(1500); onTimeout() }
    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF2E7D32)), contentAlignment = Alignment.Center) { Text("METRIC FOOD", fontSize = 40.sp, fontWeight = FontWeight.Bold, color = Color.White) }
}

@Composable
fun LoginScreen(onNavigateToRegister: () -> Unit, onLoginSuccess: (String) -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
        Text("MetricFood", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20)); Spacer(modifier = Modifier.height(32.dp))
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth()); Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Clave") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth()); Spacer(modifier = Modifier.height(32.dp))
        Button(onClick = { if(email.isNotEmpty()) onLoginSuccess(email) }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))) { Text("Entrar") }
        TextButton(onClick = onNavigateToRegister, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Crear cuenta", color = Color(0xFF2E7D32)) }
    }
}

// ==========================================
// PANTALLA DE REGISTRO CONECTADA A SUPABASE
// ==========================================
@Composable
fun RegisterScreen(onNavigateToLogin: () -> Unit, onRegisterSuccess: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
        Text("Registro en BD", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20))
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Tu Email Real") }, modifier = Modifier.fillMaxWidth(), enabled = !isLoading)
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Clave (Mínimo 6 caracteres)") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), enabled = !isLoading)
        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                if (email.isNotEmpty() && password.length >= 6) {
                    isLoading = true
                    coroutineScope.launch {
                        try {
                            // MAGIA: Llamada real a la API de Supabase para registrar el usuario
                            SupabaseConfig.client.auth.signUpWith(Email) {
                                this.email = email
                                this.password = password
                            }

                            Toast.makeText(context, "¡Usuario registrado en Supabase!", Toast.LENGTH_LONG).show()
                            onRegisterSuccess()

                        } catch (e: Exception) {
                            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                        } finally {
                            isLoading = false
                        }
                    }
                } else {
                    Toast.makeText(context, "Usa un correo válido y clave de 6 caracteres", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
            enabled = !isLoading
        ) {
            Text(if (isLoading) "Conectando a Supabase..." else "Crear Cuenta Real", fontWeight = FontWeight.Bold)
        }

        TextButton(onClick = onNavigateToLogin, modifier = Modifier.align(Alignment.CenterHorizontally), enabled = !isLoading) { Text("Volver al Login", color = Color(0xFF2E7D32)) }
    }
}

// ==========================================
// HOME, REVIEW Y PROFILE
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(usuario: String, nivelCritico: String, listaResenas: List<ResenaSimulada>, onLogout: () -> Unit, onNavigateToProfile: () -> Unit, onNavigateToReview: (String?) -> Unit) {
    val context = LocalContext.current
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    var coordenadasActuales by remember { mutableStateOf(GeoPoint(-33.0456, -71.6130)) }
    var textoUbicacion by remember { mutableStateOf("📍 Buscando señal GPS...") }
    var tienePermiso by remember { mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) }
    var searchQuery by remember { mutableStateOf("") }
    var isSearching by remember { mutableStateOf(false) }
    var mostrarBottomSheet by remember { mutableStateOf(false) }
    var localEnBottomSheet by remember { mutableStateOf<LocalMapa?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)

    val localesEnMapa = listOf(
        LocalMapa("Under Pizza", "Pizzería Americana", GeoPoint(-33.0458, -71.6156)),
        LocalMapa("Café del Poeta", "Cafetería de Especialidad", GeoPoint(-33.0465, -71.6130)),
        LocalMapa("Burger Place", "Comida Rápida", GeoPoint(-33.0440, -71.6160))
    )

    val requestPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted -> tienePermiso = isGranted }

    LaunchedEffect(tienePermiso) {
        if (!tienePermiso) requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        else {
            try { fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null).addOnSuccessListener { location -> if (location != null) { coordenadasActuales = GeoPoint(location.latitude, location.longitude); textoUbicacion = "📍 Ubicación: ${"%.4f".format(location.latitude)}, ${"%.4f".format(location.longitude)}" } } } catch (e: SecurityException) { e.printStackTrace() }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Column { Text(textoUbicacion, fontSize = 13.sp, color = Color.White); Text(nivelCritico, fontSize = 11.sp, color = Color(0xFFC8E6C9), fontWeight = FontWeight.Bold) } },
                actions = {
                    IconButton(onClick = onNavigateToProfile) { Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) { Text(text = usuario.take(1).uppercase(), color = Color(0xFF1B5E20), fontWeight = FontWeight.ExtraBold, fontSize = 16.sp) } }
                    TextButton(onClick = onLogout) { Text("Salir", color = Color.White) }
                }, colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF2E7D32))
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            Text(text = "Hola, $usuario 👋", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1B5E20), modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 8.dp))
            OutlinedTextField(value = searchQuery, onValueChange = { searchQuery = it; isSearching = it.isNotEmpty() }, placeholder = { Text("🔍 Buscar local (ej: Under Pizza)") }, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), singleLine = true, shape = RoundedCornerShape(12.dp), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF2E7D32), unfocusedBorderColor = Color.Gray))
            Spacer(modifier = Modifier.height(12.dp))

            if (isSearching) {
                val filtrados = localesEnMapa.filter { it.nombre.contains(searchQuery, ignoreCase = true) }
                if (filtrados.isNotEmpty()) {
                    LazyColumn(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).background(Color.White, RoundedCornerShape(8.dp)).border(1.dp, Color.LightGray, RoundedCornerShape(8.dp)).heightIn(max = 150.dp)) {
                        items(filtrados) { local ->
                            Text(text = "${local.nombre} - ${local.categoria}", modifier = Modifier.fillMaxWidth().clickable { coordenadasActuales = local.ubicacion; searchQuery = ""; isSearching = false; localEnBottomSheet = local; mostrarBottomSheet = true }.padding(16.dp), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20))
                            HorizontalDivider()
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            Box(modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 16.dp).clip(RoundedCornerShape(16.dp)).border(1.dp, Color.LightGray, RoundedCornerShape(16.dp))) {
                AndroidView(
                    factory = { ctx -> MapView(ctx).apply { setMultiTouchControls(true); controller.setZoom(18.0) } },
                    update = { mapView ->
                        mapView.controller.animateTo(coordenadasActuales); mapView.overlays.clear()
                        localesEnMapa.forEach { local ->
                            val pinLocal = Marker(mapView).apply { position = local.ubicacion; setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM); title = local.nombre; snippet = "Ver detalles"; setOnMarkerClickListener { _, _ -> localEnBottomSheet = local; mostrarBottomSheet = true; true } }
                            mapView.overlays.add(pinLocal)
                        }
                        val pinUsuario = Marker(mapView).apply { position = coordenadasActuales; setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM); title = "Estás aquí" }
                        mapView.overlays.add(pinUsuario)
                        mapView.invalidate()
                    }, modifier = Modifier.fillMaxSize()
                )
            }

            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Text("MIS AUDITORÍAS RECIENTES", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = Color.Black); Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(modifier = Modifier.fillMaxWidth().height(130.dp)) {
                    items(listaResenas) { resena ->
                        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = androidx.compose.foundation.BorderStroke(1.dp, Color.Black)) {
                            Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(modifier = Modifier.weight(1f)) { Text(resena.local, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF1B5E20)); Spacer(modifier = Modifier.height(4.dp)); Text(resena.comentario, fontSize = 13.sp, color = Color.DarkGray, maxLines = 2) }
                                Text("★ ${resena.nota}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF2E7D32))
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(onClick = { onNavigateToReview(null) }, modifier = Modifier.fillMaxWidth().height(55.dp).border(2.dp, Color.Black, RoundedCornerShape(8.dp)), colors = ButtonDefaults.buttonColors(containerColor = Color.White), shape = RoundedCornerShape(8.dp)) { Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("Auditar Nuevo Local", color = Color.Black, fontSize = 16.sp, fontWeight = FontWeight.Bold); Text("+", color = Color(0xFF2E7D32), fontSize = 26.sp, fontWeight = FontWeight.Bold) } }
            }
        }

        if (mostrarBottomSheet && localEnBottomSheet != null) {
            ModalBottomSheet(onDismissRequest = { mostrarBottomSheet = false }, sheetState = sheetState, containerColor = Color.White) {
                Column(modifier = Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, bottom = 40.dp, top = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(modifier = Modifier.size(60.dp).clip(CircleShape).background(Color(0xFFE8F5E9)), contentAlignment = Alignment.Center) { Text("🍽️", fontSize = 30.sp) }
                    Spacer(modifier = Modifier.height(16.dp)); Text(localEnBottomSheet!!.nombre, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1B5E20)); Text(localEnBottomSheet!!.categoria, fontSize = 16.sp, color = Color.Gray); Spacer(modifier = Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) { Text("★ 4.2", fontWeight = FontWeight.Bold, fontSize = 20.sp); Text("Promedio", fontSize = 12.sp, color = Color.Gray) }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) { Text("128", fontWeight = FontWeight.Bold, fontSize = 20.sp); Text("Auditorías", fontSize = 12.sp, color = Color.Gray) }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) { Text("Apto", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color(0xFF2E7D32)); Text("Higiene", fontSize = 12.sp, color = Color.Gray) }
                    }
                    Spacer(modifier = Modifier.height(24.dp)); Button(onClick = { mostrarBottomSheet = false; onNavigateToReview(localEnBottomSheet!!.nombre) }, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B5E20))) { Text("Escribir Reseña Técnica", fontWeight = FontWeight.Bold, fontSize = 16.sp) }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewScreen(localInicial: String, onBack: () -> Unit, onSaveReview: (ResenaSimulada) -> Unit) {
    var nombreLocal by remember { mutableStateOf(localInicial) }
    var comentario by remember { mutableStateOf("") }
    var higiene by remember { mutableStateOf(0f) }; var servicio by remember { mutableStateOf(0f) }; var ambiente by remember { mutableStateOf(0f) }; var producto by remember { mutableStateOf(0f) }
    var fotografiaEvidencia by remember { mutableStateOf<Bitmap?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap -> fotografiaEvidencia = bitmap }
    val promedio = if (higiene > 0f || servicio > 0f || ambiente > 0f || producto > 0f) { (higiene + servicio + ambiente + producto) / 4.0f } else 0.0f
    val cantidadPalabras = if (comentario.trim().isEmpty()) 0 else comentario.trim().split("\\s+".toRegex()).size
    val context = LocalContext.current; val scrollState = rememberScrollState()

    Scaffold(topBar = { TopAppBar(title = { Text("Auditoría Gastronómica", color = Color.White, fontSize = 18.sp) }, navigationIcon = { TextButton(onClick = onBack) { Text("⬅️", color = Color.White, fontWeight = FontWeight.Bold) } }, colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF2E7D32))) }) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(24.dp).verticalScroll(scrollState), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            OutlinedTextField(value = nombreLocal, onValueChange = { nombreLocal = it }, label = { Text("Nombre del Establecimiento") }, modifier = Modifier.fillMaxWidth(), singleLine = true); HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            Text("Evaluación por Atributos", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1B5E20))
            RatingBarRow("Higiene y Limpieza", higiene) { higiene = it }; RatingBarRow("Calidad del Servicio", servicio) { servicio = it }; RatingBarRow("Ambiente y Acústica", ambiente) { ambiente = it }; RatingBarRow("Producto (Comida/Bebida)", producto) { producto = it }
            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)), border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2E7D32))) { Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("Promedio Final:", fontWeight = FontWeight.Bold, fontSize = 18.sp); Text(String.format("%.1f", promedio).replace(",", "."), fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, color = Color(0xFF1B5E20)) } }
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(value = comentario, onValueChange = { comentario = it }, label = { Text("Detalles técnicos de la visita (Mín. 30 palabras)") }, modifier = Modifier.fillMaxWidth().height(120.dp), maxLines = 5)
                Text(text = "$cantidadPalabras / 30 palabras", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (cantidadPalabras >= 30) Color(0xFF2E7D32) else Color.Red, modifier = Modifier.fillMaxWidth().padding(top = 4.dp, end = 4.dp), textAlign = TextAlign.End)
            }
            Text("Evidencia Física (Opcional)", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1B5E20))
            if (fotografiaEvidencia != null) { Image(bitmap = fotografiaEvidencia!!.asImageBitmap(), contentDescription = "Evidencia fotográfica", modifier = Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(12.dp)).border(2.dp, Color.LightGray, RoundedCornerShape(12.dp)), contentScale = ContentScale.Crop); TextButton(onClick = { cameraLauncher.launch(null) }, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Tomar otra fotografía", color = Color(0xFF2E7D32)) } } else { OutlinedButton(onClick = { cameraLauncher.launch(null) }, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(12.dp)) { Text("📷 Adjuntar Fotografía del Plato/Local", color = Color.DarkGray, fontWeight = FontWeight.Bold) } }
            Spacer(modifier = Modifier.height(8.dp)); Button(onClick = { if (nombreLocal.isNotEmpty() && promedio > 0 && cantidadPalabras >= 30) { Toast.makeText(context, "Auditoría publicada exitosamente", Toast.LENGTH_SHORT).show(); onSaveReview(ResenaSimulada(nombreLocal, comentario, String.format("%.1f", promedio).replace(",", "."))) } else if (cantidadPalabras < 30) { Toast.makeText(context, "Te faltan ${30 - cantidadPalabras} palabras para poder publicar", Toast.LENGTH_LONG).show() } else { Toast.makeText(context, "Completa el nombre y evalúa al menos un atributo", Toast.LENGTH_SHORT).show() } }, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))) { Text("Publicar Auditoría", fontWeight = FontWeight.Bold, fontSize = 16.sp) }
        }
    }
}

@Composable
fun RatingBarRow(categoria: String, rating: Float, onRatingChanged: (Float) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(categoria, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF333333))
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            for (i in 1..5) {
                val isFull = rating >= i; val isHalf = rating >= (i - 0.5f) && rating < i
                Box(modifier = Modifier.pointerInput(Unit) { detectTapGestures { offset -> val isLeftHalf = offset.x < size.width / 2; onRatingChanged(if (isLeftHalf) i - 0.5f else i.toFloat()) } }) {
                    Text("★", fontSize = 28.sp, color = Color(0xFFD1D5DB))
                    if (isFull || isHalf) { Text(text = "★", fontSize = 28.sp, color = Color(0xFFFFC107), modifier = Modifier.drawWithContent { if (isHalf) { clipRect(right = size.width / 2f) { this@drawWithContent.drawContent() } } else { this@drawWithContent.drawContent() } }) }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(usuarioActual: String, bioActual: String, dietaActual: String, lactosaActual: Boolean, frutosSecosActual: Boolean, presupuestoActual: String, nivelCritico: String, listaResenas: List<ResenaSimulada>, onBack: () -> Unit, onSave: (String, String, String, Boolean, Boolean, String) -> Unit) {
    var nombre by remember { mutableStateOf(usuarioActual) }; var bio by remember { mutableStateOf(bioActual) }; var dieta by remember { mutableStateOf(dietaActual) }; var sinLactosa by remember { mutableStateOf(lactosaActual) }; var sinFrutosSecos by remember { mutableStateOf(frutosSecosActual) }; var presupuesto by remember { mutableStateOf(presupuestoActual) }; val context = LocalContext.current; val scrollState = rememberScrollState()
    Scaffold(topBar = { TopAppBar(title = { Text("Personalizar Cuenta", color = Color.White, fontSize = 18.sp) }, navigationIcon = { TextButton(onClick = onBack) { Text("⬅️", color = Color.White, fontWeight = FontWeight.Bold) } }, colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF2E7D32))) }) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(24.dp).verticalScroll(scrollState), verticalArrangement = Arrangement.spacedBy(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(modifier = Modifier.size(90.dp).clip(CircleShape).background(Color(0xFFC8E6C9)).border(2.dp, Color(0xFF2E7D32), CircleShape), contentAlignment = Alignment.Center) { Text(nombre.take(1), fontSize = 36.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20)) }
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))) { Text(nivelCritico, modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20)) }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) { Column(horizontalAlignment = Alignment.CenterHorizontally) { Text("${listaResenas.size}", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF2E7D32)); Text("Reseñas", fontSize = 12.sp, color = Color.Gray) }; Column(horizontalAlignment = Alignment.CenterHorizontally) { Text("8.9", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF2E7D32)); Text("Reputación", fontSize = 12.sp, color = Color.Gray) } }
            OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre de Auditor") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Biografía / Presentación") }, modifier = Modifier.fillMaxWidth(), maxLines = 2); HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            Column(modifier = Modifier.fillMaxWidth()) { Text("Preferencia Dietética:", fontWeight = FontWeight.Bold, fontSize = 14.sp); Spacer(modifier = Modifier.height(8.dp)); Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf("Normal", "Vegano", "Celíaco").forEach { opcion -> FilterChip(selected = dieta == opcion, onClick = { dieta = opcion }, label = { Text(opcion) }) } } }
            Column(modifier = Modifier.fillMaxWidth()) { Text("Alertas de Salud / Alergias:", fontWeight = FontWeight.Bold, fontSize = 14.sp); Spacer(modifier = Modifier.height(4.dp)); Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("Excluir Lactosa (Intolerancia)", fontSize = 13.sp); Switch(checked = sinLactosa, onCheckedChange = { sinLactosa = it }) }; Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("Excluir Frutos Secos (Alergia)", fontSize = 13.sp); Switch(checked = sinFrutosSecos, onCheckedChange = { sinFrutosSecos = it }) } }
            Column(modifier = Modifier.fillMaxWidth()) { Text("Preferencia de Presupuesto:", fontWeight = FontWeight.Bold, fontSize = 14.sp); Spacer(modifier = Modifier.height(8.dp)); Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) { listOf("$", "$$", "$$$").forEach { precio -> Button(onClick = { presupuesto = precio }, colors = ButtonDefaults.buttonColors(containerColor = if (presupuesto == precio) Color(0xFF2E7D32) else Color.LightGray), shape = RoundedCornerShape(16.dp), modifier = Modifier.width(80.dp)) { Text(precio, fontWeight = FontWeight.Bold) } } } }
            Spacer(modifier = Modifier.height(16.dp)); Button(onClick = { Toast.makeText(context, "Perfil guardado localmente", Toast.LENGTH_SHORT).show(); onSave(nombre, bio, dieta, sinLactosa, sinFrutosSecos, presupuesto) }, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))) { Text("Guardar Cambios", fontWeight = FontWeight.Bold, fontSize = 16.sp) }
            Spacer(modifier = Modifier.height(24.dp)); HorizontalDivider(); Spacer(modifier = Modifier.height(8.dp)); Text("Historial de Auditorías", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF1B5E20), modifier = Modifier.align(Alignment.Start))
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) { if (listaResenas.isEmpty()) { Text("Aún no has escrito reseñas.", color = Color.Gray, fontSize = 14.sp) } else { listaResenas.forEach { resena -> Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), border = androidx.compose.foundation.BorderStroke(1.dp, Color.Black)) { Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) { Column(modifier = Modifier.weight(1f)) { Text(resena.local, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF1B5E20)); Spacer(modifier = Modifier.height(4.dp)); Text(resena.comentario, fontSize = 13.sp, color = Color.DarkGray) }; Text("★ ${resena.nota}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF2E7D32)) } } } } }
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}