package com.example.padelmatch_interficies

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.padelmatch_interficies.ViewModels.PartitsViewModel
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class pantalla_partits : AppCompatActivity() {

    private val partitsViewModel: PartitsViewModel by viewModels()
    private var adapter: PartitAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pantalla_partits)

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerPartits)
        recyclerView.layoutManager = LinearLayoutManager(this)

        val adaptador = PartitAdapter(
            llistaPartits = mutableListOf(),
            onUnirseClick = { partitSeleccionat ->
                partitsViewModel.unirAUnPartit(
                    partit = partitSeleccionat,
                    onCompletat = {
                        Toast.makeText(
                            this,
                            "T'has unit a ${partitSeleccionat.club}",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    onError = { missatgeError ->
                        Toast.makeText(this, missatgeError, Toast.LENGTH_SHORT).show()
                    }
                )
            },
            onEliminarClick = { partitSeleccionat ->
                AlertDialog.Builder(this)
                    .setTitle("Eliminar partit")
                    .setMessage("Vols eliminar el partit a ${partitSeleccionat.club}?")
                    .setPositiveButton("Eliminar") { _, _ ->
                        partitsViewModel.eliminarPartit(
                            partit = partitSeleccionat,
                            onCompletat = {
                                Toast.makeText(
                                    this,
                                    "Partit eliminat correctament",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            onError = { missatgeError ->
                                Toast.makeText(this, missatgeError, Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                    .setNegativeButton("Cancel·lar", null)
                    .show()
            }
        )
        adapter = adaptador
        recyclerView.adapter = adaptador

        partitsViewModel.partitsFiltrats.observe(this) { llistaActualitzada ->
            adaptador.actualitzarLlista(llistaActualitzada)
        }

        partitsViewModel.errorCarrega.observe(this) { missatgeError ->
            if (missatgeError != null) {
                Toast.makeText(this, missatgeError, Toast.LENGTH_SHORT).show()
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
        barraCerca?.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                partitsViewModel.aplicarCercaClubCiutat(query)
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                partitsViewModel.aplicarCercaClubCiutat(newText)
                return true
            }
        })
    }

    override fun onResume() {
        super.onResume()
        partitsViewModel.carregarPartitsServidor()
    }
}