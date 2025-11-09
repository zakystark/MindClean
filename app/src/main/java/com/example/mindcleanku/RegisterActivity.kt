package com.example.mindcleanku

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class RegisterActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        auth = FirebaseAuth.getInstance()

        val email = findViewById<EditText>(R.id.emailInput)
        val pass = findViewById<EditText>(R.id.passwordInput)
        val btn = findViewById<Button>(R.id.registerBtn)
        val toLogin = findViewById<TextView>(R.id.toLogin)

        btn.setOnClickListener {
            val emailText = email.text.toString()
            val passText = pass.text.toString()

            if (emailText.isEmpty() || passText.isEmpty()) {
                Toast.makeText(this, "Isi semua kolom!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            auth.createUserWithEmailAndPassword(emailText, passText)
                .addOnCompleteListener {
                    if (it.isSuccessful) {
                        Toast.makeText(this, "Akun berhasil dibuat!", Toast.LENGTH_SHORT).show()
                        // Simpan data user ke Firestore
                        val user = auth.currentUser
                        user?.let { u ->
                            val db = FirebaseFirestore.getInstance()
                            val data = hashMapOf(
                                "email" to u.email,
                                "createdAt" to com.google.firebase.Timestamp.now()
                            )
                            db.collection("users").document(u.uid).set(data)
                                .addOnSuccessListener {
                                    // data tersimpan
                                    startActivity(Intent(this, MainActivity::class.java))
                                    finish()
                                }
                                .addOnFailureListener { e ->
                                    Toast.makeText(this, "Gagal menyimpan data: ${e.message}", Toast.LENGTH_LONG).show()
                                }
                        } ?: run {
                            startActivity(Intent(this, MainActivity::class.java))
                            finish()
                        }
                    } else {
                        Toast.makeText(this, it.exception?.message, Toast.LENGTH_SHORT).show()
                    }
                }
        }

        toLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}
