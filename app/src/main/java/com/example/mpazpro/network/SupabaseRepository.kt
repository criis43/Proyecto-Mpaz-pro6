package com.example.mpazpro.network

class SupabaseRepository {

    private val api = SupabaseClient.api

    // --- AUTENTICACIÓN Y REGISTRO ---
    suspend fun iniciarSesion(correo: String, password: String): Result<UsuarioDto> {
        return try {
            val response = api.login(
                correoFilter = "eq.${correo.trim().lowercase()}",
                passwordFilter = "eq.${password.trim()}"
            )
            if (response.isSuccessful) {
                val usuario = response.body()?.firstOrNull()
                if (usuario != null) {
                    Result.success(usuario)
                } else {
                    Result.failure(Exception("Correo o contraseña incorrectos"))
                }
            } else {
                Result.failure(Exception("Error del servidor (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Sin conexión a internet: ${e.localizedMessage}"))
        }
    }

    suspend fun registrarUsuario(
        nombre: String,
        correo: String,
        password: String,
        rol: String
    ): Result<UsuarioDto> {
        return try {
            val correoLimpio = correo.trim().lowercase()
            val existeResp = api.buscarUsuarioPorCorreo(correoFilter = "eq.$correoLimpio")
            if (existeResp.isSuccessful && !existeResp.body().isNullOrEmpty()) {
                return Result.failure(Exception("Este correo ya está registrado"))
            }

            val nuevo = UsuarioDto(
                nombre = nombre.trim(),
                correo = correoLimpio,
                password = password.trim(),
                rol = rol.uppercase()
            )
            val response = api.registrarUsuario(nuevo)
            if (response.isSuccessful && !response.body().isNullOrEmpty()) {
                Result.success(response.body()!!.first())
            } else {
                Result.failure(Exception("No se pudo registrar (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Error de red: ${e.localizedMessage}"))
        }
    }

    // --- CONTENIDOS PEDAGÓGICOS (DOCENTE / UTP / ESTUDIANTE) ---
    suspend fun obtenerTodosContenidos(): Result<List<ContenidoDto>> {
        return try {
            val response = api.obtenerTodosContenidos()
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception("Error al cargar contenidos (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Error de conexión: ${e.localizedMessage}"))
        }
    }

    suspend fun obtenerContenidosAprobados(): Result<List<ContenidoDto>> {
        return try {
            val response = api.obtenerContenidosAprobados()
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception("Error al cargar actividades (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Error de conexión: ${e.localizedMessage}"))
        }
    }

    suspend fun crearContenido(contenido: ContenidoDto): Result<ContenidoDto> {
        return try {
            val response = api.crearContenido(contenido)
            if (response.isSuccessful && !response.body().isNullOrEmpty()) {
                Result.success(response.body()!!.first())
            } else {
                Result.failure(Exception("No se pudo guardar la actividad (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Error de red: ${e.localizedMessage}"))
        }
    }

    suspend fun cambiarEstadoContenido(id: Long, nuevoEstado: String): Result<ContenidoDto> {
        return try {
            val response = api.actualizarEstadoContenido(
                idFilter = "eq.$id",
                body = EstadoUpdateDto(estado = nuevoEstado)
            )
            if (response.isSuccessful && !response.body().isNullOrEmpty()) {
                Result.success(response.body()!!.first())
            } else {
                Result.failure(Exception("No se pudo actualizar estado (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Error de red: ${e.localizedMessage}"))
        }
    }

    // --- RESULTADOS E INTENTOS DEL ESTUDIANTE ---
    suspend fun obtenerTodosResultados(): Result<List<ResultadoDto>> {
        return try {
            val response = api.obtenerResultados()
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception("Error al cargar resultados (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Error de red: ${e.localizedMessage}"))
        }
    }

    suspend fun registrarIntentoEstudiante(
        correoEstudiante: String,
        contenidoId: Long,
        esCorrecta: Boolean
    ): Result<ResultadoDto> {
        return try {
            val correoLimpio = correoEstudiante.trim().lowercase()
            val previoResp = api.obtenerResultadoEstudiante(
                correoFilter = "eq.$correoLimpio",
                contenidoIdFilter = "eq.$contenidoId"
            )
            val previo = previoResp.body()?.firstOrNull()
            val puntajeNuevo = if (esCorrecta) 100 else 0

            val response = if (previo?.id != null) {
                val actualizado = previo.copy(
                    intentosUsados = previo.intentosUsados + 1,
                    puntaje = maxOf(previo.puntaje, puntajeNuevo),
                    aprobado = previo.aprobado || esCorrecta
                )
                api.actualizarResultado(idFilter = "eq.${previo.id}", resultado = actualizado)
            } else {
                val nuevo = ResultadoDto(
                    correoEstudiante = correoLimpio,
                    contenidoId = contenidoId,
                    intentosUsados = 1,
                    puntaje = puntajeNuevo,
                    aprobado = esCorrecta
                )
                api.crearResultado(nuevo)
            }

            if (response.isSuccessful && !response.body().isNullOrEmpty()) {
                Result.success(response.body()!!.first())
            } else {
                Result.failure(Exception("No se pudo registrar el intento (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Error de red: ${e.localizedMessage}"))
        }
    }
}