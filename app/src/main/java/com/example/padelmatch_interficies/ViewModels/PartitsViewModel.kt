package com.example.padelmatch_interficies.ViewModels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.padelmatch_interficies.Partit
import com.example.padelmatch_interficies.RetrofitClient
import com.example.padelmatch_interficies.cercarClubCiutat
import com.example.padelmatch_interficies.filtrarPer
import kotlinx.coroutines.launch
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

    private val _errorCarrega = MutableLiveData<String?>()
    val errorCarrega: LiveData<String?> = _errorCarrega

    init {
        carregarPartitsServidor()
    }

    fun carregarPartitsServidor() {
        viewModelScope.launch {
            try {
                val partitsRemots = RetrofitClient.api.getPartits()
                llistaCompleta.clear()
                llistaCompleta.addAll(partitsRemots)
                _errorCarrega.value = null
                actualitza()
            } catch (e: Exception) {
                _errorCarrega.value = e.message ?: "Error carregant els partits"
            }
        }
    }

    fun unirAUnPartit(
        partit: Partit,
        onCompletat: (Partit) -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                val partitActualitzat = partit.copy(id_usuari = "1")
                val resposta = RetrofitClient.api.actualitzarPartit(
                    partitActualitzat.id,
                    partitActualitzat
                )
                val index = llistaCompleta.indexOfFirst { it.id == resposta.id }
                if (index != -1) {
                    llistaCompleta[index] = resposta
                }
                _errorCarrega.value = null
                actualitza()
                onCompletat(resposta)
            } catch (e: Exception) {
                val missatge = e.message ?: "Error unint-se al partit"
                _errorCarrega.value = missatge
                onError(missatge)
            }
        }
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

    fun eliminarPartit(
        partit: Partit,
        onCompletat: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        if (partit.id.isBlank()) {
            onError("Error: el partit no té un ID vàlid")
            return
        }

        viewModelScope.launch {
            try {
                RetrofitClient.api.eliminarPartit(partit.id)
                llistaCompleta.removeAll { it.id == partit.id }
                _errorCarrega.value = null
                actualitza()
                onCompletat()
            } catch (e: Exception) {
                val missatge = e.message ?: "Error eliminant el partit"
                _errorCarrega.value = missatge
                onError(missatge)
            }
        }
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