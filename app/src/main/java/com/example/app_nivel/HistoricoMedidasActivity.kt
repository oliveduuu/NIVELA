
package com.example.app_nivel

import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import android.widget.Button

class HistoricoMedidasActivity : AppCompatActivity() {

    private lateinit var historyContainer: LinearLayout
    private lateinit var emptyText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_historicomedidas)

        historyContainer = findViewById(R.id.historyContainer)
        emptyText = findViewById(R.id.emptyText)

        carregarHistorico()

        findViewById<Button>(R.id.historyBackButton).setOnClickListener {
            finish()
        }
    }

    private fun carregarHistorico() {

        FirebaseFirestore.getInstance()
            .collection("medidas")
            .get()
            .addOnSuccessListener { documentos ->

                historyContainer.removeAllViews()

                if (documentos.isEmpty) {
                    emptyText.visibility = TextView.VISIBLE
                    return@addOnSuccessListener
                }

                emptyText.visibility = TextView.GONE

                for (documento in documentos) {

                    val wallWidth =
                        documento.getDouble("wallWidth") ?: 0.0

                    val wallHeight =
                        documento.getDouble("wallHeight") ?: 0.0

                    val objectWidth =
                        documento.getDouble("objectWidth") ?: 0.0

                    val objectHeight =
                        documento.getDouble("objectHeight") ?: 0.0

                    val leftMargin =
                        documento.getDouble("leftMargin") ?: 0.0

                    val topMargin =
                        documento.getDouble("topMargin") ?: 0.0

                    val timestamp =
                        documento.getLong("createdAt") ?: 0L

                    val date = SimpleDateFormat(
                        "dd/MM/yyyy - HH:mm",
                        Locale("pt", "BR")
                    ).format(Date(timestamp))

                    val card = LinearLayout(this).apply {
                        orientation = LinearLayout.VERTICAL
                        setPadding(24, 20, 24, 20)
                        setBackgroundColor(0xFFFFFFFF.toInt())
                    }

                    val title = TextView(this).apply {
                        text = "Objeto centralizado"
                        textSize = 18f
                        setTextColor(0xFF263226.toInt())
                        setTypeface(null, android.graphics.Typeface.BOLD)
                    }

                    val details = TextView(this).apply {
                        text = """
                            Data: $date

                            Parede: ${format(wallWidth)} × ${format(wallHeight)} cm
                            Objeto: ${format(objectWidth)} × ${format(objectHeight)} cm

                            Margem esquerda: ${format(leftMargin)} cm
                            Margem superior: ${format(topMargin)} cm
                        """.trimIndent()

                        textSize = 15f
                        setTextColor(0xFF333333.toInt())
                        setPadding(0, 12, 0, 0)
                    }

                    card.addView(title)
                    card.addView(details)

                    val params = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )

                    params.setMargins(0, 0, 0, 16)

                    card.setOnClickListener {
                        val intent = android.content.Intent(
                            this,
                            DetalhesActivity::class.java
                        )

                        intent.putExtra("documentId", documento.id)

                        startActivity(intent)
                    }

                    historyContainer.addView(card, params)
                }
            }
            .addOnFailureListener { erro ->
                Toast.makeText(
                    this,
                    "Erro ao carregar histórico: ${erro.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun format(value: Double): String {
        return String.format(Locale("pt", "BR"), "%.1f", value)
    }
}
