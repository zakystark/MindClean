package com.example.mindcleanku

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

data class Thought(val text: String, val solution: String)

class ThoughtAdapter(private val thoughts: List<Thought>) :
    RecyclerView.Adapter<ThoughtAdapter.ThoughtViewHolder>() {

    class ThoughtViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val thoughtText: TextView = view.findViewById(R.id.thoughtText)
        val solutionText: TextView = view.findViewById(R.id.solutionText)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ThoughtViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_thought, parent, false)
        return ThoughtViewHolder(view)
    }

    override fun onBindViewHolder(holder: ThoughtViewHolder, position: Int) {
        val item = thoughts[position]
        holder.thoughtText.text = "😔 Pikiranmu: ${item.text}"
        holder.solutionText.text = "💡 Solusi: ${item.solution}"
    }

    override fun getItemCount(): Int = thoughts.size
}
