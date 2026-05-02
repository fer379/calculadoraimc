package com.example.calculadoraimc

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PantallaPrincipal()
        }
    }
}

@Composable
fun PantallaPrincipal() {
    // Declaramos las variables para nombre, peso y altura. rememberSaveable conserva los datos si la pantalla se recrea.
    var nombre by rememberSaveable { mutableStateOf("") }
    var peso by rememberSaveable { mutableStateOf("") }
    var altura by rememberSaveable { mutableStateOf("") }
    // Obtiene el contexto actual de la aplicación.
    val contexto = LocalContext.current

    // Creamos la columna principal con todos sus campos de texto y textos centrados dentro de ella.
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            // verticalScroll permite que de pueda desplazar la interfaz en caso de que no entre toda la información en la pantalla.
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Calculadora IMC",
            fontSize = 28.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        TextField(
            value = nombre,
            //onValueChange dice que cuando el campo cambie de valor, ese valor que tiene dentro va a ser nombre.
            onValueChange = { nombre = it },
            label = { Text("Nombre") }
        )

        Spacer(modifier = Modifier.height(8.dp))

        TextField(
            value = peso,
            onValueChange = { peso = it },
            label = { Text("Peso (kg)") }
        )

        Spacer(modifier = Modifier.height(8.dp))

        TextField(
            value = altura,
            onValueChange = { altura = it },
            label = { Text("Altura (m)") }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = {
            // Con este if comprobamos que el usuario haya escrito algo en todos los campos.
            // Si no lo hizo, pasa al else donde muestra un toast con el mensaje "Completar todos los campos."
            if (nombre.isNotBlank() && peso.isNotBlank() && altura.isNotBlank()) {
                // En este bloque try intentamos transformar los string de peso y altura a decimales.
                // Si se escribe alguna letra o algún otro caracter inválido el catch lo atrapa y se muestra un toast que dice "Datos inválidos."
                try {
                    val p = peso.toFloat()
                    val a = altura.toFloat()
                    // Fórmula que calcula el IMC.
                    val imc = p / (a * a)
                    // Si todo sale bien, se crea el intent para viajar a la segunda activity.
                    val intent = Intent(contexto, SegundaActivity::class.java)
                    // Empaquetamos el nombre y el resultado del IMC y los enviamos a la otra pantalla.
                    intent.putExtra("nombre", nombre)
                    intent.putExtra("imc", imc)
                    // Iniciamos la segunda activity.
                    contexto.startActivity(intent)
                } catch (e: Exception) {
                    Toast.makeText(contexto, "Datos inválidos", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(contexto, "Completar todos los campos", Toast.LENGTH_SHORT).show()
            }
        }) {
            Text("Calcular IMC")
        }
    }
}