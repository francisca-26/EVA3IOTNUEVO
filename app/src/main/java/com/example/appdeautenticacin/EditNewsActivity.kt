package com.example.appdeautenticacin

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.MenuItem
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.widget.Toolbar
import com.google.firebase.firestore.FirebaseFirestore

class EditNewsActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private var newsId: String? = null

    private lateinit var titleEditText: EditText
    private lateinit var summaryEditText: EditText
    private lateinit var contentEditText: EditText
    private lateinit var authorEditText: EditText
    private lateinit var dateEditText: EditText
    private lateinit var imageUrlEditText: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_news)

        val toolbar = findViewById<Toolbar>(R.id.toolbar_edit_news)
        setSupportActionBar(toolbar)
        supportActionBar?.title = "Editar Noticia"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        db = FirebaseFirestore.getInstance()
        newsId = intent.getStringExtra("news_id")

        titleEditText = findViewById(R.id.titleEditText)
        summaryEditText = findViewById(R.id.summaryEditText)
        contentEditText = findViewById(R.id.contentEditText)
        authorEditText = findViewById(R.id.authorEditText)
        dateEditText = findViewById(R.id.dateEditText)
        imageUrlEditText = findViewById(R.id.imageUrlEditText)
        val saveButton = findViewById<Button>(R.id.saveButton)

        loadNewsData()

        saveButton.setOnClickListener {
            updateNewsData()
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun loadNewsData() {
        if (newsId == null) {
            Toast.makeText(this, "Error: No se encontró la noticia", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        db.collection("news").document(newsId!!).get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    titleEditText.setText(document.getString("title"))
                    summaryEditText.setText(document.getString("summary"))
                    contentEditText.setText(document.getString("content"))
                    authorEditText.setText(document.getString("author"))
                    dateEditText.setText(document.getString("date"))
                    imageUrlEditText.setText(document.getString("imageUrl"))
                } else {
                    Toast.makeText(this, "Error: La noticia no existe", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
            .addOnFailureListener { 
                Toast.makeText(this, "Error al cargar la noticia", Toast.LENGTH_SHORT).show()
                finish()
            }
    }

    private fun updateNewsData() {
        if (newsId == null) return

        val title = titleEditText.text.toString()
        val summary = summaryEditText.text.toString()
        val content = contentEditText.text.toString()
        val author = authorEditText.text.toString()
        val date = dateEditText.text.toString()
        val imageUrl = imageUrlEditText.text.toString()

        if (title.isNotEmpty() && summary.isNotEmpty() && content.isNotEmpty() && author.isNotEmpty() && date.isNotEmpty()) {
            val updatedNews = mapOf(
                "title" to title,
                "summary" to summary,
                "content" to content,
                "author" to author,
                "date" to date,
                "imageUrl" to imageUrl
            )

            db.collection("news").document(newsId!!).update(updatedNews)
                .addOnSuccessListener {
                    Toast.makeText(this, "Noticia actualizada con éxito", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .addOnFailureListener { 
                    Toast.makeText(this, "Error al actualizar la noticia", Toast.LENGTH_SHORT).show()
                }
        } else {
            Toast.makeText(this, "Por favor, complete todos los campos", Toast.LENGTH_SHORT).show()
        }
    }
}