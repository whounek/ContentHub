package com.example.super_project_hype

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class SearchActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: ItemAdapter
    private var currentUserId: Long = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search)

        currentUserId = intent.getLongExtra("USER_ID", -1)
        if (currentUserId == -1L) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        dbHelper = DatabaseHelper(this)

        setupUI()
    }

    private fun setupUI() {
        val backBtn = findViewById<Button>(R.id.backBtn)
        val searchEditText = findViewById<EditText>(R.id.searchEditText)
        val searchButton = findViewById<ImageButton>(R.id.searchButton)
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        val resultsText = findViewById<TextView>(R.id.resultsText)

        backBtn.setOnClickListener {
            finish()
        }

        adapter = ItemAdapter(
            items = emptyList(),
            onItemClick = { content ->
                openContentDetails(content)
            },
            onFavoriteClick = { content ->
                toggleFavorite(content)
            },
            currentUserId = currentUserId,
            dbHelper = dbHelper
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        searchButton.setOnClickListener {
            val query = searchEditText.text.toString().trim()
            if (query.isNotEmpty()) {
                searchContent(query)
            }
        }

        // Поиск при нажатии Enter
        searchEditText.setOnEditorActionListener { _, _, _ ->
            val query = searchEditText.text.toString().trim()
            if (query.isNotEmpty()) {
                searchContent(query)
            }
            true
        }
    }

    private fun searchContent(query: String) {
        val results = dbHelper.searchContent(query)
        val resultsText = findViewById<TextView>(R.id.resultsText)

        if (results.isEmpty()) {
            resultsText.text = "Ничего не найдено по запросу: \"$query\""
            Toast.makeText(this, "Ничего не найдено", Toast.LENGTH_SHORT).show()
        } else {
            resultsText.text = "Найдено ${results.size} результатов по запросу: \"$query\""
        }

        adapter.updateItems(results)
    }

    private fun openContentDetails(content: ContentItem) {
        val intent = Intent(this, ContentDetailActivity::class.java).apply {
            putExtra("CONTENT_ID", content.id)
            putExtra("USER_ID", currentUserId)
        }
        startActivity(intent)
    }

    private fun toggleFavorite(content: ContentItem) {
        val isFavorite = dbHelper.isContentInFavorites(currentUserId, content.id)
        if (isFavorite) {
            dbHelper.removeFromFavorites(currentUserId, content.id)
            Toast.makeText(this, "Удалено из избранного", Toast.LENGTH_SHORT).show()
        } else {
            dbHelper.addToFavorites(currentUserId, content.id)
            Toast.makeText(this, "Добавлено в избранное", Toast.LENGTH_SHORT).show()
        }
        // Обновляем список после изменения
        val currentQuery = findViewById<EditText>(R.id.searchEditText).text.toString().trim()
        if (currentQuery.isNotEmpty()) {
            searchContent(currentQuery)
        }
    }
}