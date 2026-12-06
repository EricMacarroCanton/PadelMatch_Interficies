package com.example.padelmatch_interficies

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.padelmatch_interficies.ViewModels.PartitsViewModel
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class pantalla_partits : AppCompatActivity() {

    private val partitsViewModel: PartitsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pantalla_partits)

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerPartits)
        recyclerView.layoutManager = LinearLayoutManager(this)
        val adapter = PartitAdapter(mutableListOf())
        recyclerView.adapter = adapter

        partitsViewModel.partitsFiltrats.observe(this) { llistaActualitzada ->
            adapter.actualitzarLlista(llistaActualitzada)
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
    }
}