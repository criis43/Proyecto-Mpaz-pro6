package com.example.mpazpro.network

import retrofit2.Response
import retrofit2.http.*

interface SupabaseApiService {

    // --- USUARIOS ---
    @GET("usuarios")
    suspend fun login(
        @Query("correo") correoFilter: String,
        @Query("password") passwordFilter: String,
        @Query("select") select: String = "*"
    ): Response<List<UsuarioDto>>

    @GET("usuarios")
    suspend fun buscarUsuarioPorCorreo(
        @Query("correo") correoFilter: String,
        @Query("select") select: String = "*"
    ): Response<List<UsuarioDto>>

    @Headers("Prefer: return=representation")
    @POST("usuarios")
    suspend fun registrarUsuario(@Body usuario: UsuarioDto): Response<List<UsuarioDto>>

    // --- CONTENIDOS (DOCENTE / UTP / ESTUDIANTE) ---
    @GET("contenidos")
    suspend fun obtenerTodosContenidos(
        @Query("select") select: String = "*",
        @Query("order") order: String = "id.desc"
    ): Response<List<ContenidoDto>>

    @GET("contenidos")
    suspend fun obtenerContenidosAprobados(
        @Query("estado") estadoFilter: String = "eq.APROBADO",
        @Query("select") select: String = "*",
        @Query("order") order: String = "id.desc"
    ): Response<List<ContenidoDto>>

    @Headers("Prefer: return=representation")
    @POST("contenidos")
    suspend fun crearContenido(@Body contenido: ContenidoDto): Response<List<ContenidoDto>>

    @Headers("Prefer: return=representation")
    @PATCH("contenidos")
    suspend fun actualizarEstadoContenido(
        @Query("id") idFilter: String,
        @Body body: EstadoUpdateDto
    ): Response<List<ContenidoDto>>

    // --- RESULTADOS E INTENTOS DEL ESTUDIANTE ---
    @GET("resultados")
    suspend fun obtenerResultados(
        @Query("select") select: String = "*"
    ): Response<List<ResultadoDto>>

    @GET("resultados")
    suspend fun obtenerResultadoEstudiante(
        @Query("correo_estudiante") correoFilter: String,
        @Query("contenido_id") contenidoIdFilter: String,
        @Query("select") select: String = "*"
    ): Response<List<ResultadoDto>>

    @Headers("Prefer: return=representation")
    @POST("resultados")
    suspend fun crearResultado(@Body resultado: ResultadoDto): Response<List<ResultadoDto>>

    @Headers("Prefer: return=representation")
    @PATCH("resultados")
    suspend fun actualizarResultado(
        @Query("id") idFilter: String,
        @Body resultado: ResultadoDto
    ): Response<List<ResultadoDto>>
}