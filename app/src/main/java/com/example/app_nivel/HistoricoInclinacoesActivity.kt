
package com.example.app_nivel

import android.app.AlertDialog
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistoricoInclinacoesActivity : AppCompatActivity() {

    private lateinit var historyContainer: LinearLayout
    private lateinit var emptyText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_historicoinclinacoes)

        historyContainer = findViewById(R.id.historyContainer)
        emptyText = findViewById(R.id.emptyText)

        findViewById<Button>(R.id.historyBackButton).setOnClickListener {
            finish()
        }

        carregarHistorico()
    }

    private fun carregarHistorico() {

        emptyText.text = "Carregando histórico..."

        FirebaseFirestore.getInstance()
            .collection("inclinacoes")
            .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { documentos ->

                historyContainer.removeAllViews()

                if (documentos.isEmpty) {
                    emptyText.text = "Nenhuma inclinação salva."
                    return@addOnSuccessListener
                }

                emptyText.text = ""

                for (documento in documentos) {

                    val angle = documento.getDouble("angle") ?: 0.0
                    val status = documento.getString("status")
                        ?: "Status desconhecido"
                    val createdAt = documento.getLong("createdAt") ?: 0L

                    val dataFormatada = if (createdAt > 0L) {
                        SimpleDateFormat(
                            "dd/MM/yyyy HH:mm",
                            Locale("pt", "BR")
                        ).format(Date(createdAt))
                    } else {
                        "Data não disponível"
                    }

                    val card = LinearLayout(this).apply {
                        orientation = LinearLayout.VERTICAL
                        setPadding(24, 20, 24, 20)
                        setBackgroundColor(Color.LTGRAY)
                    }

                    val angleText = TextView(this).apply {
                        text = String.format(
                            Locale("pt", "BR"),
                            "Inclinação: %.1f°",
                            angle
                        )
                        textSize = 22f
                        setTextColor(Color.BLACK)
                    }

                    val statusText = TextView(this).apply {
                        text = status
                        textSize = 18f
                        setTextColor(Color.BLACK)
                    }

                    val dateText = TextView(this).apply {
                        text = "Data: $dataFormatada"
                        textSize = 14f
                        setTextColor(Color.DKGRAY)
                    }

                    val deleteButton = Button(this).apply {
                        text = "EXCLUIR REGISTRO"
                        setBackgroundColor(Color.rgb(169, 68, 66))
                        setTextColor(Color.WHITE)

                        setOnClickListener {
                            confirmarExclusao(
                                documento.id,
                                card
                            )
                        }
                    }

                    card.addView(angleText)
                    card.addView(statusText)
                    card.addView(dateText)
                    card.addView(deleteButton)

                    val cardParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        bottomMargin = 16
                    }

                    historyContainer.addView(card, cardParams)
                }
            }
            .addOnFailureListener { erro ->

                emptyText.text = "Não foi possível carregar o histórico."

                Toast.makeText(
                    this,
                    "Erro ao carregar: ${erro.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun confirmarExclusao(
        documentId: String,
        card: LinearLayout
    ) {

        AlertDialog.Builder(this)
            .setTitle("Excluir inclinação")
            .setMessage("Deseja realmente excluir este registro?")
            .setPositiveButton("Excluir") { _, _ ->
                excluirInclinacao(documentId, card)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun excluirInclinacao(
        documentId: String,
        card: LinearLayout
    ) {

        FirebaseFirestore.getInstance()
            .collection("inclinacoes")
            .document(documentId)
            .delete()
            .addOnSuccessListener {

                historyContainer.removeView(card)

                if (historyContainer.childCount == 0) {
                    emptyText.text = "Nenhuma inclinação salva."
                }

                Toast.makeText(
                    this,
                    "Inclinação excluída!",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .addOnFailureListener { erro ->

                Toast.makeText(
                    this,
                    "Erro ao excluir: ${erro.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }
}