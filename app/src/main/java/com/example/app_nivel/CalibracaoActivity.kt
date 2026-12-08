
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
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.sqrt

class CalibracaoActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null

    private lateinit var angleText: TextView
    private lateinit var statusText: TextView

    private lateinit var calibrarAgoraButton: Button
    private lateinit var restaurarPadraoButton: Button
    private lateinit var voltarNivelButton: Button

    private var currentRawAngle: Double? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calibracao)

        angleText = findViewById(R.id.calibracaoAngleText)
        statusText = findViewById(R.id.calibracaoStatusText)

        calibrarAgoraButton =
            findViewById(R.id.calibrarAgoraButton)

        restaurarPadraoButton =
            findViewById(R.id.restaurarPadraoButton)

        voltarNivelButton =
            findViewById(R.id.voltarNivelButton)

        sensorManager =
            getSystemService(SENSOR_SERVICE) as SensorManager

        accelerometer =
            sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        calibrarAgoraButton.setOnClickListener {
            definirCalibracao()
        }

        restaurarPadraoButton.setOnClickListener {
            restaurarNivelPadrao()
        }

        voltarNivelButton.setOnClickListener {
            finish()
        }
    }

    override fun onResume() {
        super.onResume()

        accelerometer?.let { sensor ->
            sensorManager.registerListener(
                this,
                sensor,
                SensorManager.SENSOR_DELAY_UI
            )
        } ?: run {
            statusText.text = "Sensor de aceleração indisponível"
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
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

        currentRawAngle = angle

        angleText.text = "%.1f°".format(angle)

        statusText.text = if (abs(angle) <= 1.0) {
            "✓ Posição próxima de 0°"
        } else {
            "Posicione a superfície de referência"
        }
    }

    private fun definirCalibracao() {
        val angle = currentRawAngle

        if (angle == null) {
            Toast.makeText(
                this,
                "Aguardando leitura do sensor...",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val resultado = Intent()
        resultado.putExtra("calibration_offset", angle)

        setResult(RESULT_OK, resultado)
        finish()
    }

    private fun restaurarNivelPadrao() {
        val resultado = Intent()
        resultado.putExtra("reset_calibration", true)

        setResult(RESULT_OK, resultado)
        finish()
    }

    override fun onAccuracyChanged(
        sensor: Sensor?,
        accuracy: Int
    ) {
        // Não utilizado
    }
}
