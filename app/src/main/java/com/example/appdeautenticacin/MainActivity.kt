package com.example.appdeautenticacin

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var newsAdapter: NewsAdapter
    private val newsList = mutableListOf<News>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        if (auth.currentUser == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.title = "Noticias de IOT"

        val fab = findViewById<FloatingActionButton>(R.id.fab)
        fab.setOnClickListener {
            startActivity(Intent(this, AddNewsActivity::class.java))
        }

        val recyclerView = findViewById<RecyclerView>(R.id.newsRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        newsAdapter = NewsAdapter(newsList) { newsId ->
            deleteNews(newsId)
        }
        recyclerView.adapter = newsAdapter

        loadNews()
    }

    private fun deleteNews(newsId: String) {
        db.collection("news").document(newsId).delete()
            .addOnSuccessListener {
                Toast.makeText(this, "Noticia eliminada", Toast.LENGTH_SHORT).show()
                loadNews() // Recargar la lista
            }
            .addOnFailureListener { 
                Toast.makeText(this, "Error al eliminar la noticia", Toast.LENGTH_SHORT).show()
            }
    }

    private fun loadNews() {
        db.collection("news").get()
            .addOnSuccessListener { result ->
                newsList.clear()
                for (document in result) {
                    val news = News(
                        document.id,
                        document.getString("title") ?: "",
                        document.getString("summary") ?: "",
                        document.getString("imageUrl")
                    )
                    newsList.add(news)
                }
                newsAdapter.notifyDataSetChanged()
            }
            .addOnFailureListener { exception ->
                // Handle error
            }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_logout) {
            auth.signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onResume() {
        super.onResume()
        if (auth.currentUser != null) {
            loadNews()
        }
    }
}