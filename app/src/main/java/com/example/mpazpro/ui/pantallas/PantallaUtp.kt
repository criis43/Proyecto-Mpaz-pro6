package com.example.mpazpro.ui.pantallas

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.mpazpro.network.ContenidoDto
import com.example.mpazpro.network.SupabaseRepository
import com.example.mpazpro.network.UsuarioDto
import com.example.mpazpro.ui.componentes.LogoMpaz
import kotlinx.coroutines.launch

private fun enviarNotificacionUtpLocal(context: Context, titulo: String, mensaje: String) {
    val channelId = "mpaz_utp_channel"
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(
            channelId,
            "Notificaciones UTP",
            NotificationManager.IMPORTANCE_HIGH
        )
        manager.createNotificationChannel(channel)
    }

    val notification = NotificationCompat.Builder(context, channelId)
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setContentTitle(titulo)
        .setContentText(mensaje)
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setAutoCancel(true)
        .build()

    manager.notify(System.currentTimeMillis().toInt(), notification)
}

@Composable
fun PantallaUtp(
    usuario: UsuarioDto? = null,
    onVolver: () -> Unit = {}
) {
    val context = LocalContext.current
    val repo = remember { SupabaseRepository() }
    val scope = rememberCoroutineScope()

    val launcherPermisos = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                launcherPermisos.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    var materiales by remember { mutableStateOf<List<ContenidoDto>>(emptyList()) }
    var cargando by remember { mutableStateOf(true) }
    var materialInspeccionando by remember { mutableStateOf<ContenidoDto?>(null) }

    fun recargarMateriales() {
        scope.launch {
            cargando = true
            repo.obtenerTodosContenidos().onSuccess { materiales = it }
            cargando = false
        }
    }

    LaunchedEffect(Unit) {
        recargarMateriales()
    }

    fun actualizarEstado(item: ContenidoDto, nuevoEstado: String) {
        val id = item.id ?: return
        scope.launch {
            repo.cambiarEstadoContenido(id, nuevoEstado).onSuccess { actualizado ->
                materiales = materiales.map { if (it.id == id) actualizado else it }
                if (nuevoEstado == "APROBADO") {
                    enviarNotificacionUtpLocal(
                        context = context,
                        titulo = "Material Aprobado en UTP",
                        mensaje = "\"${item.titulo}\" (${item.asignatura}) ya está visible para los estudiantes."
                    )
                } else {
                    enviarNotificacionUtpLocal(
                        context = context,
                        titulo = "Material Rechazado",
                        mensaje = "\"${item.titulo}\" fue devuelto a ${item.autor}."
                    )
                }
            }
        }
    }

    val pendientesCount = materiales.count { it.estado == "PENDIENTE" }
    val aprobadosCount = materiales.count { it.estado == "APROBADO" }
    val rechazadosCount = materiales.count { it.estado == "RECHAZADO" }

    Row(modifier = Modifier.fillMaxSize().background(Color(0xFFFAFAFA))) {
        BarraLateralUtp(onVolver = onVolver)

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
                    Text("VALIDACIÓN PEDAGÓGICA", color = Color(0xFF4C63E6), fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Panel UTP · ${usuario?.nombre ?: "Coordinación"}", color = Color(0xFF0F172A), fontSize = 26.sp, fontWeight = FontWeight.Bold)
                }
                IconButton(onClick = { recargarMateriales() }) {
                    Icon(Icons.Default.Refresh, contentDescription = "Actualizar", tint = Color(0xFF4C63E6))
                }
            }

            Text("Autoriza las actividades creadas por los docentes", color = Color(0xFF64748B), fontSize = 14.sp)

            Spacer(modifier = Modifier.height(20.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFFFEF3C7), modifier = Modifier.size(44.dp)) {
                        Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.Schedule, null, tint = Color(0xFFD97706), modifier = Modifier.size(22.dp)) }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("$pendientesCount pendientes", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                        Text("En espera de revisión", fontSize = 13.sp, color = Color(0xFF64748B))
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("$aprobadosCount", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF16A34A))
                        Text("Aprobados", fontSize = 13.sp, color = Color(0xFF64748B))
                    }
                }
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("$rechazadosCount", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDC2626))
                        Text("Rechazados", fontSize = 13.sp, color = Color(0xFF64748B))
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Materiales en Supabase (${materiales.size})", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
            Spacer(modifier = Modifier.height(14.dp))

            if (cargando) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            } else {
                materiales.forEach { item ->
                    TarjetaMaterialUtp(
                        item = item,
                        onAprobar = { actualizarEstado(item, "APROBADO") },
                        onRechazar = { actualizarEstado(item, "RECHAZADO") },
                        onRevisar = { materialInspeccionando = item }
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    if (materialInspeccionando != null) {
        val mat = materialInspeccionando!!
        AlertDialog(
            onDismissRequest = { materialInspeccionando = null },
            title = { Text(mat.titulo, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Autor: ${mat.autor}", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Text("Asignatura: ${mat.asignatura} · Máx ${mat.intentosMax} intentos", color = Color(0xFF64748B), fontSize = 13.sp)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text(mat.descripcion, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Pregunta: ${mat.pregunta}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("A) ${mat.opcionA}", fontSize = 13.sp)
                    Text("B) ${mat.opcionB}", fontSize = 13.sp)
                    Text("Correcta: ${mat.respuestaCorrecta}", color = Color(0xFF16A34A), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        actualizarEstado(mat, "APROBADO")
                        materialInspeccionando = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A))
                ) { Text("Aprobar ahora") }
            },
            dismissButton = {
                TextButton(onClick = { materialInspeccionando = null }) { Text("Cerrar") }
            }
        )
    }
}

