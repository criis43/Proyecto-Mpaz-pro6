package com.example.mpazpro.ui.pantallas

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mpazpro.network.SupabaseRepository
import kotlinx.coroutines.launch

@Composable
fun PantallaRegistro(onVolver: () -> Unit) {
    val repo = remember { SupabaseRepository() }
    val scope = rememberCoroutineScope()

    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var perfilSeleccionado by remember { mutableStateOf(PerfilUsuario.ESTUDIANTE) }

    var errorNombre by remember { mutableStateOf(false) }
    var errorCorreo by remember { mutableStateOf(false) }
    var mensajeErrorCorreo by remember { mutableStateOf("Ingresa un correo válido (debe contener @)") }
    var errorPassword by remember { mutableStateOf(false) }
    var registroExitoso by remember { mutableStateOf(false) }
    var cargando by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = onVolver) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(text = "Crear Cuenta", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Completa tus datos para registrarte en la nube", fontSize = 15.sp, color = Color(0xFF64748B))

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it; errorNombre = false },
            label = { Text("Nombre completo") },
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
            isError = errorNombre,
            supportingText = { if (errorNombre) Text("El nombre es obligatorio") },
            trailingIcon = { if (errorNombre) Icon(Icons.Default.Error, contentDescription = "Error", tint = MaterialTheme.colorScheme.error) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            enabled = !cargando
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = correo,
            onValueChange = {
                correo = it
                errorCorreo = false
                mensajeErrorCorreo = "Ingresa un correo válido (debe contener @)"
            },
            label = { Text("Correo electrónico") },
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
            isError = errorCorreo,
            supportingText = { if (errorCorreo) Text(mensajeErrorCorreo) },
            trailingIcon = { if (errorCorreo) Icon(Icons.Default.Error, contentDescription = "Error", tint = MaterialTheme.colorScheme.error) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            enabled = !cargando
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it; errorPassword = false },
            label = { Text("Contraseña") },
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            isError = errorPassword,
            supportingText = { if (errorPassword) Text("La contraseña debe tener al menos 6 caracteres") },
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = if (passwordVisible) "Ocultar contraseña" else "Ver contraseña"
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            enabled = !cargando
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Selecciona tu rol",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0F172A),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                PerfilUsuario.ESTUDIANTE to "Estudiante",
                PerfilUsuario.DOCENTE to "Docente",
                PerfilUsuario.UTP to "UTP"
            ).forEach { (perfil, etiqueta) ->
                val seleccionado = perfilSeleccionado == perfil
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(enabled = !cargando) { perfilSeleccionado = perfil },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        width = if (seleccionado) 2.dp else 1.dp,
                        color = if (seleccionado) Color(0xFF4C63E6) else Color(0xFFE2E8F0)
                    ),
                    color = if (seleccionado) Color(0xFFEEF2FF) else Color.White
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = etiqueta,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (seleccionado) Color(0xFF4C63E6) else Color(0xFF64748B)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = {
                val nombreValido = nombre.isNotBlank()
                val correoValido = correo.contains("@") && correo.contains(".")
                val passwordValida = password.length >= 6

                errorNombre = !nombreValido
                errorCorreo = !correoValido
                errorPassword = !passwordValida

                if (nombreValido && correoValido && passwordValida) {
                    cargando = true
                    scope.launch {
                        val res = repo.registrarUsuario(nombre, correo, password, perfilSeleccionado.name)
                        cargando = false
                        res.onSuccess {
                            registroExitoso = true
                        }.onFailure { err ->
                            mensajeErrorCorreo = err.message ?: "No se pudo registrar"
                            errorCorreo = true
                        }
                    }
                }
            },
            enabled = !cargando,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4C63E6))
        ) {
            if (cargando) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
            } else {
                Text(text = "Registrarse", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }

    if (registroExitoso) {
        AlertDialog(
            onDismissRequest = {
                registroExitoso = false
                onVolver()
            },
            icon = {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF16A34A),
                    modifier = Modifier.size(36.dp)
                )
            },
            title = { Text("Registro exitoso", fontWeight = FontWeight.Bold) },
            text = { Text("Tu cuenta \"$correo\" ha sido guardada en Supabase.") },
            confirmButton = {
                Button(
                    onClick = {
                        registroExitoso = false
                        onVolver()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4C63E6))
                ) {
                    Text("Ir a iniciar sesión")
                }
            }
        )
    }
}