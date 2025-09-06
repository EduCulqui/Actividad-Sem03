package com.example.s03_pract

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.s03_pract.entities.pokemon
import com.example.s03_pract.service.ApiService
import com.example.s03_pract.ui.theme.S03_practTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class PokeMain : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            S03_practTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    ListaPokemon(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun ListaPokemon(modifier: Modifier = Modifier) {
    val retrofit = Retrofit.Builder()
        .baseUrl("https://pokeapi.co/api/v2/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val apiService = retrofit.create(ApiService::class.java)

    var isLoading by remember { mutableStateOf(false) }
    var hasNetworkError by remember { mutableStateOf(false) }
    var pokemons by remember { mutableStateOf(listOf<pokemon>()) }
    var nextId by remember { mutableStateOf(1) } // empezamos con el 1er Pokémon

    Column(modifier = modifier.fillMaxSize()) {

        Button(
            onClick = {
                isLoading = true
                hasNetworkError = false
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        // Obtiene un Pokémon por ID
                        val nuevo = apiService.findPokemonById(nextId)
                        withContext(Dispatchers.Main) {
                            pokemons = pokemons + nuevo
                            nextId++ // siguiente Pokémon en cada clic
                        }
                    } catch (e: Exception) {
                        withContext(Dispatchers.Main) {
                            hasNetworkError = true
                            Log.e("MAIN_APP", e.toString())
                        }
                    } finally {
                        withContext(Dispatchers.Main) {
                            isLoading = false
                        }
                    }
                }
            },
            modifier = Modifier.padding(8.dp)
        ) {
            Text(text = "Añadir Pokémon")
        }

        if (hasNetworkError) {
            Text(
                text = "Error al obtener Pokémon 😢",
                modifier = Modifier.padding(8.dp)
            )
        }

        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier
                    .padding(8.dp)
                    .align(Alignment.CenterHorizontally)
            )
        }

        LazyColumn(modifier = Modifier.fillMaxWidth()) {
            items(pokemons.size) { index ->
                val poke = pokemons[index]
                Column(modifier = Modifier.padding(8.dp)) {
                    Text(
                        text = poke.name,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "URL: https://pokeapi.co/api/v2/pokemon/${poke.id}/",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Divider()
            }
        }

    }
}
