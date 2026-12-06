package com.example.padelmatch_interficies.ViewModels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.padelmatch_interficies.Partit
import com.example.padelmatch_interficies.cercarClubCiutat
import com.example.padelmatch_interficies.filtrarPer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PartitsViewModel : ViewModel() {

    private val llistaCompleta = mutableListOf<Partit>()
    private var filtreNivell: String? = null
    private var filtrePosicio: String? = null
    private var filtreClubCiutat: String? = null
    private var filtreEsAvui: Boolean? = null

    private val _partitsFiltrats = MutableLiveData<List<Partit>>()
    val partitsFiltrats: LiveData<List<Partit>> = _partitsFiltrats

    init {
        carregarDadesInicials()
    }

    private fun carregarDadesInicials() {
        val avui = Date()
        val dema = Date(avui.time + 86_400_000L)

        llistaCompleta.addAll(
            listOf(
                Partit("Nick Padel Club", avui, "Plazas 3/4", "NVL 2.5", "Obert", "Revés", "Barcelona", "1"),
                Partit("Vall Parc", avui, "Plazas 3/4", "NVL 4.0", "Obert", "Drive", "Barcelona", "2"),
                Partit("FairPlay Padel Club", dema, "Plazas 2/4", "NVL 3.5", "Obert", "Cualquiera", "Barcelona", "3"),
                Partit("Aurial Padel Cornellà", dema, "Plazas 1/4", "NVL 2.5", "Obert", "Drive", "Cornellà", "4")
            )
        )
        actualitza()
    }

    fun filtrarPerNivell(nivellSeleccionat: String) {
        filtreNivell = if (nivellSeleccionat.equals("Tots", ignoreCase = true)) {
            null
        } else {
            nivellSeleccionat
        }
        actualitza()
    }

    fun filtrarPerData(esAvui: Boolean) {
        filtreEsAvui = esAvui
        actualitza()
    }

    fun aplicarCercaClubCiutat(consulta: String?) {
        filtreClubCiutat = consulta
        actualitza()
    }

    fun afegirPartit(nouPartit: Partit) {
        val index = llistaCompleta.indexOfFirst { it.id == nouPartit.id }
        if (index != -1) {
            llistaCompleta[index] = nouPartit
        } else {
            llistaCompleta.add(0, nouPartit)
        }
        actualitza()
    }

    fun eliminarPartit(partit: Partit) {
        llistaCompleta.removeAll { it.id == partit.id }
        actualitza()
    }

    private fun actualitza() {
        val formatDia = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val ara = Date()

        val resultat = llistaCompleta
            .filtrarPer(filtreNivell, filtrePosicio)
            .cercarClubCiutat(filtreClubCiutat)
            .filter { partit ->
                val esAvui = filtreEsAvui ?: return@filter true
                val dataObjectiu = if (esAvui) ara else Date(ara.time + 86_400_000L)
                partit.horario != null && formatDia.format(partit.horario) == formatDia.format(dataObjectiu)
            }

        _partitsFiltrats.value = resultat
    }
}