package com.example.padelmatch_interficies

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.padelmatch_interficies.ViewModels.PartitsViewModel
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class pantalla_partits : AppCompatActivity() {

    private val partitsViewModel: PartitsViewModel by viewModels()
    private var llistaCompleta: MutableList<Partit>? = null
    private var adapter: PartitAdapter? = null
    private var searchView: SearchView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pantalla_partits)

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerPartits)
        recyclerView.layoutManager = LinearLayoutManager(this)

        val llistaInicial = mutableListOf(
            Partit(
                club = "Nick Padel Club",
                horario = parseHorario("2026-12-03T18:30:00Z") ?: Date(),
                plazas = "Plazas 4/4",
                nivel = "NVL 3.5",
                estado = "Confirmado",
                posicion = "Drive",
                ciudad = "Barcelona",
                id = "1"
            ),
            Partit(
                club = "FairPlay Padel Club",
                horario = parseHorario("2026-12-04T16:30:00Z") ?: Date(),
                plazas = "Plazas 3/4",
                nivel = "NVL 4.0",
                estado = "Pendiente",
                posicion = "Revés",
                ciudad = "Badalona",
                id = "2"
            )
        )

        val adaptador = PartitAdapter(llistaInicial.toMutableList())
        llistaCompleta = llistaInicial
        adapter = adaptador
        recyclerView.adapter = adaptador

        partitsViewModel.partitsFiltrats.observe(this) { llistaActualitzada ->
            val completa = llistaCompleta
            if (completa != null) {
                val idsFiltrats = llistaActualitzada.map { it.id }.toSet()
                val combinada = completa.filter { it.id in idsFiltrats }
                adaptador.actualitzarLlista(combinada)
            } else {
                adaptador.actualitzarLlista(llistaActualitzada)
            }
        }

        val layoutFiltro = findViewById<LinearLayout>(R.id.layoutFiltro)
        layoutFiltro?.setOnClickListener { vista ->
            val popupMenu = PopupMenu(this, vista)
            popupMenu.menu.add("Tots")
            popupMenu.menu.add("Avui")
            popupMenu.menu.add("Demà")
            popupMenu.menu.add("NVL 2.5")
            popupMenu.menu.add("NVL 3.5")
            popupMenu.menu.add("NVL 4.0")

            popupMenu.setOnMenuItemClickListener { itemSeleccionat ->
                val criteri = itemSeleccionat.title.toString()
                when (criteri) {
                    "Avui" -> partitsViewModel.filtrarPerData(true)
                    "Demà" -> partitsViewModel.filtrarPerData(false)
                    else -> partitsViewModel.filtrarPerNivell(criteri)
                }
                Toast.makeText(this, "Filtre aplicat: $criteri", Toast.LENGTH_SHORT).show()
                true
            }
            popupMenu.show()
        }

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavMenu)
        bottomNav?.selectedItemId = R.id.nav_partidos
        bottomNav?.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_partidos -> true
                R.id.nav_mis_partidos -> {
                    val intent = Intent(this, mispartidos::class.java)
                    startActivity(intent)
                    true
                }
                R.id.nav_configuracion -> {
                    val intent = Intent(this, activity_settings::class.java)
                    startActivity(intent)
                    true
                }
                else -> false
            }
        }

        val fabAddMatch = findViewById<FloatingActionButton>(R.id.fab_add_match)
        fabAddMatch?.setOnClickListener {
            val intent = Intent(this@pantalla_partits, activity_crearpartit::class.java)
            startActivity(intent)
        }

        val barraCerca = findViewById<SearchView>(R.id.barra_busqueda)
        searchView = barraCerca
        barraCerca?.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                actualitzarLlistaFiltrada(query)
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                actualitzarLlistaFiltrada(newText)
                return true
            }
        })

        sincronitzarPartitsLocals()
    }

    override fun onResume() {
        super.onResume()
        sincronitzarPartitsLocals()
    }

    private fun sincronitzarPartitsLocals() {
        val completa = llistaCompleta ?: return
        val adaptador = adapter ?: return
        var hiHaCanvis = false

        for (partit in PartitsLocalStore.partits) {
            val index = completa.indexOfFirst { it.id == partit.id }
            if (index != -1) {
                completa[index] = partit
                hiHaCanvis = true
            } else {
                completa.add(0, partit)
                hiHaCanvis = true
            }
        }

        if (hiHaCanvis) {
            val textCerca = searchView?.query?.toString()
            if (!textCerca.isNullOrBlank()) {
                actualitzarLlistaFiltrada(textCerca)
            } else {
                adaptador.actualitzarDades(completa.toMutableList())
            }
        }
    }

    fun actualitzarLlistaFiltrada(consulta: String?) {
        val completa = llistaCompleta ?: return
        val adaptador = adapter ?: return
        val llistaFiltrada = completa.cercarClubCiutat(consulta)
        adaptador.actualitzarDades(llistaFiltrada)
    }

    private fun parseHorario(text: String): Date? {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
            sdf.parse(text)
        } catch (_: Exception) {
            null
        }
    }
}