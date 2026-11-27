package com.example.mpazpro.network

import com.google.gson.annotations.SerializedName

data class UsuarioDto(
    val id: Long? = null,
    val nombre: String,
    val correo: String,
    val password: String,
    val rol: String
)

data class ContenidoDto(
    val id: Long? = null,
    val asignatura: String,
    val titulo: String,
    val descripcion: String,
    val pregunta: String,
    @SerializedName("opcion_a") val opcionA: String,
    @SerializedName("opcion_b") val opcionB: String,
    @SerializedName("respuesta_correcta") val respuestaCorrecta: String,
    @SerializedName("intentos_max") val intentosMax: Int = 3,
    val autor: String = "María Docente",
    val estado: String = "PENDIENTE"
)

data class EstadoUpdateDto(
    val estado: String
)

data class ResultadoDto(
    val id: Long? = null,
    @SerializedName("correo_estudiante") val correoEstudiante: String,
    @SerializedName("contenido_id") val contenidoId: Long,
    @SerializedName("intentos_usados") val intentosUsados: Int,
    val puntaje: Int,
    val aprobado: Boolean
)