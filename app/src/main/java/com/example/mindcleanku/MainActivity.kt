package com.example.mindcleanku

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.airbnb.lottie.LottieAnimationView
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

class MainActivity : AppCompatActivity() {
    private val db = Firebase.firestore
    private val auth = FirebaseAuth.getInstance()
    private val thoughtList = mutableListOf<Thought>()
    private lateinit var adapter: ThoughtAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        FirebaseApp.initializeApp(this)

        val thoughtInput = findViewById<EditText>(R.id.thoughtInput)
        val cleanBtn = findViewById<Button>(R.id.cleanBtn)
        val animationView = findViewById<LottieAnimationView>(R.id.cleanAnim)
        val recyclerView = findViewById<RecyclerView>(R.id.thoughtList)

        adapter = ThoughtAdapter(thoughtList)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        animationView.setAnimation("broom.json")
        animationView.playAnimation()

        cleanBtn.setOnClickListener {
            val text = thoughtInput.text.toString().trim()
            if (text.isEmpty()) {
                Toast.makeText(this, "Isi dulu pikiranmu ya 😄", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val userId = auth.currentUser?.uid
            if (userId == null) {
                Toast.makeText(this, "Kamu belum login!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val solution = generateSolution(text)

            val data = hashMapOf(
                "text" to text,
                "solution" to solution,
                "date" to System.currentTimeMillis(),
                "userId" to userId
            )

            db.collection("thoughts").add(data)
                .addOnSuccessListener {
                    thoughtInput.text.clear()
                    animationView.playAnimation()
                    thoughtList.add(0, Thought(text, solution))
                    adapter.notifyItemInserted(0)
                    recyclerView.scrollToPosition(0)
                    Toast.makeText(this, "Pikiranmu dibersihkan ✨", Toast.LENGTH_SHORT).show()
                    Log.d("MindClean", "Data berhasil disimpan ke Firestore.")
                }
                .addOnFailureListener { e ->
                    Log.e("MindClean", "Gagal menyimpan ke Firestore", e)
                }
        }
    }

    private fun generateSolution(text: String): String {
        return when {
            text.contains("sedih", true) -> "Coba istirahat sebentar dan dengarkan musik yang kamu suka. Kamu pantas bahagia ❤️"
            text.contains("marah", true) -> "Tarik napas dalam-dalam dan tenangkan diri. Kadang diam lebih bijak daripada emosi."
            text.contains("takut", true) -> "Jangan biarkan rasa takut menahan langkahmu. Percaya, kamu bisa melewatinya 💪"
            text.contains("stres", true) -> "Ambil jeda sejenak. Minum air, tarik napas, kamu butuh tenang dulu ☕"
            text.contains("sendiri", true) -> "Kamu gak benar-benar sendiri. Selalu ada yang peduli, termasuk dirimu sendiri ❤️"
            else -> "Ingat, semua masalah pasti ada jalan keluarnya. Kamu hebat karena mau berjuang!"
        }
    }
}
