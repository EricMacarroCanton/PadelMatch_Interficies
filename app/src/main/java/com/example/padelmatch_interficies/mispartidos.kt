package com.example.padelmatch_interficies


import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.launch
import java.util.Date


class mispartidos : AppCompatActivity() {


    private var adapterProximos: MisPartidosAdapter? = null
    private var adapterAnteriores: MisPartidosAdapter? = null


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
        val adaptadorProximos = MisPartidosAdapter(mutableListOf()) { partit, _ ->
            eliminarPartitServidor(partit)
        }
        adapterProximos = adaptadorProximos
        recyclerProximos.adapter = adaptadorProximos


        val recyclerAnteriores = findViewById<RecyclerView>(R.id.recyclerMisPartidosAnteriores)
        recyclerAnteriores.layoutManager = LinearLayoutManager(this)
        val adaptadorAnteriores = MisPartidosAdapter(mutableListOf()) { partit, _ ->
            eliminarPartitServidor(partit)
        }
        adapterAnteriores = adaptadorAnteriores
        recyclerAnteriores.adapter = adaptadorAnteriores


        carregarMeusPartits()
    }


    override fun onResume() {
        super.onResume()
        carregarMeusPartits()
    }


    private fun carregarMeusPartits() {
        lifecycleScope.launch {
            try {
                val totsElsPartits = RetrofitClient.api.getPartits()
                val meusPartits = totsElsPartits.filter { it.id_usuari == "1" }


                val ara = Date()
                val proxims = meusPartits.filter { partit ->
                    !partit.estado.equals("ACABADO", ignoreCase = true) &&
                            (partit.horario == null || !partit.horario.before(ara))
                }.toMutableList()


                val anteriors = meusPartits.filter { partit ->
                    partit.estado.equals("ACABADO", ignoreCase = true) ||
                            (partit.horario != null && partit.horario.before(ara))
                }.toMutableList()


                adapterProximos?.actualitzarDades(proxims)
                adapterAnteriores?.actualitzarDades(anteriors)
            } catch (e: Exception) {
                Toast.makeText(
                    this@mispartidos,
                    e.message ?: "Error carregant els meus partits",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }


    private fun eliminarPartitServidor(partit: Partit) {
        lifecycleScope.launch {
            try {
                RetrofitClient.api.eliminarPartit(partit.id)
                PartitsLocalStore.partits.removeAll { it.id == partit.id }
                carregarMeusPartits()
                Toast.makeText(
                    this@mispartidos,
                    "Partido cancelado: ${partit.club}",
                    Toast.LENGTH_SHORT
                ).show()
            } catch (e: Exception) {
                Toast.makeText(
                    this@mispartidos,
                    e.message ?: "Error eliminant el partit",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}