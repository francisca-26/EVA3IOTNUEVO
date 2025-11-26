package com.example.appdeautenticacin

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.MenuItem
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.widget.Toolbar
import com.google.firebase.firestore.FirebaseFirestore

class AddNewsActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_news)

        val toolbar = findViewById<Toolbar>(R.id.toolbar_add_news)
        setSupportActionBar(toolbar)
        supportActionBar?.title = "Agregar Noticia"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        db = FirebaseFirestore.getInstance()

        val titleEditText = findViewById<EditText>(R.id.titleEditText)
        val summaryEditText = findViewById<EditText>(R.id.summaryEditText)
        val contentEditText = findViewById<EditText>(R.id.contentEditText)
        val authorEditText = findViewById<EditText>(R.id.authorEditText)
        val dateEditText = findViewById<EditText>(R.id.dateEditText)
        val imageUrlEditText = findViewById<EditText>(R.id.imageUrlEditText)
        val saveButton = findViewById<Button>(R.id.saveButton)

        saveButton.setOnClickListener {
            val title = titleEditText.text.toString()
            val summary = summaryEditText.text.toString()
            val content = contentEditText.text.toString()
            val author = authorEditText.text.toString()
            val date = dateEditText.text.toString()
            val imageUrl = imageUrlEditText.text.toString()

            if (title.isNotEmpty() && summary.isNotEmpty() && content.isNotEmpty() && author.isNotEmpty() && date.isNotEmpty()) {
                val news = hashMapOf(
                    "title" to title,
                    "summary" to summary,
                    "content" to content,
                    "author" to author,
                    "date" to date,
                    "imageUrl" to imageUrl
                )

                db.collection("news")
                    .add(news)
                    .addOnSuccessListener { documentReference ->
                        finish()
                    }
                    .addOnFailureListener { e ->
                        // Error
                    }
            }
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}