package com.example.citasmedicas

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseOpenHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "citas_database.db"
        private const val DATABASE_VERSION = 1

        const val TABLE_NAME     = "citas"
        const val COLUMN_ID      = "id"
        const val COLUMN_NOMBRE  = "nombre"
        const val COLUMN_TELEFONO = "telefono"
        const val COLUMN_FECHA   = "fecha"
        const val COLUMN_HORA    = "hora"

        private const val CREATE_TABLE = """
            CREATE TABLE $TABLE_NAME (
                $COLUMN_ID       INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_NOMBRE   TEXT NOT NULL,
                $COLUMN_TELEFONO TEXT NOT NULL,
                $COLUMN_FECHA    TEXT NOT NULL,
                $COLUMN_HORA     TEXT NOT NULL
            )
        """
    }

    override fun onCreate(db: SQLiteDatabase?) {
        db?.execSQL(CREATE_TABLE)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    fun insertarCita(nombre: String, telefono: String, fecha: String, hora: String): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_NOMBRE,   nombre)
            put(COLUMN_TELEFONO, telefono)
            put(COLUMN_FECHA,    fecha)
            put(COLUMN_HORA,     hora)
        }
        return try {
            val result = db.insert(TABLE_NAME, null, values)
            db.close()
            result != -1L
        } catch (e: Exception) {
            db.close()
            false
        }
    }

    fun obtenerCitas(): List<Map<String, String>> {
        val db = readableDatabase
        val lista = mutableListOf<Map<String, String>>()

        val cursor = db.query(
            TABLE_NAME,
            arrayOf(COLUMN_ID, COLUMN_NOMBRE, COLUMN_TELEFONO, COLUMN_FECHA, COLUMN_HORA),
            null, null, null, null, "$COLUMN_FECHA ASC, $COLUMN_HORA ASC"
        )

        if (cursor.moveToFirst()) {
            do {
                lista.add(mapOf(
                    "id"       to cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    "nombre"   to cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOMBRE)),
                    "telefono" to cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TELEFONO)),
                    "fecha"    to cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FECHA)),
                    "hora"     to cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_HORA))
                ))
            } while (cursor.moveToNext())
        }

        cursor.close()
        db.close()
        return lista
    }

    fun actualizarCita(id: Int, nombre: String, telefono: String, fecha: String, hora: String): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_NOMBRE,   nombre)
            put(COLUMN_TELEFONO, telefono)
            put(COLUMN_FECHA,    fecha)
            put(COLUMN_HORA,     hora)
        }
        return try {
            val result = db.update(TABLE_NAME, values, "$COLUMN_ID=?", arrayOf(id.toString()))
            db.close()
            result > 0
        } catch (e: Exception) {
            db.close()
            false
        }
    }

    fun eliminarCita(id: Int): Boolean {
        val db = writableDatabase
        return try {
            val result = db.delete(TABLE_NAME, "$COLUMN_ID=?", arrayOf(id.toString()))
            db.close()
            result > 0
        } catch (e: Exception) {
            db.close()
            false
        }
    }
}