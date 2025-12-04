package com.example.super_project_hype

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class CategoryContentActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: ItemAdapter
    private var currentUserId: Long = -1
    private var categoryId: Int = -1
    private lateinit var categoryName: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_category_content)

        currentUserId = intent.getLongExtra("USER_ID", -1)
        categoryId = intent.getIntExtra("CATEGORY_ID", -1)
        categoryName = intent.getStringExtra("CATEGORY_NAME") ?: "Категория"

        if (currentUserId == -1L || categoryId == -1) {
            finish()
            return
        }

        dbHelper = DatabaseHelper(this)

        setupUI()
        loadCategoryContent()
    }

    private fun setupUI() {
        val backBtn = findViewById<Button>(R.id.backBtn)
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        val title = findViewById<TextView>(R.id.titleTextView)

        title.text = categoryName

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
    }

    private fun loadCategoryContent() {
        val contentList = dbHelper.getContentByCategory(categoryId)
        if (contentList.isEmpty()) {
            Toast.makeText(this, "В этой категории пока нет контента", Toast.LENGTH_SHORT).show()
        }
        adapter.updateItems(contentList)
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
        adapter.updateItems(dbHelper.getContentByCategory(categoryId))
    }
}