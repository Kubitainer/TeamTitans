package com.example.teamtitans

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.teamtitans.ui.theme.TeamTitansTheme
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TeamTitansTheme {
                PantallaEquipo()
            }
        }
    }
}

@Composable
fun TarjetaJugador(jugador: Jugador, onEliminar: () -> Unit = {}, onEditar: () -> Unit = {}) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {

        Image(
            painter = painterResource(id = jugador.imagen),
            contentDescription = jugador.nombre,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(80.dp)
                .align(Alignment.CenterVertically)
                .clip(CircleShape)
        )
        Column(
            modifier = Modifier.padding(start = 16.dp)
        ) {
            Text(
                text = jugador.nickname,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(text = jugador.nombre)
            Text(text = jugador.rol)
            Row {
                TextButton(onClick = onEditar) {
                    Text("Editar")
                }
                TextButton(onClick = onEliminar) {
                    Text("Eliminar")
                }
            }

        }
    }
}

@Composable
fun PantallaEquipo() {
    val jugadores = remember {
        mutableStateListOf(
            Jugador(1, "Alejandro Ruiz", "AlexPro", "Atacante", R.drawable.jugador_1),
            Jugador(2, "Sergio Navarro", "ShadowX", "Defensor", R.drawable.jugador_2),
            Jugador(3, "David Torres", "Destroyer", "Atacante", R.drawable.jugador_3),
            Jugador(4, "Marta García", "MartaGG", "Soporte", R.drawable.jugador_4),
            Jugador(5, "Laura Sánchez", "NovaStar", "Soporte", R.drawable.jugador_5),
        )
    }
    var jugadorAEliminar by remember { mutableStateOf<Jugador?>(null) }
    var jugadorAEditar by remember { mutableStateOf<Jugador?>(null) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .background(Color(0xFFADD8E6)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "TEAM TITANS",
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(top = 16.dp)
        )

        HorizontalDivider(
            thickness = 4.dp,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                FormularioJugador { nombre, nickname, rol ->
                    val nuevoId = (jugadores.maxOfOrNull { it.id } ?: 0) + 1
                    jugadores.add(Jugador(nuevoId, nombre, nickname, rol))
                }

                HorizontalDivider(
                    thickness = 4.dp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
            items(
                jugadores, key = { it.id }) { jugador ->
                TarjetaJugador(jugador, onEliminar = {jugadorAEliminar = jugador}, onEditar = {jugadorAEditar = jugador})
                HorizontalDivider(
                    thickness = 2.dp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }

    }
    jugadorAEliminar?.let { jugador ->
        AlertDialog(
            onDismissRequest = { jugadorAEliminar = null },
            text = { Text("¿Estás seguro de que deseas eliminar a ${jugador.nickname}?") },
            confirmButton = {
                TextButton(onClick = {
                    jugadores.remove(jugador)
                    jugadorAEliminar = null
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { jugadorAEliminar = null }) { Text("Cancelar") }
            }
        )
    }
    jugadorAEditar?.let { jugador ->
        DialogoEditar(
            jugador = jugador,
            onGuardar = { actualizado ->
                val posicion = jugadores.indexOfFirst { it.id == actualizado.id }
                jugadores[posicion] = actualizado
                jugadorAEditar = null
            },
            onCancelar = { jugadorAEditar = null }
        )
    }
}

@Composable
fun FormularioJugador(onAnadir: (String, String, String) -> Unit) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var nickname by rememberSaveable { mutableStateOf("") }
    var rol by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier.padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre") },
            singleLine = true
        )
        OutlinedTextField(
            value = nickname,
            onValueChange = { nickname = it },
            label = { Text("Nickname") },
            singleLine = true
        )
        OutlinedTextField(
            value = rol,
            onValueChange = { rol = it },
            label = { Text("Rol") },
            singleLine = true
        )
        if (error) {
            Text("Rellena todos los campos", color = MaterialTheme.colorScheme.error)
        }
        Button(onClick = {
            if (nombre.isBlank() || nickname.isBlank() || rol.isBlank()) {
                error = true
            } else {
                onAnadir(nombre, nickname, rol)
                error = false
                nombre = ""
                nickname = ""
                rol = ""
            }
        }) {
            Text("Añadir jugador")
        }
    }
}

@Composable
fun DialogoEditar(jugador: Jugador, onGuardar: (Jugador) -> Unit, onCancelar: () -> Unit) {
    var nombre by rememberSaveable { mutableStateOf(jugador.nombre) }
    var nickname by rememberSaveable { mutableStateOf(jugador.nickname) }
    var rol by rememberSaveable { mutableStateOf(jugador.rol) }
    var error by rememberSaveable { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text("Editar jugador") },
        text = {
            Column {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = nickname,
                    onValueChange = { nickname = it },
                    label = { Text("Nickname") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = rol,
                    onValueChange = { rol = it },
                    label = { Text("Rol") },
                    singleLine = true
                )
                if (error) {
                    Text("Rellena todos los campos", color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (nombre.isBlank() || nickname.isBlank() || rol.isBlank()) {
                    error = true
                } else {
                    onGuardar(jugador.copy(nombre = nombre, nickname = nickname, rol = rol))
                }
            }) { Text("Guardar") }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) { Text("Cancelar") }
        }
    )
}


@Preview(showBackground = true)
@Composable
fun JugadorPreview() {
    TarjetaJugador(Jugador(1, "Alejandro Ruiz", "AlexPro", "Atacante"))
}