package com.example.s03_pract.service

import com.example.s03_pract.entities.pokemon
import retrofit2.Call
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {

    //https://pokeapi.co/api/v2/pokemon
    @GET("pokemon")
    suspend fun getPokemon(): PokemonListResponse

    //https://pokeapi.co/api/v2/pokemon/1
    @GET("pokemon/{id}")
    suspend fun findPokemonById(@Path("id") id: Int): pokemon

    data class PokemonListResponse(
        val results: List<pokemon>
    )

}