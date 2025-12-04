package com.example.super_project_hype

import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class ProfileActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var authHelper: AuthHelper
    private lateinit var avatarHelper: AvatarHelper
    private lateinit var sharedPreferences: SharedPreferences
    private var currentUserId: Long = -1
    private lateinit var currentUser: User

    // Для выбора изображения из галереи
    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { handleImageSelection(it) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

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

        loadUserInfo()
        setupUI()
        loadUserStats()
        loadUserAvatar() // ТОЛЬКО ЗАГРУЗКА АВАТАРКИ, БЕЗ ТЕСТОВ
    }

    private fun loadUserInfo() {
        val user = authHelper.getUserInfo(currentUserId)
        if (user == null) {
            Toast.makeText(this, "Ошибка загрузки профиля", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        currentUser = user
    }

    private fun setupUI() {
        val backBtn = findViewById<Button>(R.id.backBtn)
        val usernameTextView = findViewById<TextView>(R.id.usernameTextView)
        val emailTextView = findViewById<TextView>(R.id.emailTextView)
        val registerDateTextView = findViewById<TextView>(R.id.registerDateTextView)
        val usernameEditText = findViewById<EditText>(R.id.usernameEditText)
        val currentPasswordEditText = findViewById<EditText>(R.id.currentPasswordEditText)
        val newPasswordEditText = findViewById<EditText>(R.id.newPasswordEditText)
        val confirmPasswordEditText = findViewById<EditText>(R.id.confirmPasswordEditText)
        val updateUsernameBtn = findViewById<Button>(R.id.updateUsernameBtn)
        val updatePasswordBtn = findViewById<Button>(R.id.updatePasswordBtn)
        val profileAvatar = findViewById<ImageView>(R.id.profileAvatar)
        val changeAvatarBtn = findViewById<Button>(R.id.changeAvatarBtn)
        val myPostsBtn = findViewById<Button>(R.id.myPostsBtn)

        // Убираем все фоны
        profileAvatar.background = null
        profileAvatar.setBackgroundColor(Color.TRANSPARENT)

        // Заполняем информацию о пользователе
        usernameTextView.text = currentUser.username
        emailTextView.text = currentUser.email

        // Форматируем дату регистрации
        val formattedDate = formatRegisterDate(currentUser.registerDate)
        registerDateTextView.text = "Зарегистрирован: $formattedDate"

        usernameEditText.setText(currentUser.username)

        backBtn.setOnClickListener {
            finish()
        }

        // Клик по аватарке для изменения
        profileAvatar.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        changeAvatarBtn.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        myPostsBtn.setOnClickListener {
            val intent = Intent(this, MyPostsActivity::class.java).apply {
                putExtra("USER_ID", currentUserId)
            }
            startActivity(intent)
        }

        updateUsernameBtn.setOnClickListener {
            val newUsername = usernameEditText.text.toString().trim()

            if (newUsername.isEmpty()) {
                Toast.makeText(this, "Введите новый никнейм", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (newUsername == currentUser.username) {
                Toast.makeText(this, "Это ваш текущий никнейм", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (updateUsername(newUsername)) {
                currentUser = currentUser.copy(username = newUsername)
                usernameTextView.text = newUsername
                Toast.makeText(this, "Никнейм успешно обновлен", Toast.LENGTH_SHORT).show()

                loadUserStats()

                val intent = Intent(this, MainActivity::class.java).apply {
                    putExtra("USER_ID", currentUserId)
                    flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                startActivity(intent)
            } else {
                Toast.makeText(this, "Ошибка обновления никнейма (возможно, уже занят)", Toast.LENGTH_SHORT).show()
            }
        }

        updatePasswordBtn.setOnClickListener {
            val currentPassword = currentPasswordEditText.text.toString().trim()
            val newPassword = newPasswordEditText.text.toString().trim()
            val confirmPassword = confirmPasswordEditText.text.toString().trim()

            if (currentPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (newPassword != confirmPassword) {
                Toast.makeText(this, "Новые пароли не совпадают", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (newPassword.length < 6) {
                Toast.makeText(this, "Новый пароль должен содержать минимум 6 символов", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (updatePassword(currentPassword, newPassword)) {
                Toast.makeText(this, "Пароль успешно изменен", Toast.LENGTH_SHORT).show()
                currentPasswordEditText.text.clear()
                newPasswordEditText.text.clear()
                confirmPasswordEditText.text.clear()
            } else {
                Toast.makeText(this, "Неверный текущий пароль", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadUserStats() {
        val statsTextView = findViewById<TextView>(R.id.statsTextView)

        val userStats = dbHelper.getUserStats(currentUserId)
        val favoritesCount = userStats["favorites"] ?: 0
        val postsCount = userStats["posts"] ?: 0

        val statsText = """
            📊 Ваша активность:
            
            ❤️ Избранное: $favoritesCount материалов
            📝 Ваши посты: $postsCount
            
            Продолжайте в том же духе!
            """.trimIndent()

        statsTextView.text = statsText
    }

    private fun loadUserAvatar() {
        val profileAvatar = findViewById<ImageView>(R.id.profileAvatar)

        // Пытаемся загрузить аватарку из файла
        val avatarBitmap = avatarHelper.loadAvatar(currentUserId)

        if (avatarBitmap != null) {
            // Устанавливаем загруженную аватарку
            profileAvatar.setImageBitmap(avatarBitmap)
            profileAvatar.scaleType = ImageView.ScaleType.CENTER_CROP
            profileAvatar.setBackgroundColor(Color.TRANSPARENT)

            saveAvatarInfo()
        } else {
            // Устанавливаем дефолтную иконку
            profileAvatar.setImageResource(android.R.drawable.ic_menu_myplaces)
            profileAvatar.scaleType = ImageView.ScaleType.CENTER_INSIDE
            profileAvatar.setBackgroundColor(Color.TRANSPARENT)
        }
    }

    private fun handleImageSelection(uri: Uri) {
        try {
            // Получаем Bitmap из URI
            val bitmap = getBitmapFromUri(uri)

            if (bitmap != null) {
                // Создаем круглую версию аватарки
                val circularBitmap = createCircularBitmap(bitmap)

                // Сохраняем аватарку
                val success = avatarHelper.saveAvatar(currentUserId, circularBitmap)

                if (success) {
                    Toast.makeText(this, "Аватар обновлен!", Toast.LENGTH_SHORT).show()

                    // Обновляем отображение аватарки в профиле
                    val profileAvatar = findViewById<ImageView>(R.id.profileAvatar)
                    profileAvatar.setImageBitmap(circularBitmap)
                    profileAvatar.scaleType = ImageView.ScaleType.CENTER_CROP
                    profileAvatar.setBackgroundColor(Color.TRANSPARENT)

                    saveAvatarInfo()
                } else {
                    Toast.makeText(this, "Ошибка сохранения аватара", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Не удалось загрузить изображение", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Ошибка: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun saveAvatarInfo() {
        val editor = sharedPreferences.edit()
        editor.putLong("avatar_last_updated_$currentUserId", System.currentTimeMillis())
        editor.apply()
    }

    private fun getBitmapFromUri(uri: Uri): Bitmap? {
        return try {
            val inputStream = contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            inputStream?.close()

            bitmap?.let { fixImageOrientation(uri, it) }
        } catch (e: Exception) {
            null
        }
    }

    private fun fixImageOrientation(uri: Uri, bitmap: Bitmap): Bitmap {
        return try {
            val inputStream = contentResolver.openInputStream(uri)
            val exif = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                ExifInterface(inputStream!!)
            } else {
                ExifInterface(uri.path!!)
            }
            inputStream?.close()

            val orientation = exif.getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )

            val matrix = Matrix()
            when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
                ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
                ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            }

            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        } catch (e: Exception) {
            bitmap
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

        // Создаем маску в виде круга
        canvas.drawARGB(0, 0, 0, 0)
        canvas.drawCircle(size / 2f, size / 2f, size / 2f, paint)

        // Применяем маску к исходному bitmap
        paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)

        // Обрезаем до квадрата (центр изображения)
        val x = (bitmap.width - size) / 2
        val y = (bitmap.height - size) / 2
        val croppedBitmap = Bitmap.createBitmap(bitmap, x, y, size, size)

        canvas.drawBitmap(croppedBitmap, rect, rect, paint)

        return output
    }

    private fun updateUsername(newUsername: String): Boolean {
        return dbHelper.updateUsername(currentUserId, newUsername)
    }

    private fun updatePassword(currentPassword: String, newPassword: String): Boolean {
        return dbHelper.updatePassword(currentUserId, currentPassword, newPassword)
    }

    private fun formatRegisterDate(dateString: String): String {
        return try {
            if (dateString.contains(" ")) {
                val parts = dateString.split(" ")
                parts[0]
            } else {
                dateString
            }
        } catch (e: Exception) {
            dateString
        }
    }

    override fun onResume() {
        super.onResume()
        loadUserStats()
        loadUserAvatar()
    }
}