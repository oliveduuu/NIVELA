
package com.example.app_nivel

import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.firestore.FirebaseFirestore
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.sqrt
import android.view.View
import android.widget.FrameLayout

class MainActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null

    private lateinit var angleText: TextView
    private lateinit var statusText: TextView
    private lateinit var measureButton: Button
    private lateinit var saveInclinationButton: Button
    private lateinit var inclinationHistoryButton: Button
    private var currentAngle: Double? = null

    private lateinit var calibrateButton: Button

    private var calibrationOffset: Double? = null

    private lateinit var resetCalibrationButton: Button

    private lateinit var bubbleTrack: FrameLayout

    private lateinit var bubbleView: View

    private var filteredAngle = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        bubbleTrack = findViewById(R.id.bubbleTrack)
        bubbleView = findViewById(R.id.bubbleView)

        angleText = findViewById(R.id.angleText)
        statusText = findViewById(R.id.statusText)
        measureButton = findViewById(R.id.measureButton)
        saveInclinationButton = findViewById(R.id.saveInclinationButton)
        inclinationHistoryButton = findViewById(R.id.inclinationHistoryButton)
        calibrateButton = findViewById(R.id.calibrateButton)

        sensorManager =
            getSystemService(SENSOR_SERVICE) as SensorManager

        accelerometer =
            sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        sensorManager.registerListener(
            this,
            accelerometer,
            SensorManager.SENSOR_DELAY_UI
        )

        measureButton.setOnClickListener {
            startActivity(
                Intent(this, MedidasActivity::class.java)
            )
        }

        saveInclinationButton.setOnClickListener {
            salvarInclinacao()
        }

        inclinationHistoryButton.setOnClickListener {
            startActivity(
                Intent(this, HistoricoInclinacoesActivity::class.java)
            )
        }

        calibrateButton.setOnClickListener {
            val angle = currentAngle

            if (angle == null) {
                Toast.makeText(
                    this,
                    "Aguardando leitura do sensor...",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                calibrationOffset = angle

                Toast.makeText(
                    this,
                    "Nível calibrado!",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main)
        ) { v, insets ->

            val systemBars =
                insets.getInsets(WindowInsetsCompat.Type.systemBars())

            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }

        resetCalibrationButton = findViewById(R.id.resetCalibrationButton)

        resetCalibrationButton.setOnClickListener {
            calibrationOffset = null

            Toast.makeText(
                this,
                "Nível padrão ativado.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {

        if (event == null) return

        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]

        val angle = Math.toDegrees(
            atan2(
                x.toDouble(),
                sqrt((y * y + z * z).toDouble())
            )
        )

        val adjustedAngle = angle - (calibrationOffset ?: 0.0)

        currentAngle = adjustedAngle

        // Suaviza o movimento para evitar tremores
        filteredAngle += (adjustedAngle - filteredAngle) * 0.2

// Limita a inclinação usada para movimentar a bolha
        val limitedAngle = filteredAngle.coerceIn(-10.0, 10.0)

// Calcula quanto a bolha pode se deslocar dentro da trilha
        val maxTravel = (bubbleTrack.width - bubbleView.width) / 2f

// Converte a inclinação em deslocamento horizontal
        val movement = (limitedAngle / 10.0 * maxTravel).toFloat()

        bubbleView.translationX = movement

        angleText.text = "%.1f°".format(adjustedAngle)

        if (abs(adjustedAngle) <= 1.0) {
            statusText.text = "✓ NIVELADO"
        } else {
            statusText.text = "⚠ INCLINADO"
        }
    }

    private fun salvarInclinacao() {

        val angle = currentAngle

        if (angle == null) {
            Toast.makeText(
                this,
                "Aguardando leitura do sensor...",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val status = if (abs(angle) <= 1.0) {
            "Nivelado"
        } else {
            "Inclinado"
        }

        val dados = hashMapOf(
            "angle" to angle,
            "status" to status,
            "createdAt" to System.currentTimeMillis()
        )

        FirebaseFirestore.getInstance()
            .collection("inclinacoes")
            .add(dados)
            .addOnSuccessListener {
                Toast.makeText(
                    this,
                    "Inclinação salva!",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .addOnFailureListener { erro ->
                Toast.makeText(
                    this,
                    "Erro ao salvar: ${erro.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    override fun onAccuracyChanged(
        sensor: Sensor?,
        accuracy: Int
    ) {
        // Não utilizado
    }

    override fun onDestroy() {
        super.onDestroy()
        sensorManager.unregisterListener(this)
    }
}
