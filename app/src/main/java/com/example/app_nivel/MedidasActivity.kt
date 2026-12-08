
package com.example.app_nivel

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MedidasActivity : AppCompatActivity() {

    private lateinit var wallWidthInput: EditText
    private lateinit var wallHeightInput: EditText
    private lateinit var objectWidthInput: EditText
    private lateinit var objectHeightInput: EditText

    private lateinit var calculateButton: Button
    private lateinit var levelButton: Button
    private lateinit var resultText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_medidas)

        wallWidthInput = findViewById(R.id.wallWidthInput)
        wallHeightInput = findViewById(R.id.wallHeightInput)
        objectWidthInput = findViewById(R.id.objectWidthInput)
        objectHeightInput = findViewById(R.id.objectHeightInput)

        calculateButton = findViewById(R.id.calculateButton)
        levelButton = findViewById(R.id.levelButton)
        resultText = findViewById(R.id.resultText)

        calculateButton.setOnClickListener {

            val wallWidth = wallWidthInput.text.toString().toDoubleOrNull()
            val wallHeight = wallHeightInput.text.toString().toDoubleOrNull()
            val objectWidth = objectWidthInput.text.toString().toDoubleOrNull()
            val objectHeight = objectHeightInput.text.toString().toDoubleOrNull()

            if (
                wallWidth == null ||
                wallHeight == null ||
                objectWidth == null ||
                objectHeight == null ||
                wallWidth <= 0 ||
                wallHeight <= 0 ||
                objectWidth <= 0 ||
                objectHeight <= 0
            ) {
                resultText.text = "Preencha todos os campos com valores válidos."
                return@setOnClickListener
            }

            if (objectWidth > wallWidth || objectHeight > wallHeight) {
                resultText.text =
                    "O objeto não pode ser maior que a parede."
                return@setOnClickListener
            }

            val horizontalMargin = (wallWidth - objectWidth) / 2
            val verticalMargin = (wallHeight - objectHeight) / 2

            val intent = Intent(this, ResultadoActivity::class.java)

            intent.putExtra("wallWidth", wallWidth)
            intent.putExtra("wallHeight", wallHeight)
            intent.putExtra("objectWidth", objectWidth)
            intent.putExtra("objectHeight", objectHeight)
            intent.putExtra("horizontalMargin", horizontalMargin)
            intent.putExtra("verticalMargin", verticalMargin)

            startActivity(intent)
        }

        levelButton.setOnClickListener {
            finish()
        }
    }
}
