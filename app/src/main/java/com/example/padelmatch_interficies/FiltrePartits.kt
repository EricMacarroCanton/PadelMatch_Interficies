package com.example.padelmatch_interficies

fun List<Partit>.filtrarPer(nivell: String?, posicio: String?): List<Partit> =
    this.filter { nivell.isNullOrBlank() || it.nivel.equals(nivell, ignoreCase = true) }
        .filter { posicio.isNullOrBlank() || it.posicion.equals(posicio, ignoreCase = true) }

fun List<Partit>.cercarClubCiutat(consulta: String?): List<Partit> {
    val text = consulta?.trim().orEmpty()
    if (text.isEmpty()) return this

    return this.filter { partit ->
        partit.club.contains(text, ignoreCase = true) ||
                partit.ciudad.contains(text, ignoreCase = true)
    }
}