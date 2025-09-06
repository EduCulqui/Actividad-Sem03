package com.example.s03_pract.entities

import com.google.gson.annotations.SerializedName

data class pokemon(
    val id: Int,
    val name: String,
    val sprites: Sprites
)

data class Sprites(
    val front_default: String
)
