package com.example.mpazpro.util

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.mpazpro.ui.pantallas.PerfilUsuario

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, "MpazPro.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE usuarios (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nombre TEXT NOT NULL,
                correo TEXT UNIQUE NOT NULL,
                password TEXT NOT NULL,
                rol TEXT NOT NULL
            )
            """.trimIndent()
        )
        // Cuentas precargadas para demostrar todos los perfiles rápido en el video
        insertarInicial(db, "Tomás Estudiante", "estudiante@mpaz.cl", "123456", PerfilUsuario.ESTUDIANTE.name)
        insertarInicial(db, "María Docente", "docente@mpaz.cl", "123456", PerfilUsuario.DOCENTE.name)
        insertarInicial(db, "Carlos UTP", "utp@mpaz.cl", "123456", PerfilUsuario.UTP.name)
    }

    private fun insertarInicial(db: SQLiteDatabase, nombre: String, correo: String, pass: String, rol: String) {
        val values = ContentValues().apply {
            put("nombre", nombre)
            put("correo", correo.lowercase().trim())
            put("password", pass)
            put("rol", rol)
        }
        db.insert("usuarios", null, values)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS usuarios")
        onCreate(db)
    }

    fun registrarUsuario(nombre: String, correo: String, password: String, perfil: PerfilUsuario): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("nombre", nombre.trim())
            put("correo", correo.lowercase().trim())
            put("password", password)
            put("rol", perfil.name)
        }
        return db.insert("usuarios", null, values) != -1L
    }

    fun iniciarSesion(correo: String, password: String): PerfilUsuario? {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT rol FROM usuarios WHERE correo = ? AND password = ?",
            arrayOf(correo.lowercase().trim(), password)
        )
        var perfilEncontrado: PerfilUsuario? = null
        if (cursor.moveToFirst()) {
            val rolStr = cursor.getString(0)
            perfilEncontrado = try {
                PerfilUsuario.valueOf(rolStr)
            } catch (e: Exception) {
                null
            }
        }
        cursor.close()
        return perfilEncontrado
    }
}