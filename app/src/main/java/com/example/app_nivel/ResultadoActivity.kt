
    package com.example.app_nivel

    import android.os.Bundle
    import android.widget.Button
    import android.widget.TextView
    import android.widget.Toast
    import androidx.appcompat.app.AppCompatActivity
    import com.google.firebase.firestore.FirebaseFirestore
    import java.util.Locale
    import android.view.View
    import android.widget.FrameLayout

    class ResultadoActivity : AppCompatActivity() {

        private var wallWidth = 0.0
        private var wallHeight = 0.0
        private var objectWidth = 0.0
        private var objectHeight = 0.0
        private var horizontalMargin = 0.0
        private var verticalMargin = 0.0

        private fun atualizarPrevia() {
            val wallPreview = findViewById<FrameLayout>(R.id.wallPreview)
            val objectPreview = findViewById<View>(R.id.objectPreview)

            wallPreview.post {
                val availableWidth = wallPreview.width.toFloat()
                val availableHeight = wallPreview.height.toFloat()

                if (wallWidth <= 0 || wallHeight <= 0 ||
                    objectWidth <= 0 || objectHeight <= 0
                ) {
                    return@post
                }

                // Escala para que a parede caiba na área de prévia
                val scale = minOf(
                    availableWidth / wallWidth.toFloat(),
                    availableHeight / wallHeight.toFloat()
                )

                // Calcula o tamanho proporcional do objeto
                val objectWidthPx = (objectWidth * scale).toInt()
                val objectHeightPx = (objectHeight * scale).toInt()

                val params = objectPreview.layoutParams
                params.width = objectWidthPx.coerceAtLeast(1)
                params.height = objectHeightPx.coerceAtLeast(1)

                objectPreview.layoutParams = params
            }
        }

        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
            setContentView(R.layout.activity_resultado)

            wallWidth = intent.getDoubleExtra("wallWidth", 0.0)
            wallHeight = intent.getDoubleExtra("wallHeight", 0.0)
            objectWidth = intent.getDoubleExtra("objectWidth", 0.0)
            objectHeight = intent.getDoubleExtra("objectHeight", 0.0)
            horizontalMargin = intent.getDoubleExtra("horizontalMargin", 0.0)
            verticalMargin = intent.getDoubleExtra("verticalMargin", 0.0)

            val resultDimensions = findViewById<TextView>(R.id.resultDimensions)
            val resultMargins = findViewById<TextView>(R.id.resultMargins)
            val saveButton = findViewById<Button>(R.id.saveButton)
            val backButton = findViewById<Button>(R.id.backButton)
            val historyButton = findViewById<Button>(R.id.historyButton)

            historyButton.setOnClickListener {
                startActivity(
                    android.content.Intent(
                        this,
                        HistoricoMedidasActivity::class.java
                    )
                )
            }

            resultDimensions.text = """
            Parede:
            ${format(wallWidth)} cm × ${format(wallHeight)} cm

            Objeto:
            ${format(objectWidth)} cm × ${format(objectHeight)} cm
        """.trimIndent()

            resultMargins.text = """
            Esquerda: ${format(horizontalMargin)} cm
            Direita: ${format(horizontalMargin)} cm
            Superior: ${format(verticalMargin)} cm
            Inferior: ${format(verticalMargin)} cm
        """.trimIndent()

            atualizarPrevia()

            saveButton.setOnClickListener {
                salvarMedicao()
            }

            backButton.setOnClickListener {
                finish()
            }
        }

        private fun salvarMedicao() {

            val db = FirebaseFirestore.getInstance()

            val dados = hashMapOf(
                "wallWidth" to wallWidth,
                "wallHeight" to wallHeight,
                "objectWidth" to objectWidth,
                "objectHeight" to objectHeight,
                "leftMargin" to horizontalMargin,
                "rightMargin" to horizontalMargin,
                "topMargin" to verticalMargin,
                "bottomMargin" to verticalMargin,
                "centralized" to true,
                "createdAt" to System.currentTimeMillis()
            )

            FirebaseFirestore.getInstance()
                .collection("medidas")
                .add(dados)
                .addOnSuccessListener {
                    Toast.makeText(
                        this,
                        "Medição salva no histórico!",
                        Toast.LENGTH_LONG
                    ).show()

                    saveButtonDisable()
                }
                .addOnFailureListener { erro ->
                    Toast.makeText(
                        this,
                        "Erro ao salvar: ${erro.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
        }

        private fun saveButtonDisable() {
            findViewById<Button>(R.id.saveButton).isEnabled = false
            findViewById<Button>(R.id.saveButton).text = "MEDIÇÃO SALVA"
        }

        private fun format(value: Double): String {
            return String.format(Locale("pt", "BR"), "%.1f", value)
        }
    }

