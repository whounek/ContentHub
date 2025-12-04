package com.example.super_project_hype

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class CategoriesActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var categoriesAdapter: CategoriesAdapter
    private var currentUserId: Long = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_categories)

        currentUserId = intent.getLongExtra("USER_ID", -1)
        if (currentUserId == -1L) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        dbHelper = DatabaseHelper(this)

        setupUI()
        loadCategories()
    }

    private fun setupUI() {
        val backBtn = findViewById<Button>(R.id.backBtn)
        val recyclerView = findViewById<RecyclerView>(R.id.categoriesRecyclerView)
        val title = findViewById<TextView>(R.id.titleTextView)

        title.text = "Категории"

        backBtn.setOnClickListener {
            finish()
        }

        // Настройка RecyclerView с GridLayout
        recyclerView.layoutManager = GridLayoutManager(this, 2)
        categoriesAdapter = CategoriesAdapter(emptyList()) { category ->
            openCategoryContent(category)
        }
        recyclerView.adapter = categoriesAdapter
    }

    private fun loadCategories() {
        val categories = dbHelper.getAllCategories()
        if (categories.isEmpty()) {
            Toast.makeText(this, "Категории не найдены", Toast.LENGTH_SHORT).show()
        }
        categoriesAdapter.updateCategories(categories)
    }

    private fun openCategoryContent(category: Category) {
        val intent = Intent(this, CategoryContentActivity::class.java).apply {
            putExtra("CATEGORY_ID", category.id)
            putExtra("CATEGORY_NAME", category.name)
            putExtra("USER_ID", currentUserId)
        }
        startActivity(intent)
    }
}