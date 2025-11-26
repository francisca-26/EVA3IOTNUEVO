package com.example.appdeautenticacin

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

data class News(val id: String, val title: String, val summary: String, val imageUrl: String?)

class NewsAdapter(
    private val newsList: MutableList<News>,
    private val onDelete: (String) -> Unit
) : RecyclerView.Adapter<NewsAdapter.NewsViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NewsViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_noticia, parent, false)
        return NewsViewHolder(view)
    }

    override fun onBindViewHolder(holder: NewsViewHolder, position: Int) {
        val news = newsList[position]
        holder.titleTextView.text = news.title
        holder.summaryTextView.text = news.summary

        if (!news.imageUrl.isNullOrEmpty()) {
            holder.newsImageView.visibility = View.VISIBLE
            Glide.with(holder.itemView.context)
                .load(news.imageUrl)
                .into(holder.newsImageView)
        } else {
            holder.newsImageView.visibility = View.GONE
        }

        holder.itemView.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, NewsDetailActivity::class.java).apply {
                putExtra("news_id", news.id)
            }
            context.startActivity(intent)
        }

        holder.editButton.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, EditNewsActivity::class.java).apply {
                putExtra("news_id", news.id)
            }
            context.startActivity(intent)
        }

        holder.deleteButton.setOnClickListener {
            val context = holder.itemView.context
            AlertDialog.Builder(context)
                .setTitle("Confirmar Eliminación")
                .setMessage("¿Estás seguro de que deseas eliminar esta noticia?")
                .setPositiveButton("Eliminar") { dialog, _ ->
                    onDelete(news.id)
                    dialog.dismiss()
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
    }

    override fun getItemCount() = newsList.size

    class NewsViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val titleTextView: TextView = itemView.findViewById(R.id.newsTitleTextView)
        val summaryTextView: TextView = itemView.findViewById(R.id.newsSummaryTextView)
        val editButton: Button = itemView.findViewById(R.id.btnEdit)
        val deleteButton: Button = itemView.findViewById(R.id.btnDelete)
        val newsImageView: ImageView = itemView.findViewById(R.id.newsImageView)
    }
}