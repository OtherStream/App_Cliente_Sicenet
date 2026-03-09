package com.example.clientesicenet

import android.content.ContentResolver
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    ClientScreen(contentResolver)
                }
            }
        }
    }
}

@Composable
fun ClientScreen(contentResolver: ContentResolver) {
    var resultados by remember { mutableStateOf<List<String>>(emptyList()) }
    var errorMessage by remember { mutableStateOf("") }

    // URIs del Provider de la app de SICENET
    val uriKardex = Uri.parse("content://com.example.sicenet_authprofile.provider/kardex")
    val uriCarga = Uri.parse("content://com.example.sicenet_authprofile.provider/carga_academica")

    Column(modifier = Modifier.padding(16.dp)) {
        Text("Lector de SICENET (Cliente)", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            Button(onClick = {
                try {
                    resultados = consultarProvider(contentResolver, uriKardex, "materia", "calificacion")
                    errorMessage = ""
                } catch (e: SecurityException) {
                    errorMessage = "Error de permisos: No tienes acceso de lectura."
                } catch (e: Exception) {
                    errorMessage = "Error: Asegúrate de que la app principal esté instalada."
                }
            }) {
                Text("Leer Kardex")
            }

            Button(onClick = {
                try {
                    resultados = consultarProvider(contentResolver, uriCarga, "materia", "docente")
                    errorMessage = ""
                } catch (e: SecurityException) {
                    errorMessage = "Error de permisos: No tienes acceso de lectura."
                } catch (e: Exception) {
                    errorMessage = "Error: Asegúrate de que la app principal esté instalada."
                }
            }) {
                Text("Leer Carga")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (errorMessage.isNotEmpty()) {
            Text(errorMessage, color = MaterialTheme.colorScheme.error)
        } else {
            LazyColumn {
                items(resultados) { item ->
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Text(item, modifier = Modifier.padding(16.dp))
                    }
                }
            }
        }
    }
}

// Hace la consulta
fun consultarProvider(contentResolver: ContentResolver, uri: Uri, columna1: String, columna2: String): List<String> {
    val lista = mutableListOf<String>()

    // Hace la petición
    val cursor = contentResolver.query(uri, null, null, null, null)

    cursor?.use {
        val indexCol1 = it.getColumnIndex(columna1)
        val indexCol2 = it.getColumnIndex(columna2)

        while (it.moveToNext()) {
            val dato1 = if (indexCol1 != -1) it.getString(indexCol1) else "Desconocido"
            val dato2 = if (indexCol2 != -1) it.getString(indexCol2) else "Desconocido"
            lista.add("$dato1 - $dato2")
        }
    }

    if (lista.isEmpty()) {
        lista.add("La base de datos está vacía. Inicia sesión en la app principal primero.")
    }

    return lista
}