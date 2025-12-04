package com.example.super_project_hype

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat

class ContentDetailActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private var currentUserId: Long = -1
    private var contentId: Long = -1
    private var isFavorite: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_content_detail)

        // Получаем данные из Intent
        contentId = intent.getLongExtra("CONTENT_ID", -1)
        currentUserId = intent.getLongExtra("USER_ID", -1)

        if (contentId == -1L || currentUserId == -1L) {
            Toast.makeText(this, "Ошибка загрузки контента", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        dbHelper = DatabaseHelper(this)
        loadContentDetails()
        setupUI()
    }

    private fun loadContentDetails() {
        val content = dbHelper.getContentById(contentId)

        if (content != null) {
            // Заполняем данные
            findViewById<TextView>(R.id.detailTitle).text = content.title
            findViewById<TextView>(R.id.detailCategory).text = content.categoryName
            findViewById<TextView>(R.id.detailAuthor).text = "Автор: ${content.author}"
            findViewById<TextView>(R.id.detailViews).text = "Просмотров: ${content.viewsCount}"
            findViewById<TextView>(R.id.detailRating).text = "Рейтинг: ${String.format("%.1f", content.rating)}/5.0"
            findViewById<TextView>(R.id.detailDate).text = "Опубликовано: ${content.createdDate}"
            findViewById<TextView>(R.id.detailDescription).text = content.description
            findViewById<TextView>(R.id.detailContentText).text = content.contentText

            // Проверяем, в избранном ли контент
            isFavorite = dbHelper.isContentInFavorites(currentUserId, contentId)
            updateFavoriteButton()
        } else {
            Toast.makeText(this, "Контент не найден", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun setupUI() {
        val backBtn = findViewById<Button>(R.id.backBtn)
        val favoriteBtn = findViewById<ImageButton>(R.id.detailFavoriteBtn)

        backBtn.setOnClickListener {
            finish()
        }

        favoriteBtn.setOnClickListener {
            toggleFavorite()
        }
    }

    private fun toggleFavorite() {
        if (isFavorite) {
            // Удаляем из избранного
            val removed = dbHelper.removeFromFavorites(currentUserId, contentId)
            if (removed > 0) {
                isFavorite = false
                Toast.makeText(this, "Удалено из избранного", Toast.LENGTH_SHORT).show()
                updateFavoriteButton()
            }
        } else {
            // Добавляем в избранное
            val added = dbHelper.addToFavorites(currentUserId, contentId)
            if (added != -1L) {
                isFavorite = true
                Toast.makeText(this, "Добавлено в избранное", Toast.LENGTH_SHORT).show()
                updateFavoriteButton()
            }
        }
    }

    private fun updateFavoriteButton() {
        val favoriteBtn = findViewById<ImageButton>(R.id.detailFavoriteBtn)
        if (isFavorite) {
            favoriteBtn.setImageResource(android.R.drawable.btn_star_big_on)
            // Желтый цвет для избранного (как в основном меню)
            favoriteBtn.setColorFilter(ContextCompat.getColor(this, android.R.color.holo_orange_dark))
            favoriteBtn.contentDescription = "Удалить из избранного"
        } else {
            favoriteBtn.setImageResource(android.R.drawable.btn_star_big_off)
            // Серый цвет (как в основном меню)
            favoriteBtn.setColorFilter(ContextCompat.getColor(this, android.R.color.darker_gray))
            favoriteBtn.contentDescription = "Добавить в избранное"
        }
    }

    override fun onResume() {
        super.onResume()
        // Обновляем статус избранного при возвращении на экран
        isFavorite = dbHelper.isContentInFavorites(currentUserId, contentId)
        updateFavoriteButton()
    }
}