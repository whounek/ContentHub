package com.example.super_project_hype

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast

class CreatePostActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private var currentUserId: Long = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_post)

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
        val titleEditText = findViewById<EditText>(R.id.titleEditText)
        val descriptionEditText = findViewById<EditText>(R.id.descriptionEditText)
        val contentEditText = findViewById<EditText>(R.id.contentEditText)
        val authorEditText = findViewById<EditText>(R.id.authorEditText)
        val categorySpinner = findViewById<Spinner>(R.id.categorySpinner)
        val createPostBtn = findViewById<Button>(R.id.createPostBtn)

        backBtn.setOnClickListener {
            finish()
        }

        // Загружаем категории в Spinner
        val categories = dbHelper.getAllCategories()
        val categoryNames = categories.map { it.name }
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categoryNames)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        categorySpinner.adapter = adapter

        createPostBtn.setOnClickListener {
            val title = titleEditText.text.toString().trim()
            val description = descriptionEditText.text.toString().trim()
            val content = contentEditText.text.toString().trim()
            val author = authorEditText.text.toString().trim()
            val selectedCategoryName = categorySpinner.selectedItem.toString()

            if (title.isEmpty() || content.isEmpty() || author.isEmpty()) {
                Toast.makeText(this, "Заполните обязательные поля", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Находим ID выбранной категории
            val category = categories.find { it.name == selectedCategoryName }
            if (category == null) {
                Toast.makeText(this, "Ошибка выбора категории", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Создаем новый пост с ID пользователя
            val newRowId = dbHelper.createContent(
                title = title,
                description = description,
                contentText = content,
                author = author,
                categoryId = category.id,
                userId = currentUserId // Передаем ID пользователя
            )

            if (newRowId != -1L) {
                Toast.makeText(this, "Пост успешно создан!", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, MainActivity::class.java).apply {
                    putExtra("USER_ID", currentUserId)
                    flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(this, "Ошибка создания поста", Toast.LENGTH_SHORT).show()
            }
        }
    }
}