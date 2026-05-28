package com.example.citasmedicas

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import java.util.Calendar

@Composable
fun PantallaLista(
    navController: NavController,
    dbHelper: DatabaseOpenHelper
) {
    val context = LocalContext.current
    var citas by remember { mutableStateOf(dbHelper.obtenerCitas()) }

    // Estado para el diálogo de edición
    var citaEditando by remember { mutableStateOf<Map<String, String>?>(null) }

    // Estado para el diálogo de confirmación de eliminación
    var citaEliminar by remember { mutableStateOf<Map<String, String>?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Citas Agendadas",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "${citas.size} cita(s)",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (citas.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No hay citas agendadas",
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(citas) { cita ->
                    TarjetaCita(
                        cita = cita,
                        onEditar = { citaEditando = cita },
                        onEliminar = { citaEliminar = cita }
                    )
                }
            }
        }
    }


    citaEditando?.let { cita ->
        DialogoEditar(
            cita = cita,
            onConfirmar = { nombre, telefono, fecha, hora ->
                val ok = dbHelper.actualizarCita(
                    cita["id"]!!.toInt(), nombre, telefono, fecha, hora
                )
                if (ok) {
                    citas = dbHelper.obtenerCitas()
                    Toast.makeText(context, "Cita actualizada", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Error al actualizar", Toast.LENGTH_SHORT).show()
                }
                citaEditando = null
            },
            onCancelar = { citaEditando = null }
        )
    }


    citaEliminar?.let { cita ->
        AlertDialog(
            onDismissRequest = { citaEliminar = null },
            title = { Text("Eliminar cita") },
            text = { Text("¿Deseas eliminar la cita de ${cita["nombre"]}?") },
            confirmButton = {
                TextButton(onClick = {
                    val ok = dbHelper.eliminarCita(cita["id"]!!.toInt())
                    if (ok) {
                        citas = dbHelper.obtenerCitas()
                        Toast.makeText(context, "Cita eliminada", Toast.LENGTH_SHORT).show()
                    }
                    citaEliminar = null
                }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { citaEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}

// ── Tarjeta individual de cita ──────────────────────────────────────────────
@Composable
fun TarjetaCita(
    cita: Map<String, String>,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Text(
                text = cita["nombre"] ?: "",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(text = "Tel: ${cita["telefono"]}", fontSize = 14.sp)
            Text(text = "Fecha: ${cita["fecha"]}", fontSize = 14.sp)
            Text(text = "Hora:  ${cita["hora"]}", fontSize = 14.sp)

            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onEditar) {
                    Icon(Icons.Default.Edit, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Editar")
                }
                Button(
                    onClick = onEliminar,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Eliminar")
                }
            }
        }
    }
}

// ── Diálogo de edición ───────────────────────────────────────────────────────
@Composable
fun DialogoEditar(
    cita: Map<String, String>,
    onConfirmar: (String, String, String, String) -> Unit,
    onCancelar: () -> Unit
) {
    val context = LocalContext.current
    val calendario = Calendar.getInstance()

    var nombre   by remember { mutableStateOf(cita["nombre"]   ?: "") }
    var telefono by remember { mutableStateOf(cita["telefono"] ?: "") }
    var fecha    by remember { mutableStateOf(cita["fecha"]    ?: "") }
    var hora     by remember { mutableStateOf(cita["hora"]     ?: "") }

    var errorNombre   by remember { mutableStateOf("") }
    var errorTelefono by remember { mutableStateOf("") }
    var errorFecha    by remember { mutableStateOf("") }
    var errorHora     by remember { mutableStateOf("") }

    val datePickerDialog = DatePickerDialog(
        context,
        { _, anio, mes, dia ->
            fecha = "%02d/%02d/%04d".format(dia, mes + 1, anio)
            errorFecha = ""
        },
        calendario.get(Calendar.YEAR),
        calendario.get(Calendar.MONTH),
        calendario.get(Calendar.DAY_OF_MONTH)
    ).apply { datePicker.minDate = System.currentTimeMillis() - 1000 }

    val timePickerDialog = TimePickerDialog(
        context,
        { _, h, m ->
            hora = "%02d:%02d".format(h, m)
            errorHora = ""
        },
        calendario.get(Calendar.HOUR_OF_DAY),
        calendario.get(Calendar.MINUTE),
        true
    )

    Dialog(onDismissRequest = onCancelar) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(20.dp)) {

                Text(
                    text = "Editar Cita",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it; errorNombre = "" },
                    label = { Text("Nombre") },
                    isError = errorNombre.isNotEmpty(),
                    supportingText = { if (errorNombre.isNotEmpty()) Text(errorNombre) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = telefono,
                    onValueChange = {
                        if (it.all { c -> c.isDigit() } && it.length <= 10) {
                            telefono = it; errorTelefono = ""
                        }
                    },
                    label = { Text("Teléfono") },
                    isError = errorTelefono.isNotEmpty(),
                    supportingText = { if (errorTelefono.isNotEmpty()) Text(errorTelefono) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = { datePickerDialog.show() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.CalendarToday, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (fecha.isEmpty()) "Seleccionar Fecha" else fecha)
                }
                if (errorFecha.isNotEmpty()) Text(errorFecha, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = { timePickerDialog.show() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.AccessTime, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (hora.isEmpty()) "Seleccionar Hora" else hora)
                }
                if (errorHora.isNotEmpty()) Text(errorHora, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(onClick = onCancelar, modifier = Modifier.weight(1f)) {
                        Text("Cancelar")
                    }
                    Button(
                        onClick = {
                            var valido = true
                            if (nombre.isBlank()) { errorNombre = "Campo requerido"; valido = false }
                            if (telefono.length != 10) { errorTelefono = "Debe tener 10 dígitos"; valido = false }
                            if (fecha.isEmpty()) { errorFecha = "Selecciona una fecha"; valido = false }
                            if (hora.isEmpty()) { errorHora = "Selecciona una hora"; valido = false }
                            if (valido) onConfirmar(nombre, telefono, fecha, hora)
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Guardar")
                    }
                }
            }
        }
    }
}