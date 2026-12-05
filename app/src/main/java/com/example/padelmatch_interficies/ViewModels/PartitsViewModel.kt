package com.example.padelmatch_interficies.ViewModels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.padelmatch_interficies.Partit
import java.util.Date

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
                Partit("Nick Padel Club", Date(), "Places · 3/4", "NVL 2.5", "Obert", "Revés", "Barcelona"),
                Partit("Vall Parc", Date(), "Places · 3/4", "NVL 4.0", "Obert", "Drive", "Barcelona"),
                Partit("FairPlay Padel Club", Date(), "Places · 2/4", "NVL 3.5", "Obert", "Qualsevol", "Barcelona"),
                Partit("Aurial Padel Cornellà", Date(), "Places · 1/4", "NVL 2.5", "Obert", "Drive", "Cornellà")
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