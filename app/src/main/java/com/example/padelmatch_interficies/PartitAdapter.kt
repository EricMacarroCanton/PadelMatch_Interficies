package com.example.padelmatch_interficies

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Locale

class PartitAdapter(
    private val llistaPartits: MutableList<Partit>,
    private val onUnirseClick: (Partit) -> Unit,
    private val onEliminarClick: (Partit) -> Unit = {}
) : RecyclerView.Adapter<PartitAdapter.PartitViewHolder>() {

    private val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    class PartitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtNomClub: TextView = itemView.findViewById(R.id.txt_nom_club)
        val txtDataHora: TextView = itemView.findViewById(R.id.txt_data_hora)
        val txtPlazas: TextView = itemView.findViewById(R.id.txt_plazas)
        val txtNivel: TextView = itemView.findViewById(R.id.txt_nivel)
        val btnEdit: Button = itemView.findViewById(R.id.btn_edit)
        val txtPosicion: TextView = itemView.findViewById(R.id.txt_posicion)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PartitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.activity_item_partit, parent, false)
        return PartitViewHolder(view)
    }

    override fun onBindViewHolder(holder: PartitViewHolder, position: Int) {
        val partit = llistaPartits[position]
        holder.txtNomClub.text = partit.club
        holder.txtDataHora.text = partit.horario?.let { dateFormat.format(it) } ?: "Sense data"
        holder.txtNivel.text = partit.nivel
        holder.txtPlazas.text = partit.plazas
        holder.txtPosicion.text = "Posición ${partit.posicion}"

        holder.btnEdit.setOnClickListener {
            val pos = holder.bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION) {
                val partitSeleccionat = llistaPartits[pos]
                Log.d("PadelMatchDebug", "Uniendo al partido en posición $pos: ${partitSeleccionat.club}")
                onUnirseClick(partitSeleccionat)
            }
        }

        holder.itemView.setOnLongClickListener {
            val pos = holder.bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION) {
                val partitSeleccionat = llistaPartits[pos]
                Log.d("PadelMatchDebug", "Eliminando partido en posición $pos: ${partitSeleccionat.club}")
                onEliminarClick(partitSeleccionat)
            }
            true
        }
    }

    override fun getItemCount(): Int = llistaPartits.size

    fun afegirPartit(nouPartit: Partit) {
        llistaPartits.add(nouPartit)
        notifyItemInserted(llistaPartits.size - 1)
        Log.d("PadelMatchDebug", "Nou partit afegit: ${nouPartit.club}")
    }

    fun actualitzarLlista(novaLlista: List<Partit>) {
        llistaPartits.clear()
        llistaPartits.addAll(novaLlista)
        notifyDataSetChanged()
    }

    fun actualitzarDades(novaLlista: List<Partit>) {
        actualitzarLlista(novaLlista)
    }
}