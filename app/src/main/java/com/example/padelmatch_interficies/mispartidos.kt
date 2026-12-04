package com.example.padelmatch_interficies

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class mispartidos : AppCompatActivity() {

    private var llistaProximos: MutableList<Partit>? = null
    private var adapterProximos: MisPartidosAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mispartidos)

        val layoutFiltro = findViewById<LinearLayout>(R.id.layoutFiltro)
        layoutFiltro?.setOnClickListener {
            val intent = Intent(this, filtro::class.java)
            startActivity(intent)
        }

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavMenu)
        bottomNav?.selectedItemId = R.id.nav_mis_partidos
        bottomNav?.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_partidos -> {
                    val intent = Intent(this, pantalla_partits::class.java)
                    startActivity(intent)
                    finish()
                    true
                }
                R.id.nav_mis_partidos -> true
                R.id.nav_configuracion -> {
                    val intent = Intent(this, activity_settings::class.java)
                    startActivity(intent)
                    true
                }
                else -> false
            }
        }

        val recyclerProximos = findViewById<RecyclerView>(R.id.recyclerMisPartidosProximos)
        recyclerProximos.layoutManager = LinearLayoutManager(this)
        val listaInicial = mutableListOf(
            Partit(
                club = "Padel Indoor Badalona",
                horario = parseHorario("2026-12-03T20:00:00Z") ?: Date(),
                plazas = "Plazas 4/4",
                nivel = "NVL 4.0",
                estado = "INSCRITO",
                posicion = "Drive",
                ciudad = "Badalona",
                id = "1"
            )
        )
        val adaptador = MisPartidosAdapter(listaInicial)
        llistaProximos = listaInicial
        adapterProximos = adaptador
        recyclerProximos.adapter = adaptador

        val recyclerAnteriores = findViewById<RecyclerView>(R.id.recyclerMisPartidosAnteriores)
        recyclerAnteriores.layoutManager = LinearLayoutManager(this)
        val llistaAnteriores = mutableListOf(
            Partit(
                club = "BCN Padel Club",
                horario = parseHorario("2026-11-30T10:00:00Z") ?: Date(),
                plazas = "Plazas 4/4",
                nivel = "NVL 3.5",
                estado = "ACABADO",
                posicion = "Drive",
                ciudad = "Barcelona",
                id = "2"
            )
        )
        recyclerAnteriores.adapter = MisPartidosAdapter(llistaAnteriores)

        cargarPartidosNuevos()
    }

    override fun onResume() {
        super.onResume()
        cargarPartidosNuevos()
    }

    private fun cargarPartidosNuevos() {
        val lista = llistaProximos ?: return
        val adaptador = adapterProximos ?: return
        var hayCambios = false

        for (partido in PartitsLocalStore.partits) {
            val indexEnLista = lista.indexOfFirst { it.id == partido.id }
            if (indexEnLista != -1) {
                lista[indexEnLista] = partido
                hayCambios = true
            } else {
                lista.add(0, partido)
                hayCambios = true
            }
        }

        if (hayCambios) {
            adaptador.notifyDataSetChanged()
        }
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