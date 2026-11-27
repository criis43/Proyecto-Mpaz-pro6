package com.example.mpazpro.ui.pantallas

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.mpazpro.network.ContenidoDto
import com.example.mpazpro.network.ResultadoDto
import com.example.mpazpro.network.SupabaseRepository
import com.example.mpazpro.network.UsuarioDto
import com.example.mpazpro.ui.componentes.LogoMpaz
import kotlinx.coroutines.launch

@Composable
fun PantallaEstudiante(
    usuario: UsuarioDto? = null,
    onVolver: () -> Unit = {}
) {
    val repo = remember { SupabaseRepository() }
    val scope = rememberCoroutineScope()
    val correoActual = usuario?.correo ?: "estudiante@mpaz.cl"

    var actividadesAprobadas by remember { mutableStateOf<List<ContenidoDto>>(emptyList()) }
    var misResultados by remember { mutableStateOf<List<ResultadoDto>>(emptyList()) }
    var cargando by remember { mutableStateOf(true) }

    // Estado del modal para responder actividad
    var actividadSeleccionada by remember { mutableStateOf<ContenidoDto?>(null) }
    var opcionElegida by remember { mutableStateOf("A") }
    var enviandoRespuesta by remember { mutableStateOf(false) }
    var mensajeResultado by remember { mutableStateOf<String?>(null) }

    fun recargarTodo() {
        scope.launch {
            cargando = true
            repo.obtenerContenidosAprobados().onSuccess { actividadesAprobadas = it }
            repo.obtenerTodosResultados().onSuccess { lista ->
                misResultados = lista.filter { it.correoEstudiante.equals(correoActual, ignoreCase = true) }
            }
            cargando = false
        }
    }

    LaunchedEffect(Unit) {
        recargarTodo()
    }

    val totalActividades = actividadesAprobadas.size
    val totalAprobadasPorEstudiante = actividadesAprobadas.count { act ->
        misResultados.any { it.contenidoId == act.id && it.aprobado }
    }
    val progresoGeneral = if (totalActividades > 0) {
        totalAprobadasPorEstudiante.toFloat() / totalActividades.toFloat()
    } else 0f

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFAFAFA))
    ) {
        BarraLateralEstudiante(onVolver = onVolver)

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "MI APRENDIZAJE", color = Color(0xFF4C63E6), fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "¡Hola, ${usuario?.nombre ?: "Estudiante"}!", color = Color(0xFF0F172A), fontSize = 26.sp, fontWeight = FontWeight.Bold)
                }
                IconButton(onClick = { recargarTodo() }) {
                    Icon(Icons.Default.Refresh, contentDescription = "Actualizar", tint = Color(0xFF4C63E6))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Barra de progreso general en tiempo real
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                color = Color.White
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Avance general", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                        Text("${(progresoGeneral * 100).toInt()}%", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4C63E6))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { progresoGeneral },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                        color = Color(0xFF4C63E6),
                        trackColor = Color(0xFFF1F5F9)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "$totalAprobadasPorEstudiante de $totalActividades actividades aprobadas",
                        fontSize = 12.sp,
                        color = Color(0xFF64748B)
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(text = "Actividades disponibles (Aprobadas por UTP)", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
            Spacer(modifier = Modifier.height(14.dp))

            if (cargando) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            } else if (actividadesAprobadas.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    color = Color.White
                ) {
                    Text(
                        text = "Aún no hay actividades autorizadas por UTP. Pide a UTP aprobar una actividad y presiona el botón de actualizar.",
                        modifier = Modifier.padding(20.dp),
                        fontSize = 14.sp,
                        color = Color(0xFF64748B)
                    )
                }
            } else {
                actividadesAprobadas.forEach { act ->
                    val resultado = misResultados.find { it.contenidoId == act.id }
                    val intentosUsados = resultado?.intentosUsados ?: 0
                    val yaAprobada = resultado?.aprobado == true
                    val sinIntentos = intentosUsados >= act.intentosMax && !yaAprobada

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, if (yaAprobada) Color(0xFF86EFAC) else Color(0xFFE2E8F0)),
                        color = if (yaAprobada) Color(0xFFF0FDF4) else Color.White
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(act.asignatura.uppercase(), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4C63E6))
                                Text(
                                    text = "Intentos: $intentosUsados / ${act.intentosMax}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (sinIntentos) Color(0xFFDC2626) else Color(0xFF64748B)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(act.titulo, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                            Text(act.descripcion, fontSize = 13.sp, color = Color(0xFF64748B))

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                when {
                                    yaAprobada -> Text("✓ Completada (100 pts)", color = Color(0xFF16A34A), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    sinIntentos -> Text("✕ Sin intentos disponibles", color = Color(0xFFDC2626), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    else -> Text("Pendiente por responder", color = Color(0xFFD97706), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                }

                                Button(
                                    onClick = {
                                        opcionElegida = "A"
                                        mensajeResultado = null
                                        actividadSeleccionada = act
                                    },
                                    enabled = !sinIntentos,
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (yaAprobada) Color(0xFF16A34A) else Color(0xFF4C63E6)
                                    )
                                ) {
                                    Text(
                                        text = if (yaAprobada) "Repasar" else "Responder",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    // Diálogo interactivo para responder la actividad y registrar el intento en Supabase
    if (actividadSeleccionada != null) {
        val act = actividadSeleccionada!!
        val resPrevio = misResultados.find { it.contenidoId == act.id }
        val usados = resPrevio?.intentosUsados ?: 0
        val restantes = (act.intentosMax - usados).coerceAtLeast(0)

        AlertDialog(
            onDismissRequest = { if (!enviandoRespuesta) actividadSeleccionada = null },
            title = { Text(act.titulo, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Intentos restantes: $restantes de ${act.intentosMax}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4C63E6)
                    )
                    Text(act.pregunta, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0F172A))

                    listOf("A" to act.opcionA, "B" to act.opcionB).forEach { (letra, texto) ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !enviandoRespuesta && restantes > 0) { opcionElegida = letra },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(
                                width = if (opcionElegida == letra) 2.dp else 1.dp,
                                color = if (opcionElegida == letra) Color(0xFF4C63E6) else Color(0xFFE2E8F0)
                            ),
                            color = if (opcionElegida == letra) Color(0xFFEEF2FF) else Color.White
                        ) {
                            Text(
                                text = "$letra) $texto",
                                modifier = Modifier.padding(12.dp),
                                fontSize = 14.sp,
                                fontWeight = if (opcionElegida == letra) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }

                    if (mensajeResultado != null) {
                        Text(
                            text = mensajeResultado!!,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (mensajeResultado!!.startsWith("¡Correcto")) Color(0xFF16A34A) else Color(0xFFDC2626)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val id = act.id ?: return@Button
                        enviandoRespuesta = true
                        val esCorrecta = opcionElegida.equals(act.respuestaCorrecta, ignoreCase = true)
                        scope.launch {
                            val res = repo.registrarIntentoEstudiante(correoActual, id, esCorrecta)
                            enviandoRespuesta = false
                            res.onSuccess { nuevoRes ->
                                misResultados = misResultados.filterNot { it.contenidoId == id } + nuevoRes
                                mensajeResultado = if (esCorrecta) {
                                    "¡Correcto! Tu avance ha sido guardado en Supabase."
                                } else {
                                    val quedan = (act.intentosMax - nuevoRes.intentosUsados).coerceAtLeast(0)
                                    "Respuesta incorrecta. Te quedan $quedan intento(s)."
                                }
                            }.onFailure { err ->
                                mensajeResultado = err.message ?: "Error al enviar respuesta"
                            }
                        }
                    },
                    enabled = !enviandoRespuesta && restantes > 0,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4C63E6))
                ) {
                    Text(if (enviandoRespuesta) "Enviando..." else "Enviar respuesta")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { actividadSeleccionada = null },
                    enabled = !enviandoRespuesta
                ) { Text("Cerrar") }
            }
        )
    }
}

