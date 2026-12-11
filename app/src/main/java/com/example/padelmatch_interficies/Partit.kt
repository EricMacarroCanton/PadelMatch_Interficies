package com.example.padelmatch_interficies

import java.util.Date

data class Partit(
    val club: String,
    val horario: Date?,
    val plazas: String,
    val nivel: String,
    val estado: String,
    val posicion: String,
    val ciudad: String = "",
    val id: String = "",
    val id_usuari: String = "2"
)