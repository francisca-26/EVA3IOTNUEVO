package com.example.appdeautenticacin

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.widget.Toolbar
import com.bumptech.glide.Glide
import com.google.firebase.firestore.FirebaseFirestore

class NewsDetailActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_news_detail)

        // Toolbar setup
        val toolbar = findViewById<Toolbar>(R.id.toolbar_news_detail)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        db = FirebaseFirestore.getInstance()

        val newsId = intent.getStringExtra("news_id")

        val titleTextView = findViewById<TextView>(R.id.newsDetailTitleTextView)
        val contentTextView = findViewById<TextView>(R.id.newsDetailContentTextView)
        val imageView = findViewById<ImageView>(R.id.newsDetailImageView)

        if (newsId != null) {
            db.collection("news").document(newsId).get()
                .addOnSuccessListener { document ->
                    if (document != null) {
                        val title = document.getString("title")
                        supportActionBar?.title = title // Set toolbar title
                        titleTextView.text = title
                        contentTextView.text = document.getString("content")

                        val imageUrl = document.getString("imageUrl")
                        if (!imageUrl.isNullOrEmpty()) {
                            imageView.visibility = View.VISIBLE
                            Glide.with(this)
                                .load(imageUrl)
                                .into(imageView)
                        } else {
                            imageView.visibility = View.GONE
                        }
                    } else {
                        // No such document
                    }
                }
                .addOnFailureListener { exception ->
                    // Handle error
                }
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        // Handle arrow click here
        if (item.itemId == android.R.id.home) {
            finish() // close this activity and return to preview activity (if there is any)
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}