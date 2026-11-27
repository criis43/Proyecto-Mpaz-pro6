package com.example.mpazpro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.mpazpro.network.UsuarioDto
import com.example.mpazpro.ui.pantallas.*
import com.example.mpazpro.ui.theme.MpazProTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MpazProTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    var usuarioActivo by remember { mutableStateOf<UsuarioDto?>(null) }

                    NavHost(navController = navController, startDestination = "login") {

                        composable("login") {
                            PantallaLogin(
                                onIngresar = { usuario ->
                                    usuarioActivo = usuario
                                    when (usuario.rol.uppercase()) {
                                        "DOCENTE" -> navController.navigate("docente")
                                        "UTP" -> navController.navigate("utp")
                                        else -> navController.navigate("estudiante")
                                    }
                                },
                                onIrRegistro = {
                                    navController.navigate("registro")
                                }
                            )
                        }

                        composable("registro") {
                            PantallaRegistro(
                                onVolver = { navController.popBackStack() }
                            )
                        }

                        composable("docente") {
                            PantallaDocente(
                                usuario = usuarioActivo,
                                onVolver = {
                                    usuarioActivo = null
                                    navController.navigate("login") { popUpTo(0) }
                                }
                            )
                        }

                        composable("utp") {
                            PantallaUtp(
                                usuario = usuarioActivo,
                                onVolver = {
                                    usuarioActivo = null
                                    navController.navigate("login") { popUpTo(0) }
                                }
                            )
                        }

                        composable("estudiante") {
                            PantallaEstudiante(
                                usuario = usuarioActivo,
                                onVolver = {
                                    usuarioActivo = null
                                    navController.navigate("login") { popUpTo(0) }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}