package com.example.super_project_hype

import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: ItemAdapter
    private lateinit var authHelper: AuthHelper
    private lateinit var avatarHelper: AvatarHelper
    private lateinit var sharedPreferences: SharedPreferences
    private val contentList = mutableListOf<ContentItem>()
    private var currentUserId: Long = -1
    private var currentUsername: String = ""
    private var favoritesMode: Boolean = false
    private var lastAvatarUpdateTime: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN

        setContentView(R.layout.activity_main)

        currentUserId = intent.getLongExtra("USER_ID", -1)
        if (currentUserId == -1L) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        dbHelper = DatabaseHelper(this)
        authHelper = AuthHelper(this)
        avatarHelper = AvatarHelper(this)
        sharedPreferences = getSharedPreferences("user_prefs", MODE_PRIVATE)

        val user = authHelper.getUserInfo(currentUserId)
        currentUsername = user?.username ?: "Пользователь"

        setupUI()
        loadLatestContent()

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (favoritesMode) {
                    favoritesMode = false
                    loadLatestContent()
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })
    }

    private fun setupUI() {
        val welcomeText = findViewById<TextView>(R.id.welcomeText)
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        val viewAllBtn = findViewById<Button>(R.id.viewAllBtn)
        val favoritesBtn = findViewById<Button>(R.id.favoritesBtn)
        val categoriesBtn = findViewById<Button>(R.id.categoriesBtn)
        val searchBtn = findViewById<Button>(R.id.searchBtn)
        val logoutBtn = findViewById<Button>(R.id.logoutBtn)
        val createPostBtn = findViewById<Button>(R.id.createPostBtn)
        val profileButton = findViewById<ImageView>(R.id.profileButton)

        welcomeText.text = "Добро пожаловать, $currentUsername!"

        // Загружаем аватарку пользователя
        loadUserAvatar(profileButton)

        adapter = ItemAdapter(
            items = contentList,
            onItemClick = { content ->
                openContentDetails(content)
            },
            onFavoriteClick = { content ->
                toggleFavorite(content)
                if (favoritesMode) {
                    loadFavorites()
                }
            },
            currentUserId = currentUserId,
            dbHelper = dbHelper
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        viewAllBtn.setOnClickListener {
            favoritesMode = false
            loadAllContent()
        }

        favoritesBtn.setOnClickListener {
            favoritesMode = true
            loadFavorites()
        }

        categoriesBtn.setOnClickListener {
            val intent = Intent(this, CategoriesActivity::class.java)
            intent.putExtra("USER_ID", currentUserId)
            startActivity(intent)
        }

        searchBtn.setOnClickListener {
            val intent = Intent(this, SearchActivity::class.java)
            intent.putExtra("USER_ID", currentUserId)
            startActivity(intent)
        }

        createPostBtn.setOnClickListener {
            val intent = Intent(this, CreatePostActivity::class.java)
            intent.putExtra("USER_ID", currentUserId)
            startActivity(intent)
        }

        profileButton.setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            intent.putExtra("USER_ID", currentUserId)
            startActivity(intent)
        }

        logoutBtn.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun loadUserAvatar(profileImageView: ImageView) {
        // ОЧЕНЬ ВАЖНО: Убираем ВСЕ фоны и стили
        profileImageView.background = null
        profileImageView.setBackgroundColor(Color.TRANSPARENT)

        // Пытаемся загрузить аватарку из файла
        val avatarBitmap = avatarHelper.loadAvatar(currentUserId)

        if (avatarBitmap != null) {
            // Создаем круглую версию аватарки
            val circularBitmap = createCircularBitmap(avatarBitmap)

            // Устанавливаем загруженную аватарку
            profileImageView.setImageBitmap(circularBitmap)
            profileImageView.scaleType = ImageView.ScaleType.FIT_CENTER

            // Сохраняем время последней загрузки
            lastAvatarUpdateTime = sharedPreferences.getLong("avatar_last_updated_$currentUserId", 0)

            // Логи для отладки
            android.util.Log.d("MainActivity", "Аватар установлен: ${circularBitmap.width}x${circularBitmap.height}")
        } else {
            // Устанавливаем дефолтную иконку
            profileImageView.setImageResource(android.R.drawable.ic_menu_myplaces)
            profileImageView.scaleType = ImageView.ScaleType.CENTER_INSIDE
            profileImageView.clearColorFilter()
        }
    }

    private fun createCircularBitmap(bitmap: Bitmap): Bitmap {
        val size = minOf(bitmap.width, bitmap.height)
        val output = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val paint = Paint()
        val rect = Rect(0, 0, size, size)

        paint.isAntiAlias = true
        paint.isFilterBitmap = true
        paint.isDither = true

        // Рисуем круглую маску
        canvas.drawARGB(0, 0, 0, 0)
        paint.color = Color.RED // Временно красный для теста
        canvas.drawCircle(size / 2f, size / 2f, size / 2f, paint)

        // Применяем маску
        paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)

        // Обрезаем до квадрата (центр изображения)
        val x = (bitmap.width - size) / 2
        val y = (bitmap.height - size) / 2
        val croppedBitmap = Bitmap.createBitmap(bitmap, x, y, size, size)

        canvas.drawBitmap(croppedBitmap, rect, rect, paint)

        // Логи для отладки
        android.util.Log.d("MainActivity", "Создан круглый bitmap: ${output.width}x${output.height}")

        return output
    }

    private fun checkAvatarUpdate() {
        val currentUpdateTime = sharedPreferences.getLong("avatar_last_updated_$currentUserId", 0)
        if (currentUpdateTime > lastAvatarUpdateTime) {
            val profileButton = findViewById<ImageView>(R.id.profileButton)
            loadUserAvatar(profileButton)
        }
    }

    // ... остальные методы без изменений ...
    private fun loadLatestContent() {
        favoritesMode = false
        contentList.clear()
        val allContent = dbHelper.getAllContent()
        val sortedContent = allContent.sortedByDescending { it.createdDate }
        contentList.addAll(sortedContent)
        adapter.notifyDataSetChanged()

        if (contentList.isEmpty()) {
            Toast.makeText(this, "Контент не найден", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Загружено ${contentList.size} материалов", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadAllContent() {
        favoritesMode = false
        contentList.clear()
        val allContent = dbHelper.getAllContent()
        contentList.addAll(allContent)
        adapter.notifyDataSetChanged()

        Toast.makeText(this, "Загружено ${contentList.size} материалов", Toast.LENGTH_SHORT).show()
    }

    private fun loadFavorites() {
        favoritesMode = true
        contentList.clear()
        val favorites = dbHelper.getUserFavorites(currentUserId)
        contentList.addAll(favorites)
        adapter.notifyDataSetChanged()

        if (contentList.isEmpty()) {
            Toast.makeText(this, "У вас пока нет избранного", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Избранное: ${contentList.size} материалов", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openContentDetails(content: ContentItem) {
        dbHelper.incrementViews(content.id)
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

        adapter.updateItems(contentList)
    }

    override fun onResume() {
        super.onResume()
        if (favoritesMode) {
            loadFavorites()
        } else {
            loadLatestContent()
        }

        checkAvatarUpdate()
    }
}