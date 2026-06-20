package com.example.citasmedicas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle

@Composable
fun PantallaDatos(navController: NavController) {

    var nombre   by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }

    var errorNombre   by remember { mutableStateOf("") }
    var errorTelefono by remember { mutableStateOf("") }

    val context = LocalContext.current

    var mensajeDelDia by remember {
        mutableStateOf("Cargando mensaje del día...")
    }

    LaunchedEffect(Unit) {
        obtenerMensajeDelDia(context) { resultado ->
            mensajeDelDia = resultado
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Agendar Cita Médica",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Ingresa tus datos personales",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "\"$mensajeDelDia\"",
            fontStyle = FontStyle.Italic,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = nombre,
            onValueChange = {
                nombre = it
                errorNombre = ""
            },
            label = { Text("Nombre completo") },
            isError = errorNombre.isNotEmpty(),
            supportingText = {
                if (errorNombre.isNotEmpty()) Text(errorNombre, color = MaterialTheme.colorScheme.error)
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = telefono,
            onValueChange = {

                if (it.all { c -> c.isDigit() } && it.length <= 10) {
                    telefono = it
                    errorTelefono = ""
                }
            },
            label = { Text("Número de teléfono") },
            isError = errorTelefono.isNotEmpty(),
            supportingText = {
                if (errorTelefono.isNotEmpty()) {
                    Text(errorTelefono, color = MaterialTheme.colorScheme.error)
                } else {
                    Text("${telefono.length}/10 dígitos")
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                var valido = true

                if (nombre.isBlank()) {
                    errorNombre = "El nombre no puede estar vacío"
                    valido = false
                }

                if (telefono.length != 10) {
                    errorTelefono = "El teléfono debe tener exactamente 10 dígitos"
                    valido = false
                }

                if (valido) {
                    navController.navigate("pantalla_fecha/$nombre/$telefono")
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text("Continuar", fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = { navController.navigate("pantalla_lista") },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text("Ver Citas Agendadas", fontSize = 16.sp)
        }
    }
}