package com.example.metricfood

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFF4F7F5)) {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    var currentScreen by remember { mutableStateOf("SPLASH") }
    var usuarioLogueado by remember { mutableStateOf("Usuario") }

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
            usuario = usuarioLogueado,
            onLogout = { currentScreen = "LOGIN" },
            onNavigateToProfile = { currentScreen = "PROFILE" }
        )
        "PROFILE" -> ProfileScreen(
            usuarioActual = usuarioLogueado,
            onBack = { currentScreen = "HOME" },
            onSave = { nuevoNombre ->
                usuarioLogueado = nuevoNombre
                currentScreen = "HOME"
            }
        )
    }
}

// ==========================================
// 1. PANTALLA DE CARGA (SPLASH SCREEN)
// ==========================================
@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(2500)
        onTimeout()
    }

    Box(
        modifier = Modifier.fillMaxSize().background(Color(0xFF2E7D32)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("METRIC FOOD", fontSize = 40.sp, fontWeight = FontWeight.Bold, color = Color.White, letterSpacing = 2.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Tu viaje culinario empieza aquí", fontSize = 16.sp, color = Color(0xFFE8F5E9))
            Spacer(modifier = Modifier.height(48.dp))
            CircularProgressIndicator(color = Color.White, strokeWidth = 4.dp)
        }
    }
}

