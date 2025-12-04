package com.example.super_project_hype

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MyPostsActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: ItemAdapter
    private var currentUserId: Long = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_posts)

        currentUserId = intent.getLongExtra("USER_ID", -1)
        if (currentUserId == -1L) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        dbHelper = DatabaseHelper(this)
        setupUI()
        loadMyPosts()
    }

    private fun setupUI() {
        val backBtn = findViewById<Button>(R.id.backBtn)
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        val title = findViewById<TextView>(R.id.titleTextView)

        title.text = "Мои посты"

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
            onDeleteClick = { content ->
                deletePost(content)
            },
            currentUserId = currentUserId,
            dbHelper = dbHelper,
            showDeleteButton = true // Показываем кнопку удаления
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    private fun loadMyPosts() {
        val myPosts = dbHelper.getContentByUser(currentUserId)
        if (myPosts.isEmpty()) {
            Toast.makeText(this, "У вас пока нет постов", Toast.LENGTH_SHORT).show()
        }
        adapter.updateItems(myPosts)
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
        adapter.updateItems(dbHelper.getContentByUser(currentUserId))
    }

    private fun deletePost(content: ContentItem) {
        val deleted = dbHelper.deleteContent(content.id, currentUserId)
        if (deleted) {
            Toast.makeText(this, "Пост удален", Toast.LENGTH_SHORT).show()
            loadMyPosts() // Обновляем список
        } else {
            Toast.makeText(this, "Ошибка удаления поста", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()
        loadMyPosts()
    }
}