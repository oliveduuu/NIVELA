
package com.example.app_nivel

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DetalhesActivity : AppCompatActivity() {

    private lateinit var documentId: String
    private lateinit var detailsText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalhes)

        documentId = intent.getStringExtra("documentId") ?: ""

        detailsText = findViewById(R.id.detailsText)

        findViewById<Button>(R.id.detailsBackButton).setOnClickListener {
            finish()
        }

        findViewById<Button>(R.id.deleteButton).setOnClickListener {
            excluirMedicao()
        }

        carregarDetalhes()
    }

    private fun carregarDetalhes() {

        FirebaseFirestore.getInstance()
            .collection("medidas")
            .document(documentId)
            .get()
            .addOnSuccessListener { documento ->

                if (!documento.exists()) {
                    detailsText.text = "Medição não encontrada."
                    return@addOnSuccessListener
                }

                val wallWidth = documento.getDouble("wallWidth") ?: 0.0
                val wallHeight = documento.getDouble("wallHeight") ?: 0.0
                val objectWidth = documento.getDouble("objectWidth") ?: 0.0
                val objectHeight = documento.getDouble("objectHeight") ?: 0.0

                val left = documento.getDouble("leftMargin") ?: 0.0
                val right = documento.getDouble("rightMargin") ?: 0.0
                val top = documento.getDouble("topMargin") ?: 0.0
                val bottom = documento.getDouble("bottomMargin") ?: 0.0

                val timestamp = documento.getLong("createdAt") ?: 0L

                val date = SimpleDateFormat(
                    "dd/MM/yyyy - HH:mm",
                    Locale("pt", "BR")
                ).format(Date(timestamp))

                detailsText.text = """
                    Data: $date

                    DIMENSÕES DA PAREDE
                    Largura: ${format(wallWidth)} cm
                    Altura: ${format(wallHeight)} cm

                    DIMENSÕES DO OBJETO
                    Largura: ${format(objectWidth)} cm
                    Altura: ${format(objectHeight)} cm

                    MARGENS
                    Esquerda: ${format(left)} cm
                    Direita: ${format(right)} cm
                    Superior: ${format(top)} cm
                    Inferior: ${format(bottom)} cm

                    Centralizado: Sim
                """.trimIndent()
            }
            .addOnFailureListener { erro ->
                Toast.makeText(
                    this,
                    "Erro ao carregar: ${erro.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun excluirMedicao() {

        FirebaseFirestore.getInstance()
            .collection("medidas")
            .document(documentId)
            .delete()
            .addOnSuccessListener {
                Toast.makeText(
                    this,
                    "Medição excluída.",
                    Toast.LENGTH_SHORT
                ).show()

                finish()
            }
            .addOnFailureListener { erro ->
                Toast.makeText(
                    this,
                    "Erro ao excluir: ${erro.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun format(value: Double): String {
        return String.format(Locale("pt", "BR"), "%.1f", value)
    }
}
