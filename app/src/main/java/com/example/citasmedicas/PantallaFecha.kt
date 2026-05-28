package com.example.citasmedicas

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import java.util.Calendar

@Composable
fun PantallaFecha(
    navController: NavController,
    dbHelper: DatabaseOpenHelper,
    nombre: String,
    telefono: String
) {
    val context = LocalContext.current
    val calendario = Calendar.getInstance()

    var fecha by remember { mutableStateOf("") }
    var hora  by remember { mutableStateOf("") }

    var errorFecha by remember { mutableStateOf("") }
    var errorHora  by remember { mutableStateOf("") }

    val datePickerDialog = DatePickerDialog(
        context,
        { _, anio, mes, dia ->
            fecha = "%02d/%02d/%04d".format(dia, mes + 1, anio)
            errorFecha = ""
        },
        calendario.get(Calendar.YEAR),
        calendario.get(Calendar.MONTH),
        calendario.get(Calendar.DAY_OF_MONTH)
    ).apply {

        datePicker.minDate = System.currentTimeMillis() - 1000
    }

    val timePickerDialog = TimePickerDialog(
        context,
        { _, horaSeleccionada, minutos ->
            hora = "%02d:%02d".format(horaSeleccionada, minutos)
            errorHora = ""
        },
        calendario.get(Calendar.HOUR_OF_DAY),
        calendario.get(Calendar.MINUTE),
        true // Formato 24h
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Selecciona Fecha y Hora",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Hola, $nombre",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedButton(
            onClick = { datePickerDialog.show() },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Icon(Icons.Default.CalendarToday, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (fecha.isEmpty()) "Seleccionar Fecha" else "Fecha: $fecha",
                fontSize = 16.sp
            )
        }

        if (errorFecha.isNotEmpty()) {
            Text(
                text = errorFecha,
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = { timePickerDialog.show() },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Icon(Icons.Default.AccessTime, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (hora.isEmpty()) "Seleccionar Hora" else "Hora: $hora",
                fontSize = 16.sp
            )
        }

        if (errorHora.isNotEmpty()) {
            Text(
                text = errorHora,
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(40.dp))

        Button(
            onClick = {
                var valido = true

                if (fecha.isEmpty()) {
                    errorFecha = "Debes seleccionar una fecha"
                    valido = false
                }
                if (hora.isEmpty()) {
                    errorHora = "Debes seleccionar una hora"
                    valido = false
                }

                if (valido) {
                    val resultado = dbHelper.insertarCita(nombre, telefono, fecha, hora)
                    if (resultado) {
                        navController.navigate("pantalla_resumen/$nombre/$telefono/$fecha/$hora") {
                            popUpTo("pantalla_datos")
                        }
                    } else {
                        Toast.makeText(context, "Error al guardar la cita", Toast.LENGTH_LONG).show()
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text("Confirmar Cita", fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(12.dp))

        TextButton(onClick = { navController.popBackStack() }) {
            Text("← Volver")
        }
    }
}