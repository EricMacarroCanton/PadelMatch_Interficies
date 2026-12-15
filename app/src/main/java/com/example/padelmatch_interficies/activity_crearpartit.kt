package com.example.padelmatch_interficies

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.slider.Slider
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

object PartitsLocalStore {
    val partits = mutableListOf<Partit>()
}

class activity_crearpartit : AppCompatActivity() {

    private val calendarSeleccionat = Calendar.getInstance()
    private var teDataSeleccionada = false
    private var teHoraSeleccionada = false

    private var esModoEdicio = false
    private var idEditant = ""
    private var placesOriginal = "Plazas 1/4"
    private var estatOriginal = "Obert"
    private var ciutatOriginal = ""
    private var idUsuariOriginal = "1"

    private val dateFormatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    private val timeFormatter = SimpleDateFormat("HH:mm", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_crearpartit)

        val etClub = findViewById<TextInputEditText>(R.id.etClub)
        val etDate = findViewById<TextInputEditText>(R.id.etDate)
        val etTime = findViewById<TextInputEditText>(R.id.etTime)
        val sliderSkillLevel = findViewById<Slider>(R.id.sliderSkillLevel)
        val rgPosition = findViewById<RadioGroup>(R.id.rgPosition)
        val etPrice = findViewById<TextInputEditText>(R.id.etPrice)

        val btnBack = findViewById<ImageButton>(R.id.btnBack)
        val btnCancel = findViewById<Button>(R.id.btnCancel)
        val btnSaveMatch = findViewById<Button>(R.id.btnSaveMatch)

        carregarDadesEdicio(etClub, etDate, etTime, sliderSkillLevel, rgPosition)

        etDate.setOnClickListener { mostrarDatePicker(etDate) }
        etTime.setOnClickListener { mostrarTimePicker(etTime) }

        btnBack.setOnClickListener {
            setResult(RESULT_CANCELED)
            finish()
        }

        btnCancel.setOnClickListener {
            setResult(RESULT_CANCELED)
            finish()
        }

