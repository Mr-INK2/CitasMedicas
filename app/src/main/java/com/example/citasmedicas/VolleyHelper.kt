package com.example.citasmedicas

import android.content.Context
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley

fun obtenerMensajeDelDia(
    context: Context,
    alObtenerMensaje: (String) -> Unit
) {

    val queue = Volley.newRequestQueue(context)

    val url = "https://dummyjson.com/quotes/random"

    val jsonObjectRequest = JsonObjectRequest(
        Request.Method.GET,
        url,
        null,

        { response ->
            try {
                val mensaje = response.getString("quote")
                alObtenerMensaje(mensaje)
            } catch (e: Exception) {
                alObtenerMensaje("Error leyendo el mensaje.")
            }
        },

        { error ->
            alObtenerMensaje(
                "Recuerda cuidar tu salud todos los días."
            )
        }
    )

    queue.add(jsonObjectRequest)
}