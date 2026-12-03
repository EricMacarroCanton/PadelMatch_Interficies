package com.example.padelmatch_interficies

import java.util.Date
import java.util.concurrent.atomic.AtomicLong

private val comptadorId = AtomicLong(1L)

data class Partit(
    val club: String,
    val horario: Date?,
    val plazas: String,
    val nivel: String,
    val estado: String,
    val posicion: String,
    val ciudad: String = "",
    val id: Long = comptadorId.getAndIncrement()
)