        btnSaveMatch.setOnClickListener {
            guardarPartit(etClub, etDate, etTime, sliderSkillLevel, rgPosition, etPrice)
        }
    }

    private fun carregarDadesEdicio(
        etClub: TextInputEditText,
        etDate: TextInputEditText,
        etTime: TextInputEditText,
        sliderSkillLevel: Slider,
        rgPosition: RadioGroup
    ) {
        esModoEdicio = intent.getBooleanExtra("modo_edicio", false)
        if (!esModoEdicio) {
            return
        }

        idEditant = intent.getStringExtra("partit_id").orEmpty()
        placesOriginal = intent.getStringExtra("plazas") ?: "Plazas 1/4"
        estatOriginal = intent.getStringExtra("estado") ?: "Obert"
        ciutatOriginal = intent.getStringExtra("ciudad").orEmpty()
        idUsuariOriginal = intent.getStringExtra("id_usuari") ?: "1"

        val clubRebut = intent.getStringExtra("club").orEmpty()
        etClub.setText(clubRebut)

        val millis = intent.getLongExtra("horario_millis", -1L)
        if (millis > 0L) {
            calendarSeleccionat.timeInMillis = millis
            teDataSeleccionada = true
            teHoraSeleccionada = true
            etDate.setText(dateFormatter.format(calendarSeleccionat.time))
            etTime.setText(timeFormatter.format(calendarSeleccionat.time))
        }

        val nivelText = intent.getStringExtra("nivel").orEmpty()
        val numeroNivel = nivelText.replace("NVL", "").trim().toFloatOrNull()
        if (numeroNivel != null) {
            val nivellAjustat = numeroNivel.coerceIn(sliderSkillLevel.valueFrom, sliderSkillLevel.valueTo)
            sliderSkillLevel.value = nivellAjustat
        }

        val posicioRebuda = intent.getStringExtra("posicion").orEmpty()
        when (posicioRebuda) {
            getString(R.string.drive), "Drive" -> rgPosition.check(R.id.rbDrive)
            getString(R.string.backhand), "Revés", "Backhand" -> rgPosition.check(R.id.rbBackhand)
            getString(R.string.any), "Indiferent", "Cualquiera", "Any" -> rgPosition.check(R.id.rbAnyPosition)
        }
    }

    private fun mostrarDatePicker(etDate: TextInputEditText) {
        val any = calendarSeleccionat.get(Calendar.YEAR)
        val mes = calendarSeleccionat.get(Calendar.MONTH)
        val dia = calendarSeleccionat.get(Calendar.DAY_OF_MONTH)

        DatePickerDialog(this, { _, year, month, dayOfMonth ->
            calendarSeleccionat.set(Calendar.YEAR, year)
            calendarSeleccionat.set(Calendar.MONTH, month)
            calendarSeleccionat.set(Calendar.DAY_OF_MONTH, dayOfMonth)
            teDataSeleccionada = true
            etDate.error = null
            etDate.setText(dateFormatter.format(calendarSeleccionat.time))
        }, any, mes, dia).show()
    }

    private fun mostrarTimePicker(etTime: TextInputEditText) {
        val hora = calendarSeleccionat.get(Calendar.HOUR_OF_DAY)
        val minut = calendarSeleccionat.get(Calendar.MINUTE)

        TimePickerDialog(this, { _, hourOfDay, minute ->
            calendarSeleccionat.set(Calendar.HOUR_OF_DAY, hourOfDay)
            calendarSeleccionat.set(Calendar.MINUTE, minute)
            calendarSeleccionat.set(Calendar.SECOND, 0)
            teHoraSeleccionada = true
            etTime.error = null
            etTime.setText(timeFormatter.format(calendarSeleccionat.time))
        }, hora, minut, true).show()
    }

    private fun obtenirPosicioSeleccionada(rgPosition: RadioGroup): String? {
        return when (rgPosition.checkedRadioButtonId) {
            R.id.rbDrive -> getString(R.string.drive)
            R.id.rbBackhand -> getString(R.string.backhand)
            R.id.rbAnyPosition -> getString(R.string.any)
            else -> null
        }
    }

    private fun guardarPartit(
        etClub: TextInputEditText,
        etDate: TextInputEditText,
        etTime: TextInputEditText,
        sliderSkillLevel: Slider,
        rgPosition: RadioGroup,
        etPrice: TextInputEditText
    ) {
        val nomClub = etClub.text?.toString()?.trim().orEmpty()
        if (nomClub.isEmpty()) {
            etClub.error = "Introduce el nombre del club"
            etClub.requestFocus()
            return
        }

        if (!teDataSeleccionada) {
            etDate.error = "Selecciona una fecha"
            Toast.makeText(this, "Debes seleccionar una fecha", Toast.LENGTH_SHORT).show()
            return
        }

        if (!teHoraSeleccionada) {
            etTime.error = "Selecciona una hora"
            Toast.makeText(this, "Debes seleccionar una hora", Toast.LENGTH_SHORT).show()
            return
        }

        val posicioText = obtenirPosicioSeleccionada(rgPosition)
        if (posicioText == null) {
            Toast.makeText(this, "Debes marcar una posición", Toast.LENGTH_SHORT).show()
            return
        }

        val preuText = etPrice.text?.toString()?.trim().orEmpty()
        if (preuText.isEmpty()) {
            etPrice.error = "Introduce el precio por jugador"
            etPrice.requestFocus()
            return
        }

        val horario: Date = calendarSeleccionat.time
        val nivellText = "NVL ${sliderSkillLevel.value}"
        val idFinal = if (esModoEdicio && idEditant.isNotEmpty()) {
            idEditant
        } else {
            UUID.randomUUID().toString()
        }
        val idUsuariFinal = if (esModoEdicio) {
            idUsuariOriginal
        } else {
            "1"
        }

        val partitResultat = Partit(
            club = nomClub,
            horario = horario,
            plazas = placesOriginal,
            nivel = nivellText,
            estado = estatOriginal,
            posicion = posicioText,
            ciudad = ciutatOriginal,
            id = idFinal,
            id_usuari = idUsuariFinal
        )

        lifecycleScope.launch {
            try {
                if (esModoEdicio) {
                    RetrofitClient.api.actualitzarPartit(partitResultat.id, partitResultat)
                    Toast.makeText(
                        this@activity_crearpartit,
                        "Partido actualizado ($preuText €)",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    RetrofitClient.api.crearPartit(partitResultat)
                    Toast.makeText(
                        this@activity_crearpartit,
                        "Partido guardado ($preuText €)",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                setResult(RESULT_OK, Intent())
                finish()
            } catch (e: Exception) {
                Toast.makeText(
                    this@activity_crearpartit,
                    e.message ?: "Error guardant el partit al servidor",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}