// ==========================================
// 2. PANTALLA DE INICIO DE SESIÓN (LOGIN)
// ==========================================
@Composable
fun LoginScreen(onNavigateToRegister: () -> Unit, onLoginSuccess: (String) -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier.fillMaxWidth().weight(0.35f).background(Color(0xFF2E7D32)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("METRIC FOOD", fontSize = 36.sp, fontWeight = FontWeight.Bold, color = Color.White, letterSpacing = 2.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Tu viaje culinario empieza aquí", fontSize = 14.sp, color = Color(0xFFE8F5E9))
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth().weight(0.65f).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Text("¡Bienvenido de vuelta!", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20), modifier = Modifier.fillMaxWidth())
            Text("Inicia sesión para continuar explorando locales.", fontSize = 14.sp, color = Color.Gray, modifier = Modifier.fillMaxWidth())

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Correo Electrónico") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF2E7D32))
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF2E7D32))
            )

            Spacer(modifier = Modifier.height(28.dp))

            Button(
                onClick = {
                    if (email.isNotEmpty() && password.isNotEmpty()) onLoginSuccess(email)
                    else Toast.makeText(context, "Por favor, rellena todos los campos", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
            ) {
                Text("Iniciar Sesión", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            TextButton(onClick = onNavigateToRegister) {
                Text("¿No tienes cuenta? Regístrate aquí", color = Color(0xFF2E7D32))
            }
        }
    }
}

// ==========================================
// 3. PANTALLA DE REGISTRO
// ==========================================
@Composable
fun RegisterScreen(onNavigateToLogin: () -> Unit, onRegisterSuccess: () -> Unit) {
    var nombre by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val context = LocalContext.current

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Crear Cuenta", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20), modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(24.dp))
        OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre Completo") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Correo Electrónico") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Contraseña") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), singleLine = true)
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = {
                if (nombre.isNotEmpty() && email.isNotEmpty() && password.isNotEmpty()) {
                    Toast.makeText(context, "¡Registro Exitoso!", Toast.LENGTH_SHORT).show()
                    onRegisterSuccess()
                } else Toast.makeText(context, "Completa todos los campos", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
        ) {
            Text("Registrarse", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(16.dp))
        TextButton(onClick = onNavigateToLogin) {
            Text("¿Ya tienes cuenta? Inicia sesión", color = Color(0xFF2E7D32))
        }
    }
}

// ==========================================
// 4. MENU PRINCIPAL INTERACTIVO (HOME)
// ==========================================
data class LocalSimulado(val nombre: String, val categoria: String, val rating: String, val distancia: String)
data class ResenaSimulada(val local: String, val comentario: String, val nota: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(usuario: String, onLogout: () -> Unit, onNavigateToProfile: () -> Unit) {
    var buscarText by remember { mutableStateOf("") }
    val context = LocalContext.current

    val localesCerca = listOf(
        LocalSimulado("Pizzería Bella Italia", "Italiana", "⭐ 4.8", "A 450m de ti"),
        LocalSimulado("Burger Place", "Comida Rápida", "⭐ 4.5", "A 1.2 km de ti"),
        LocalSimulado("Sabor Peruano", "Restaurante", "⭐ 4.9", "A 1.8 km de ti"),
        LocalSimulado("Café de la Esquina", "Cafetería", "⭐ 4.3", "A 2.1 km de ti")
    )

    val misResenas = listOf(
        ResenaSimulada("Burger Place", "Excelente relación precio/calidad. Las papas fritas crujientes.", "4.5/5"),
        ResenaSimulada("Pizzería Bella Italia", "La masa madre espectacular, la atención un poco lenta.", "4.0/5")
    )

    // LOGICA NUEVA: Filtro interactivo en base a lo que se escribe
    val localesFiltrados = localesCerca.filter {
        it.nombre.contains(buscarText, ignoreCase = true) ||
                it.categoria.contains(buscarText, ignoreCase = true)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("MetricFood", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color.White)
                        Text("Hola, $usuario", fontSize = 14.sp, color = Color(0xFFC8E6C9))
                    }
                },
                actions = {
                    TextButton(onClick = onNavigateToProfile) {
                        Text("👤 Perfil", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    TextButton(onClick = onLogout) {
                        Text("Salir", color = Color.White, fontSize = 15.sp)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF2E7D32))
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(paddingValues).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = buscarText,
                    onValueChange = { buscarText = it },
                    placeholder = { Text("Buscar por nombre o tipo de comida...") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF2E7D32))
                )
            }

            item {
                Text("Locales cerca de ti", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20))
            }

            // Muestra los locales que coincidan con la búsqueda
            if (localesFiltrados.isEmpty()) {
                item {
                    Text("No se encontraron locales que coincidan.", color = Color.Gray, fontSize = 14.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp))
                }
            } else {
                items(localesFiltrados) { local ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(local.nombre, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(local.categoria, fontSize = 12.sp, color = Color.Gray)
                                Text(local.distancia, fontSize = 12.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Medium)
                            }
                            Badge(containerColor = Color(0xFFE8F5E9), contentColor = Color(0xFF2E7D32)) {
                                Text(local.rating, modifier = Modifier.padding(4.dp), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // SECCIÓN DE RESEÑAS
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Tus últimas reseñas", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20))

                    // NUEVO BOTÓN: Añadir Reseña interactivo
                    Button(
                        onClick = { Toast.makeText(context, "Módulo de escritura conectado a Supabase (Modo de pruebas)", Toast.LENGTH_LONG).show() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B5E20)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("✍️ Añadir Reseña", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            items(misResenas) { resena ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(resena.local, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF1B5E20))
                            Text("Tu nota: ${resena.nota}", fontWeight = FontWeight.Medium, fontSize = 13.sp, color = Color(0xFF2E7D32))
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "\"${resena.comentario}\"", fontSize = 13.sp, color = Color.DarkGray)
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

// ==========================================
// 5. PANTALLA DE PERFIL (PERSONALIZACIÓN)
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(usuarioActual: String, onBack: () -> Unit, onSave: (String) -> Unit) {
    var nombre by remember { mutableStateOf(usuarioActual) }
    var bio by remember { mutableStateOf("Amante de la buena mesa en Santiago.") }
    var dieta by remember { mutableStateOf("Normal") }
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi Perfil", color = Color.White) },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("⬅️ Volver", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF2E7D32))
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(100.dp).clip(CircleShape).background(Color(0xFFC8E6C9)).border(2.dp, Color(0xFF2E7D32), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(nombre.take(1), fontSize = 40.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20))
            }

            TextButton(onClick = { Toast.makeText(context, "Función de cámara en desarrollo", Toast.LENGTH_SHORT).show() }) {
                Text("Cambiar foto", color = Color(0xFF2E7D32))
            }

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre de usuario") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it },
                label = { Text("Biografía") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text("Preferencia alimentaria:", modifier = Modifier.fillMaxWidth(), fontWeight = FontWeight.Bold)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                listOf("Vegano", "Celiaco", "Normal").forEach { opcion ->
                    FilterChip(
                        selected = dieta == opcion,
                        onClick = { dieta = opcion },
                        label = { Text(opcion) }
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    Toast.makeText(context, "Perfil actualizado", Toast.LENGTH_SHORT).show()
                    onSave(nombre)
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
            ) {
                Text("Guardar Cambios", fontWeight = FontWeight.Bold)
            }
        }
    }
}