@Composable
fun TarjetaMaterialUtp(
    item: ContenidoDto,
    onAprobar: () -> Unit,
    onRechazar: () -> Unit,
    onRevisar: () -> Unit
) {
    val bgCard by animateColorAsState(
        targetValue = when (item.estado) {
            "APROBADO" -> Color(0xFFF0FDF4)
            "RECHAZADO" -> Color(0xFFFEF2F2)
            else -> Color.White
        },
        animationSpec = tween(durationMillis = 300),
        label = "bgCard"
    )

    val borderCard by animateColorAsState(
        targetValue = when (item.estado) {
            "APROBADO" -> Color(0xFF86EFAC)
            "RECHAZADO" -> Color(0xFFFCA5A5)
            else -> Color(0xFFE2E8F0)
        },
        animationSpec = tween(durationMillis = 300),
        label = "borderCard"
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, borderCard),
        color = bgCard
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Surface(color = Color(0xFFEEF2FF), shape = RoundedCornerShape(6.dp)) {
                    Text(
                        text = item.asignatura.uppercase(),
                        color = Color(0xFF4C63E6),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                when (item.estado) {
                    "APROBADO" -> Surface(color = Color(0xFFDCFCE7), shape = RoundedCornerShape(6.dp)) {
                        Text("✓ APROBADO", color = Color(0xFF16A34A), fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                    }
                    "RECHAZADO" -> Surface(color = Color(0xFFFEE2E2), shape = RoundedCornerShape(6.dp)) {
                        Text("✕ RECHAZADO", color = Color(0xFFDC2626), fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                    }
                    else -> Surface(color = Color(0xFFFEF3C7), shape = RoundedCornerShape(6.dp)) {
                        Text("PENDIENTE", color = Color(0xFFD97706), fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(item.titulo, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
            Text("${item.autor} · Máx ${item.intentosMax} intentos", fontSize = 12.sp, color = Color(0xFF64748B))
            Spacer(modifier = Modifier.height(8.dp))
            Text(item.descripcion, fontSize = 14.sp, color = Color(0xFF334155))

            Spacer(modifier = Modifier.height(16.dp))

            if (item.estado == "PENDIENTE") {
                Button(
                    onClick = onAprobar,
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A))
                ) {
                    Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Aprobar y autorizar", color = Color.White, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onRechazar,
                        modifier = Modifier.weight(1f).height(42.dp),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFDC2626))
                    ) {
                        Icon(Icons.Default.Close, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Rechazar", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }

                    OutlinedButton(
                        onClick = onRevisar,
                        modifier = Modifier.weight(1f).height(42.dp),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF0F172A))
                    ) {
                        Icon(Icons.Default.Visibility, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Revisar", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (item.estado == "APROBADO") "Autorizado para publicación" else "Devuelto con observaciones",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (item.estado == "APROBADO") Color(0xFF16A34A) else Color(0xFFDC2626)
                    )
                    TextButton(onClick = onRevisar) {
                        Text("Ver ficha", color = Color(0xFF4C63E6), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun BarraLateralUtp(onVolver: () -> Unit) {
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
        Surface(color = Color(0xFF334155), shape = RoundedCornerShape(12.dp), modifier = Modifier.size(44.dp)) {
            Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.FactCheck, null, tint = Color.White, modifier = Modifier.size(24.dp)) }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF94A3B8), modifier = Modifier.size(24.dp))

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
                Box(contentAlignment = Alignment.Center) { Text("U", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp) }
            }
        }
        Spacer(modifier = Modifier.height(48.dp))
    }
}