@Composable
fun BarraLateralEstudiante(onVolver: () -> Unit) {
    var fotoPerfilUri by remember { mutableStateOf<Uri?>(null) }
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? -> fotoPerfilUri = uri }

    Column(
        modifier = Modifier.width(80.dp).fillMaxHeight().background(Color(0xFF1E293B)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(48.dp))

        Surface(
            color = Color(0xFF4C63E6),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.size(44.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                LogoMpaz(tint = Color.White, modifier = Modifier.size(24.dp))
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
        Surface(color = Color(0xFF334155), shape = RoundedCornerShape(12.dp), modifier = Modifier.size(44.dp)) {
            Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.School, null, tint = Color.White, modifier = Modifier.size(24.dp)) }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Icon(Icons.Default.TrendingUp, null, tint = Color(0xFF94A3B8), modifier = Modifier.size(24.dp))

        Spacer(modifier = Modifier.weight(1f))

        IconButton(onClick = onVolver) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = Color(0xFF94A3B8), modifier = Modifier.size(28.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        Surface(
            color = Color(0xFF475569),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).clickable { galleryLauncher.launch("image/*") }
        ) {
            if (fotoPerfilUri != null) {
                AsyncImage(model = fotoPerfilUri, contentDescription = "Foto", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            } else {
                Box(contentAlignment = Alignment.Center) { Text("E", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp) }
            }
        }
        Spacer(modifier = Modifier.height(48.dp))
    }
}