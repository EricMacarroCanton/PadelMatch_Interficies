package com.example.padelmatch_interficies

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class pantalla_partits : AppCompatActivity() {
    private lateinit var llistaCompleta: MutableList<Partit>
    private lateinit var adapter: PartitAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pantalla_partits)

        val layoutFiltro = findViewById<LinearLayout>(R.id.layoutFiltro)
        layoutFiltro?.setOnClickListener {
            val intent = Intent(this, filtro::class.java)
            startActivity(intent)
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

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerPartits)
        recyclerView.layoutManager = LinearLayoutManager(this)

        llistaCompleta = mutableListOf(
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

        adapter = PartitAdapter(llistaCompleta.toMutableList())
        recyclerView.adapter = adapter

        val searchView = findViewById<SearchView>(R.id.barra_busqueda)
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                actualitzarLlistaFiltrada(query)
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                actualitzarLlistaFiltrada(newText)
                return true
            }
        })
    }

    fun actualitzarLlistaFiltrada(consulta: String?) {
        val llistaFiltrada = llistaCompleta.cercarClubCiutat(consulta)
        adapter.actualitzarDades(llistaFiltrada)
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