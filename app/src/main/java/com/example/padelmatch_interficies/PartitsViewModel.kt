package com.example.padelmatch_interficies.ViewModels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.padelmatch_interficies.Partit

class PartitsViewModel : ViewModel() {

    private val llistaCompleta = mutableListOf<Partit>()

    private val _partitsFiltrats = MutableLiveData<List<Partit>>()
    val partitsFiltrats: LiveData<List<Partit>> = _partitsFiltrats

    init {
        carregarDadesInicials()
    }

    private fun carregarDadesInicials() {
        llistaCompleta.addAll(
            listOf(
                Partit("Nick Padel Club", "AVUI · 18:30–20:00", "Places · 3/4", "NVL 2.5", "Obert", "Revés"),
                Partit("Vall Parc", "AVUI · 19:30–21:00", "Places · 3/4", "NVL 4.0", "Obert", "Drive"),
                Partit("FairPlay Padel Club", "DEMÀ · 16:00–17:00", "Places · 2/4", "NVL 3.5", "Obert", "Qualsevol"),
                Partit("Aurial Padel Cornellà", "DEMÀ · 18:00–19:30", "Places · 1/4", "NVL 2.5", "Obert", "Drive")
            )
        )
        _partitsFiltrats.value = llistaCompleta.toList()
    }

    fun filtrarPerNivell(nivellSeleccionat: String) {
        if (nivellSeleccionat.equals("Tots", ignoreCase = true)) {
            _partitsFiltrats.value = llistaCompleta.toList()
        } else {
            _partitsFiltrats.value = llistaCompleta.filter { partit ->
                partit.nivel.equals(nivellSeleccionat, ignoreCase = true)
            }
        }
    }

    fun afegirPartit(nouPartit: Partit) {
        llistaCompleta.add(nouPartit)
        _partitsFiltrats.value = llistaCompleta.toList()
    }

    fun eliminarPartit(partit: Partit) {
        llistaCompleta.remove(partit)
        _partitsFiltrats.value = llistaCompleta.toList()
    }
}