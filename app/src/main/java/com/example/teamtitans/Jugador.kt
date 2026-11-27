package com.example.teamtitans

import androidx.annotation.DrawableRes

data class Jugador(
    val id: Int,
    val nombre: String,
    val nickname: String,
    val rol: String,
    @DrawableRes val imagen: Int = R.drawable.jugador_1
)
