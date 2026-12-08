package com.example.app_nivel

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity

class HomeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        findViewById<LinearLayout>(R.id.nivelButton).setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.medidasButton).setOnClickListener {
            startActivity(Intent(this, MedidasActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.historicoInclinacoesButton).setOnClickListener {
            startActivity(Intent(this, HistoricoInclinacoesActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.historicoMedidasButton).setOnClickListener {
            startActivity(Intent(this, HistoricoMedidasActivity::class.java))
        }
    }
}
