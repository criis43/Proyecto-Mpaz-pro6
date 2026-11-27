package com.example.mpazpro.ui.pantallas

import android.content.Intent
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
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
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
fun PantallaDocente(
    usuario: UsuarioDto? = null,
    onVolver: () -> Unit = {}
) {
    val context = LocalContext.current
    val repo = remember { SupabaseRepository() }
    val scope = rememberCoroutineScope()

    var contenidos by remember { mutableStateOf<List<ContenidoDto>>(emptyList()) }
    var resultados by remember { mutableStateOf<List<ResultadoDto>>(emptyList()) }
    var cargando by remember { mutableStateOf(true) }
    var mensajeFeedback by remember { mutableStateOf("") }

    // Formulario de nueva actividad
    var asignatura by remember { mutableStateOf("Lenguaje") }
    var titulo by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var pregunta by remember { mutableStateOf("") }
    var opcionA by remember { mutableStateOf("") }
    var opcionB by remember { mutableStateOf("") }
    var respuestaCorrecta by remember { mutableStateOf("A") }
    var intentosMax by remember { mutableStateOf(3) }
    var guardando by remember { mutableStateOf(false) }

    // Informe pedagógico validado
    var informeValidado by remember { mutableStateOf(false) }

    fun recargarDatos() {
        scope.launch {
            cargando = true
            repo.obtenerTodosContenidos().onSuccess { contenidos = it }
            repo.obtenerTodosResultados().onSuccess { resultados = it }
            cargando = false
        }
    }

    LaunchedEffect(Unit) {
        recargarDatos()
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFAFAFA))
    ) {
        BarraLateralDocente(onVolver = onVolver)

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
                    Text(
                        text = "PANEL DOCENTE",
                        color = Color(0xFF4C63E6),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Hola, ${usuario?.nombre ?: "Docente"}",
                        color = Color(0xFF0F172A),
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(onClick = { recargarDatos() }) {
                    Icon(Icons.Default.Refresh, contentDescription = "Actualizar", tint = Color(0xFF4C63E6))
                }
            }

            Text(
                text = "Crea actividades, define intentos y valida el informe pedagógico",
                color = Color(0xFF64748B),
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            // TARJETA 1: CREAR NUEVA ACTIVIDAD PARA UTP / ESTUDIANTES
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                color = Color.White
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "NUEVA ACTIVIDAD PEDAGÓGICA",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4C63E6),
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Publicar contenido para revisión UTP",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )

                    // Selector rápido de asignatura
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Lenguaje", "Matemática", "Ciencias", "Historia").forEach { asig ->
                            val sel = asignatura == asig
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { asignatura = asig },
                                shape = RoundedCornerShape(8.dp),
                                color = if (sel) Color(0xFF4C63E6) else Color(0xFFF1F5F9)
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = asig.take(4) + ".",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (sel) Color.White else Color(0xFF475569)
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = titulo,
                        onValueChange = { titulo = it },
                        label = { Text("Título de la actividad") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = descripcion,
                        onValueChange = { descripcion = it },
                        label = { Text("Objetivo / Descripción breve") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = pregunta,
                        onValueChange = { pregunta = it },
                        label = { Text("Pregunta de evaluación") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = opcionA,
                            onValueChange = { opcionA = it },
                            label = { Text("Opción A") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = opcionB,
                            onValueChange = { opcionB = it },
                            label = { Text("Opción B") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true
                        )
                    }

                    // Correcta + Intentos permitidos
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Correcta:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.width(6.dp))
                            listOf("A", "B").forEach { letra ->
                                FilterChip(
                                    selected = respuestaCorrecta == letra,
                                    onClick = { respuestaCorrecta = letra },
                                    label = { Text(letra) },
                                    modifier = Modifier.padding(end = 4.dp)
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Intentos:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            IconButton(onClick = { if (intentosMax > 1) intentosMax-- }) {
                                Text("-", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                            Text("$intentosMax", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4C63E6))
                            IconButton(onClick = { if (intentosMax < 5) intentosMax++ }) {
                                Text("+", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Button(
                        onClick = {
                            if (titulo.isBlank() || pregunta.isBlank() || opcionA.isBlank() || opcionB.isBlank()) {
                                mensajeFeedback = "Completa título, pregunta y ambas opciones."
                            } else {
                                guardando = true
                                mensajeFeedback = ""
                                scope.launch {
                                    val nuevo = ContenidoDto(
                                        asignatura = asignatura,
                                        titulo = titulo.trim(),
                                        descripcion = descripcion.ifBlank { "Actividad formativa de $asignatura" },
                                        pregunta = pregunta.trim(),
                                        opcionA = opcionA.trim(),
                                        opcionB = opcionB.trim(),
                                        respuestaCorrecta = respuestaCorrecta,
                                        intentosMax = intentosMax,
                                        autor = usuario?.nombre ?: "María Docente",
                                        estado = "PENDIENTE"
                                    )
                                    val res = repo.crearContenido(nuevo)
                                    guardando = false
                                    res.onSuccess {
                                        titulo = ""
                                        descripcion = ""
                                        pregunta = ""
                                        opcionA = ""
                                        opcionB = ""
                                        mensajeFeedback = "✓ Actividad enviada a UTP para aprobación."
                                        recargarDatos()
                                    }.onFailure { err ->
                                        mensajeFeedback = err.message ?: "Error al guardar"
                                    }
                                }
                            }
                        },
                        enabled = !guardando,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4C63E6))
                    ) {
                        Text(
                            text = if (guardando) "Enviando..." else "Enviar actividad a UTP",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (mensajeFeedback.isNotEmpty()) {
                        Text(
                            text = mensajeFeedback,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (mensajeFeedback.startsWith("✓")) Color(0xFF16A34A) else Color(0xFFDC2626)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // TARJETA 2: INFORME PEDAGÓGICO (VALIDAR Y EXPORTAR/COMPARTIR)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, if (informeValidado) Color(0xFF86EFAC) else Color(0xFFE2E8F0)),
                color = if (informeValidado) Color(0xFFF0FDF4) else Color.White
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "INFORME PEDAGÓGICO EN TIEMPO REAL",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4C63E6),
                        letterSpacing = 1.sp
                    )
                    val aprobados = contenidos.count { it.estado == "APROBADO" }
                    val entregasAprobadas = resultados.count { it.aprobado }
                    Text(
                        text = "Actividades creadas: ${contenidos.size} ($aprobados aprobadas por UTP)\nResultados registrados: ${resultados.size} ($entregasAprobadas aprobados)",
                        fontSize = 13.sp,
                        color = Color(0xFF334155)
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { informeValidado = true },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (informeValidado) "Validado ✓" else "Validar", fontSize = 12.sp)
                        }

                        Button(
                            onClick = {
                                informeValidado = true
                                val textoInforme = buildString {
                                    appendLine("=== INFORME PEDAGÓGICO MPAZ PRO ===")
                                    appendLine("Docente: ${usuario?.nombre ?: "María Docente"}")
                                    appendLine("Estado: VALIDADO OFICIALMENTE")
                                    appendLine("Total Actividades: ${contenidos.size}")
                                    appendLine("Actividades Aprobadas UTP: $aprobados")
                                    appendLine("Entregas Estudiantes: ${resultados.size} (Aprobadas: $entregasAprobadas)")
                                    appendLine("\nDetalle de Actividades:")
                                    contenidos.forEach {
                                        appendLine("- [${it.estado}] ${it.asignatura}: ${it.titulo} (Máx ${it.intentosMax} intentos)")
                                    }
                                }
                                val sendIntent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(Intent.EXTRA_TEXT, textoInforme)
                                    putExtra(Intent.EXTRA_SUBJECT, "Informe Pedagógico MPAZ PRO")
                                    type = "text/plain"
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Descargar / Compartir Informe"))
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A))
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Descargar", fontSize = 12.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Mis actividades en la nube (${contenidos.size})",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A)
            )
            Spacer(modifier = Modifier.height(10.dp))

            if (cargando) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            } else {
                contenidos.forEach { item ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        color = Color.White
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = item.asignatura.uppercase(),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF4C63E6)
                                )
                                Text(
                                    text = item.estado,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when (item.estado) {
                                        "APROBADO" -> Color(0xFF16A34A)
                                        "RECHAZADO" -> Color(0xFFDC2626)
                                        else -> Color(0xFFD97706)
                                    }
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(item.titulo, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                            Text(item.pregunta, fontSize = 13.sp, color = Color(0xFF475569))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Intentos permitidos: ${item.intentosMax} · Respuesta: ${item.respuestaCorrecta}",
                                fontSize = 12.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun BarraLateralDocente(onVolver: () -> Unit) {
    var fotoPerfilUri by remember { mutableStateOf<Uri?>(null) }
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? -> fotoPerfilUri = uri }

    Column(
        modifier = Modifier
            .width(80.dp)
            .fillMaxHeight()
            .background(Color(0xFF1E293B)),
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
        Surface(
            color = Color(0xFF334155),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.size(44.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Book, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Icon(Icons.Default.BarChart, contentDescription = null, tint = Color(0xFF94A3B8), modifier = Modifier.size(24.dp))

        Spacer(modifier = Modifier.weight(1f))

        IconButton(onClick = onVolver) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Volver",
                tint = Color(0xFF94A3B8),
                modifier = Modifier.size(28.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Surface(
            color = Color(0xFF475569),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable { galleryLauncher.launch("image/*") }
        ) {
            if (fotoPerfilUri != null) {
                AsyncImage(
                    model = fotoPerfilUri,
                    contentDescription = "Foto",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(contentAlignment = Alignment.Center) {
                    Text("D", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
        Spacer(modifier = Modifier.height(48.dp))
    }
}