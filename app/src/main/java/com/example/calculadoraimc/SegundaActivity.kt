package com.example.calculadoraimc

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Esta activity recibe los datos, los guarda y los muestra.
class SegundaActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Desempaquetamos el nombre y el IMC que enviamos desde la primera pantalla.
        val nombre = intent.getStringExtra("nombre") ?: ""
        val imcActual = intent.getFloatExtra("imc", 0f)

        // Sirve para guardar datos simples de forma persistente, creamos el archivo "HistorialIMC"
        val sharedPref = getSharedPreferences("HistorialIMC", Context.MODE_PRIVATE)
        // Abrimos el archivo que creamos arriba y buscamos un texto que guardamos bajo la etiqueta "datos".
        val historialGuardado = sharedPref.getString("datos", "") ?: ""

        // Inicializamos la variable felicitar en falso.
        var felicitar = false
        val listaHistorial = mutableListOf<Float>()

        // Este if nos dice que si el historial no está vacío, guarda los distintos valores en la variable partes
        // separados por comas.
        // Y después, por cada una de las partes que hay en partes, si no está vacía la variable,
        // Trata de convertir las partes a decimal y las agrega a listaHistorial, que son los últimos tres resultados
        // De IMC que se van a mostrar en la pantalla.
        if (historialGuardado.isNotEmpty()) {
            val partes = historialGuardado.split(",")
            for (p in partes) {
                if (p.isNotEmpty()) {
                    listaHistorial.add(p.toFloat())
                }
            }
            // Si listaHistorial no esta vacía, se va a guardar en la variable ultimoImc el ultimo elemento
            // de la lista.
            // Si el imcActual (que es el más reciente) es menor que el ultimoIImc, se felicita al usuario
            // por bajar de peso.
            if (listaHistorial.isNotEmpty()) {
                val ultimoImc = listaHistorial.last()
                if (imcActual < ultimoImc) {
                    felicitar = true
                }
            }
        }

        // Se agrega a listaHistorial el imcActual, que es el calculado más recientemente
        listaHistorial.add(imcActual)

        // Si el tamaño de listaHistorial es mayor a 3 (es decir, que tiene más de tres elementos),
        // se borra de la lista el imc calculado más antiguos, es decir, el que está guardado en el índice 0.
        if (listaHistorial.size > 3) {
            listaHistorial.removeAt(0)
        }

        // En la variable nuevoString vamos a ir pegando los distintos IMC uno por uno gracias al for
        // El for lo que hace es recorrer listaHistorial fijandose unicamente en los índices
        // Va a la posición i de la lista, toma el elemento de esa posición, lo transforma a texto
        // y lo agrega a nuevoString
        var nuevoString = ""
        for (i in listaHistorial.indices) {
            nuevoString += listaHistorial[i].toString()
            // La función de este if es agregar una coma después de agregar cada elemento a nuevoString
            // Si la posición actual en la que está no es la última, agrega una coma. Si es la última, no agrega.
            if (i < listaHistorial.size - 1) {
                nuevoString += ","
            }
        }

        // Este bloque guarda la información en la memoria del teléfono para que no se borre al cerrar la app
        // Creamos la variable editor, que tiene los permisos para hacer cambios
        // En editor.putString le indicamos al editor que es lo que vamos a guardar.
        // datos es el nombre del espoacio donde vamos a guardar la información, nuevoString es la variable que contiene
        // el texto con los IMC calculados. Con esto reemplazamos y sobreescribimos el historial viejo con el actualizado.
        // editor.apply guarda los cambios realizados.
        val editor = sharedPref.edit()
        editor.putString("datos", nuevoString)
        editor.apply()

        // En este bloque de código lo que hacemos es clasificar a la persona dependiendo del resultado
        // que haya dado el IMC. Dependiendo del valor que de nos va a decir que estamos en un bajo peso,
        // en un peso normal, con sobrepeso o con obesidad.
        var clasificacion = "Bajo peso"
        if (imcActual in 18.5..24.9) {
            clasificacion = "Normal"
        }
        if (imcActual in 25.0..29.9) {
            clasificacion = "Sobrepeso"
        }
        if (imcActual >= 30) {
            clasificacion = "Obesidad"
        }

        // Decimos que en este activity lo que se va a mostrar es la PantallaDos
        setContent {
            PantallaDos(nombre, imcActual, clasificacion, listaHistorial, felicitar)
        }
    }
}

// En esta pantalla se van a mostrar el nombre que ingresamos en la pantalla anterior, junto con su
// IMC obtenido, la clasificación obtenida, y la felicitación en caso de que haya bajado de peso.
// Además se va a ver el historial con los últimos IMC calculados.
@Composable
fun PantallaDos(nombre: String, imc: Float, clasificacion: String, historial: List<Float>, felicitar: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Imprime el texto con el nombre del usuario que ingresamos.
        Text(
            text = "Resultados para $nombre",
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Muestra el resultado de IMC obtenido por el usuario.
        Text(
            text = "Tu IMC es: $imc",
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Muestra la clasificación que le salió al usuario en base al resultado obtenido.
        Text(
            text = "Clasificación: $clasificacion",
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Si felicitar es true, se muestra ese texto por pantalla, debido a la reducción de peso del usuario.
        if (felicitar) {
            Text("¡Felicidades por tu nuevo IMC menor! Has bajado de peso.")
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Muestra cada resultado guardado en el historial (los últimos 3 calculados)
        Text("Últimos cálculos:")
        for (h in historial) {
            Text("$h")
        }
    }
}