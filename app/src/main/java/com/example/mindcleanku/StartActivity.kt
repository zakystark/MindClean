package com.example.mindcleanku

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.FirebaseApp

class StartActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inisialisasi Firebase
        FirebaseApp.initializeApp(this)
        auth = FirebaseAuth.getInstance()

        // Cek apakah user sudah login
        val currentUser = auth.currentUser

        if (currentUser != null) {
            // Jika sudah login, langsung ke MainActivity
            startActivity(Intent(this, MainActivity::class.java))
        } else {
            // Jika belum login, arahkan ke LoginActivity
            startActivity(Intent(this, LoginActivity::class.java))
        }

        finish() // supaya tidak bisa kembali ke halaman ini
    }
}
