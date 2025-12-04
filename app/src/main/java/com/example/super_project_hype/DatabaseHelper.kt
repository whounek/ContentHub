package com.example.super_project_hype

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import android.util.Log
import kotlin.random.Random
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DatabaseHelper(context: Context) : SQLiteOpenHelper(
    context, DATABASE_NAME, null, DATABASE_VERSION
) {
    companion object {
        private const val DATABASE_NAME = "content_database.db"
        private const val DATABASE_VERSION = 3
        private const val TAG = "DatabaseHelper"

        // Таблицы
        const val TABLE_USERS = "users"
        const val TABLE_CATEGORIES = "categories"
        const val TABLE_CONTENT = "content"
        const val TABLE_USER_FAVORITES = "user_favorites"

        // Поля таблицы пользователей
        const val COLUMN_USER_ID = "user_id"
        const val COLUMN_USERNAME = "username"
        const val COLUMN_EMAIL = "email"
        const val COLUMN_PASSWORD = "password"
        const val COLUMN_REGISTER_DATE = "register_date"

        // Поля таблицы категорий
        const val COLUMN_CATEGORY_ID = "category_id"
        const val COLUMN_CATEGORY_NAME = "category_name"
        const val COLUMN_CATEGORY_DESCRIPTION = "description"

        // Поля таблицы контента
        const val COLUMN_CONTENT_ID = "content_id"
        const val COLUMN_TITLE = "title"
        const val COLUMN_DESCRIPTION = "description"
        const val COLUMN_CONTENT_TEXT = "content_text"
        const val COLUMN_AUTHOR = "author"
        const val COLUMN_CREATED_DATE = "created_date"
        const val COLUMN_VIEWS_COUNT = "views_count"
        const val COLUMN_RATING = "rating"
        const val COLUMN_CATEGORY_FK = "category_id_fk"
        const val COLUMN_USER_CREATOR_FK = "user_creator_fk"

        // Поля таблицы избранного
        const val COLUMN_FAVORITE_ID = "favorite_id"
        const val COLUMN_USER_FK = "user_id_fk"
        const val COLUMN_CONTENT_FK = "content_id_fk"
        const val COLUMN_ADDED_DATE = "added_date"
    }

    override fun onCreate(db: SQLiteDatabase) {
        // 1. Таблица пользователей
        val createUsersTable = """
            CREATE TABLE $TABLE_USERS (
                $COLUMN_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_USERNAME TEXT UNIQUE NOT NULL,
                $COLUMN_EMAIL TEXT UNIQUE NOT NULL,
                $COLUMN_PASSWORD TEXT NOT NULL,
                $COLUMN_REGISTER_DATE DATETIME DEFAULT CURRENT_TIMESTAMP
            )
        """.trimIndent()

        // 2. Таблица категорий
        val createCategoriesTable = """
            CREATE TABLE $TABLE_CATEGORIES (
                $COLUMN_CATEGORY_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_CATEGORY_NAME TEXT UNIQUE NOT NULL,
                $COLUMN_CATEGORY_DESCRIPTION TEXT
            )
        """.trimIndent()

        // 3. Таблица контента
        val createContentTable = """
            CREATE TABLE $TABLE_CONTENT (
                $COLUMN_CONTENT_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_TITLE TEXT NOT NULL,
                $COLUMN_DESCRIPTION TEXT,
                $COLUMN_CONTENT_TEXT TEXT NOT NULL,
                $COLUMN_AUTHOR TEXT,
                $COLUMN_CREATED_DATE DATETIME DEFAULT CURRENT_TIMESTAMP,
                $COLUMN_VIEWS_COUNT INTEGER DEFAULT 0,
                $COLUMN_RATING REAL DEFAULT 0.0,
                $COLUMN_CATEGORY_FK INTEGER NOT NULL,
                $COLUMN_USER_CREATOR_FK INTEGER,
                FOREIGN KEY ($COLUMN_CATEGORY_FK) REFERENCES $TABLE_CATEGORIES($COLUMN_CATEGORY_ID),
                FOREIGN KEY ($COLUMN_USER_CREATOR_FK) REFERENCES $TABLE_USERS($COLUMN_USER_ID)
            )
        """.trimIndent()

        // 4. Таблица избранного (связь пользователь-контент)
        val createFavoritesTable = """
            CREATE TABLE $TABLE_USER_FAVORITES (
                $COLUMN_FAVORITE_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_USER_FK INTEGER NOT NULL,
                $COLUMN_CONTENT_FK INTEGER NOT NULL,
                $COLUMN_ADDED_DATE DATETIME DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY ($COLUMN_USER_FK) REFERENCES $TABLE_USERS($COLUMN_USER_ID),
                FOREIGN KEY ($COLUMN_CONTENT_FK) REFERENCES $TABLE_CONTENT($COLUMN_CONTENT_ID),
                UNIQUE($COLUMN_USER_FK, $COLUMN_CONTENT_FK)
            )
        """.trimIndent()

        // Создаем таблицы
        db.execSQL(createUsersTable)
        db.execSQL(createCategoriesTable)
        db.execSQL(createContentTable)
        db.execSQL(createFavoritesTable)

        // Заполняем начальными данными
        insertInitialData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        Log.w(TAG, "Upgrading database from version $oldVersion to $newVersion")

        // Удаляем старые таблицы и создаем заново
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USER_FAVORITES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_CONTENT")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_CATEGORIES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")

        onCreate(db)
    }

    // 🔹 МЕТОД ДЛЯ НАЧАЛЬНОГО ЗАПОЛНЕНИЯ БД
    private fun insertInitialData(db: SQLiteDatabase) {
        Log.d(TAG, "Inserting initial data...")

        // 1. Добавляем тестовых пользователей
        val users = listOf(
            Triple("admin", "admin@example.com", "admin123"),
            Triple("john_doe", "john@example.com", "password123"),
            Triple("jane_smith", "jane@example.com", "qwerty456"),
            Triple("alex_wong", "alex@example.com", "alex2024"),
            Triple("maria_garcia", "maria@example.com", "maria789"),
            Triple("test_user", "test@example.com", "test123"),
            Triple("developer", "dev@example.com", "devpass"),
            Triple("content_creator", "creator@example.com", "create2024"),
            Triple("reader_user", "reader@example.com", "read789"),
            Triple("moderator", "mod@example.com", "modpass123")
        )

        users.forEach { (username, email, password) ->
            val values = ContentValues().apply {
                put(COLUMN_USERNAME, username)
                put(COLUMN_EMAIL, email)
                put(COLUMN_PASSWORD, password)
            }
            db.insert(TABLE_USERS, null, values)
        }

        // 2. Добавляем категории контента
        val categories = listOf(
            Pair("Технологии", "Последние новости в мире технологий, гаджеты и IT-тренды"),
            Pair("Наука", "Научные открытия, исследования и образовательные материалы"),
            Pair("Искусство", "Живопись, музыка, литература и другие виды искусства"),
            Pair("Спорт", "Спортивные события, новости и аналитика"),
            Pair("Путешествия", "Советы путешественникам, интересные места и маршруты"),
            Pair("Кулинария", "Рецепты, кулинарные советы и гастраномические новости"),
            Pair("Здоровье", "Медицина, фитнес, здоровый образ жизни"),
            Pair("Бизнес", "Экономика, стартапы, карьера и финансы"),
            Pair("Образование", "Обучение, курсы, саморазвитие"),
            Pair("Развлечения", "Кино, музыка, игры, юмор")
        )

        categories.forEach { (name, description) ->
            val values = ContentValues().apply {
                put(COLUMN_CATEGORY_NAME, name)
                put(COLUMN_CATEGORY_DESCRIPTION, description)
            }
            db.insert(TABLE_CATEGORIES, null, values)
        }

        // 3. Добавляем тестовый контент (25 ЗАПИСЕЙ)
        val contentList = listOf(
            ContentData(
                "Искусственный интеллект в 2024 году",
                "Обзор основных трендов развития ИИ",
                "В 2024 году искусственный интеллект продолжает стремительно развиваться. Основные направления: генеративный ИИ, мультимодальные модели, этика ИИ и внедрение в бизнес-процессы. Новые модели типа GPT-5 обещают революцию в обработке естественного языка. Крупные компании инвестируют миллиарды в разработку ИИ-систем для медицины, образования и творчества.",
                "Техноблогер",
                1,
                1
            ),
            ContentData(
                "Новое открытие в квантовой физике",
                "Ученые совершили прорыв в квантовых вычислениях",
                "Международная группа исследователей объявила о создании нового квантового процессора, способного решать задачи, недоступные классическим компьютерам. Процессор использует 100 кубитов и демонстрирует квантовое превосходство. Это открытие может ускорить разработку новых лекарств и материалов.",
                "Профессор Иванов",
                2,
                2
            ),
            ContentData(
                "Выставка Ван Гога в Москве",
                "Крупнейшая выставка работ знаменитого художника",
                "В московском музее изобразительных искусств открылась масштабная выставка, на которой представлено более 100 работ Винсента Ван Гога из разных музеев мира. Особое внимание привлекают 'Звездная ночь' и 'Подсолнухи'. Выставка продлится до конца года.",
                "Арт-критик",
                3,
                3
            ),
            ContentData(
                "Чемпионат мира по футболу 2024",
                "Обзор матчей и прогнозы на финал",
                "Чемпионат мира по футболу 2024 года поразил болельщиков неожиданными результатами. В финал вышли команды, которые не считались фаворитами. Особенно впечатлила игра сборной Японии, обыгравшей Бразилию со счетом 2:1.",
                "Спортивный аналитик",
                4,
                4
            ),
            ContentData(
                "10 лучших мест для посещения в Японии",
                "Путеводитель по самым красивым местам страны",
                "Япония - страна контрастов, где древние традиции сочетаются с высокими технологиями. Рекомендуем посетить: Киото (старинные храмы), Токио (неоновые огни), Фудзи (священная гора), Хиросиму (мемориал мира) и остров Хоккайдо (природа). Особенно красиво весной во время цветения сакуры.",
                "Travel Blogger",
                5,
                5
            ),
            ContentData(
                "Секреты итальянской пасты",
                "Как приготовить настоящую пасту карбонара",
                "Итальянская кухня славится своей простотой и изысканностью. Для настоящей карбонары нужны: гуанчиале, пекорино романо, яйца и черный перец. Никаких сливок! Важно правильно смешать ингредиенты при температуре не выше 60°C, чтобы соус получился кремовым, а яйца не свернулись.",
                "Шеф-повар",
                6,
                6
            ),
            ContentData(
                "Революция в солнечной энергетике",
                "Новые солнечные панели с КПД 40%",
                "Ученые разработали перовскитные солнечные элементы с рекордной эффективностью 40%. Эта технология может сделать солнечную энергию дешевле угольной. Панели легкие, гибкие и могут устанавливаться на любые поверхности.",
                "Эко-инженер",
                1,
                7
            ),
            ContentData(
                "Открытие новой экзопланеты",
                "Обнаружена планета с условиями для жизни",
                "Астрономы обнаружили экзопланету в зоне обитаемости звезды TRAPPIST-1. Планета имеет атмосферу и жидкую воду на поверхности. Это открытие увеличивает шансы найти внеземную жизнь.",
                "Доктор наук",
                2,
                8
            ),
            ContentData(
                "Современное искусство: тренды 2024",
                "Что актуально в мире contemporary art",
                "Основные тренды: цифровое искусство NFT, иммерсивные инсталляции, экологичное искусство и возрождение классических техник в новом прочтении. Художники все чаще обращаются к теме экологии и цифровой идентичности.",
                "Арт-куратор",
                3,
                9
            ),
            ContentData(
                "Подготовка к Олимпиаде-2024",
                "Как готовятся российские спортсмены",
                "Несмотря на санкции, российские спортсмены интенсивно готовятся к Олимпийским играм. Особые надежды возлагаются на гимнастику и плавание. Тренировки проходят на новых современных базах.",
                "Спорт-журналист",
                4,
                10
            ),
            ContentData(
                "Скрытые gem-ы Бали",
                "Места, которые не покажут туристам",
                "Вдали от туристических троп можно найти удивительные места: водопад Секумпул, деревня Пенгелипуран и кофейные плантации в горах. Местные гиды могут показать настоящий Бали без толп туристов.",
                "Путешественник",
                5,
                1
            ),
            ContentData(
                "Здоровое питание на каждый день",
                "Простые и полезные рецепты",
                "Как правильно сочетать продукты для максимальной пользы. Рецепты смузи, салатов и основных блюд на основе средиземноморской диеты. Советы по планированию питания на неделю.",
                "Нутрициолог",
                6,
                2
            ),
            ContentData(
                "Будущее электромобилей",
                "Что нас ждет в ближайшие 5 лет",
                "Тренды: беспроводная зарядка, аккумуляторы с запасом хода 1000 км, автономное вождение уровня 5 и интеграция с умными городами. К 2030 году 50% новых автомобилей будут электрическими.",
                "Автоэксперт",
                7,
                3
            ),
            ContentData(
                "Загадки черных дыр",
                "Новые данные от телескопа Event Horizon",
                "Ученые получили изображение тени черной дыры в галактике M87 с беспрецедентным разрешением. Открыты новые свойства аккреционных дисков. Это помогает лучше понять теорию относительности.",
                "Астрофизик",
                2,
                4
            ),
            ContentData(
                "История импрессионизма",
                "От Моне до наших дней",
                "Как направление, родившееся в Париже XIX века, повлияло на современное искусство. Анализ ключевых работ и техник. Выставки импрессионистов остаются самыми посещаемыми в мире.",
                "Искусствовед",
                3,
                5
            ),
            ContentData(
                "Йога для начинающих",
                "С чего начать практику",
                "Базовые асаны, техники дыхания и медитации. Как избежать травм и построить регулярную практику. Польза йоги для психического и физического здоровья доказана научно.",
                "Йога-инструктор",
                8,
                6
            ),
            ContentData(
                "Горные походы в Альпах",
                "Маршруты для разных уровней",
                "Подробные описания маршрутов: от легких дневных прогулок до многодневных треков. Советы по снаряжению и безопасности. Лучшее время для походов - с июня по сентябрь.",
                "Альпинист",
                5,
                7
            ),
            ContentData(
                "Домашний хлеб без глютена",
                "Рецепты для здорового питания",
                "Как испечь вкусный хлеб без глютена. Используем муку из миндаля, кокоса и риса. Секреты пышности и аромата. Рецепты для хлебопечки и духовки.",
                "Пекарь",
                6,
                8
            ),
            ContentData(
                "Кибербезопасность в 2024",
                "Новые угрозы и защита",
                "Анализ современных киберугроз: фишинг, ransomware, атаки на IoT. Рекомендации по защите персональных данных. Используйте двухфакторную аутентификацию и менеджеры паролей.",
                "Киберэксперт",
                1,
                9
            ),
            ContentData(
                "Медитация и mindfulness",
                "Научный подход к практике",
                "Как медитация влияет на мозг по данным нейробиологии. Техники для снижения стресса и повышения концентрации. 10 минут медитации в день могут изменить вашу жизнь.",
                "Психолог",
                9,
                10
            ),
            ContentData(
                "Виртуальная реальность в образовании",
                "Как VR меняет подход к обучению",
                "Школы и университеты внедряют VR-технологии для immersive обучения. Студенты могут 'посетить' Древний Рим или 'исследовать' клетку изнутри. Исследования показывают повышение запоминаемости на 30%.",
                "EdTech эксперт",
                1,
                1
            ),
            ContentData(
                "Марсианская миссия 2024",
                "Новые открытия на Красной планете",
                "Марсоход Perseverance обнаружил признаки древней речной дельты. Образцы грунта могут содержать следы древней жизни. NASA планирует доставить образцы на Землю к 2030 году.",
                "Космический исследователь",
                2,
                2
            ),
            ContentData(
                "Цифровой детокс",
                "Как уменьшить время у экрана",
                "Средний человек проводит 6 часов в день со смартфоном. Практические советы по цифровому детоксу: отключение уведомлений, установка лимитов, цифровые субботы.",
                "Психолог здоровья",
                9,
                3
            ),
            ContentData(
                "Стартапы в сфере EdTech",
                "Образовательные технологии будущего",
                "Анализ самых перспективных стартапов в образовательных технологиях. ИИ-репетиторы, адаптивные платформы, геймификация обучения. Инвестиции в EdTech растут на 20% ежегодно.",
                "Бизнес-аналитик",
                8,
                4
            ),
            ContentData(
                "Тайская кухня для начинающих",
                "Осваиваем пад тай и том ям",
                "Основные ингредиенты тайской кухни: лемонграсс, галангал, каффир-лайм. Пошаговые рецепты классических блюд. Как адаптировать остроту под свой вкус.",
                "Шеф-повар",
                6,
                5
            )
        )

        // Генерируем случайные даты за последний год
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val calendar = java.util.Calendar.getInstance()

        contentList.forEachIndexed { index, content ->
            calendar.time = Date()
            calendar.add(java.util.Calendar.DAY_OF_YEAR, -Random.nextInt(0, 365))
            calendar.add(java.util.Calendar.HOUR, -Random.nextInt(0, 24))
            val randomDate = dateFormat.format(calendar.time)

            val values = ContentValues().apply {
                put(COLUMN_TITLE, content.title)
                put(COLUMN_DESCRIPTION, content.description)
                put(COLUMN_CONTENT_TEXT, content.contentText)
                put(COLUMN_AUTHOR, content.author)
                put(COLUMN_CATEGORY_FK, content.categoryId)
                put(COLUMN_USER_CREATOR_FK, content.userCreatorId)
                put(COLUMN_VIEWS_COUNT, Random.nextInt(100, 50000))
                put(COLUMN_RATING, Random.nextDouble(3.5, 5.0))
                put(COLUMN_CREATED_DATE, randomDate)
            }
            db.insert(TABLE_CONTENT, null, values)
        }

        // 4. Добавляем некоторые записи в избранное для тестовых пользователей
        for (userId in 1..5) {
            for (contentId in 1..10) {
                if (Random.nextBoolean()) {
                    val values = ContentValues().apply {
                        put(COLUMN_USER_FK, userId)
                        put(COLUMN_CONTENT_FK, contentId)
                    }
                    db.insert(TABLE_USER_FAVORITES, null, values)
                }
            }
        }

        Log.d(TAG, "Initial data inserted successfully: ${contentList.size} content items")
    }

    // 🔹 МЕТОДЫ ДЛЯ ПОЛЬЗОВАТЕЛЕЙ
    fun registerUser(username: String, email: String, password: String): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_USERNAME, username)
            put(COLUMN_EMAIL, email)
            put(COLUMN_PASSWORD, password)
        }
        return db.insert(TABLE_USERS, null, values)
    }

    fun loginUser(username: String, password: String): Long {
        val db = readableDatabase
        val query = """
            SELECT $COLUMN_USER_ID FROM $TABLE_USERS 
            WHERE $COLUMN_USERNAME = ? AND $COLUMN_PASSWORD = ?
        """.trimIndent()

        val cursor = db.rawQuery(query, arrayOf(username, password))
        return if (cursor.moveToFirst()) {
            cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_USER_ID))
        } else {
            -1L
        }.also { cursor.close() }
    }

    fun getUserInfo(userId: Long): User? {
        val db = readableDatabase
        val query = """
            SELECT * FROM $TABLE_USERS 
            WHERE $COLUMN_USER_ID = ?
        """.trimIndent()

        val cursor = db.rawQuery(query, arrayOf(userId.toString()))

        return if (cursor.moveToFirst()) {
            User(
                id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)),
                username = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USERNAME)),
                email = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)),
                registerDate = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_REGISTER_DATE))
            )
        } else {
            null
        }.also { cursor.close() }
    }

    // 🔹 ОБНОВЛЕНИЕ НИКНЕЙМА
    fun updateUsername(userId: Long, newUsername: String): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_USERNAME, newUsername)
        }

        return try {
            val rowsAffected = db.update(
                TABLE_USERS,
                values,
                "$COLUMN_USER_ID = ?",
                arrayOf(userId.toString())
            )
            rowsAffected > 0
        } catch (e: Exception) {
            Log.e(TAG, "Error updating username", e)
            false
        }
    }

    // 🔹 ОБНОВЛЕНИЕ ПАРОЛЯ
    fun updatePassword(userId: Long, currentPassword: String, newPassword: String): Boolean {
        val db = readableDatabase

        // Сначала проверяем текущий пароль
        val checkQuery = """
            SELECT COUNT(*) FROM $TABLE_USERS 
            WHERE $COLUMN_USER_ID = ? AND $COLUMN_PASSWORD = ?
        """.trimIndent()

        val cursor = db.rawQuery(checkQuery, arrayOf(userId.toString(), currentPassword))
        val isValid = if (cursor.moveToFirst()) {
            cursor.getInt(0) > 0
        } else {
            false
        }
        cursor.close()

        if (!isValid) {
            return false
        }

        // Обновляем пароль
        val updateDb = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_PASSWORD, newPassword)
        }

        val rowsAffected = updateDb.update(
            TABLE_USERS,
            values,
            "$COLUMN_USER_ID = ?",
            arrayOf(userId.toString())
        )

        return rowsAffected > 0
    }

    // 🔹 МЕТОДЫ ДЛЯ КОНТЕНТА
    fun getAllContent(): List<ContentItem> {
        val contentList = mutableListOf<ContentItem>()
        val db = readableDatabase

        // Проверяем, существует ли колонка user_creator_fk
        val tableInfoCursor = db.rawQuery("PRAGMA table_info($TABLE_CONTENT)", null)
        var hasUserCreatorColumn = false
        while (tableInfoCursor.moveToNext()) {
            val columnName = tableInfoCursor.getString(1) // name находится во второй колонке
            if (columnName == COLUMN_USER_CREATOR_FK) {
                hasUserCreatorColumn = true
                break
            }
        }
        tableInfoCursor.close()

        // Создаем запрос
        val query = if (hasUserCreatorColumn) {
            """
            SELECT c.*, cat.$COLUMN_CATEGORY_NAME 
            FROM $TABLE_CONTENT c
            LEFT JOIN $TABLE_CATEGORIES cat ON c.$COLUMN_CATEGORY_FK = cat.$COLUMN_CATEGORY_ID
            ORDER BY c.$COLUMN_CREATED_DATE DESC
            """
        } else {
            """
            SELECT c.*, cat.$COLUMN_CATEGORY_NAME 
            FROM $TABLE_CONTENT c
            LEFT JOIN $TABLE_CATEGORIES cat ON c.$COLUMN_CATEGORY_FK = cat.$COLUMN_CATEGORY_ID
            ORDER BY c.$COLUMN_CREATED_DATE DESC
            """
        }

        val cursor = db.rawQuery(query.trimIndent(), null)

        while (cursor.moveToNext()) {
            try {
                contentList.add(ContentItem.fromCursor(cursor))
            } catch (e: Exception) {
                Log.e(TAG, "Error parsing content item", e)
            }
        }
        cursor.close()

        Log.d(TAG, "getAllContent() loaded ${contentList.size} items")

        return contentList
    }

    fun getContentByCategory(categoryId: Int): List<ContentItem> {
        val contentList = mutableListOf<ContentItem>()
        val db = readableDatabase
        val query = """
            SELECT c.*, cat.$COLUMN_CATEGORY_NAME 
            FROM $TABLE_CONTENT c
            LEFT JOIN $TABLE_CATEGORIES cat ON c.$COLUMN_CATEGORY_FK = cat.$COLUMN_CATEGORY_ID
            WHERE c.$COLUMN_CATEGORY_FK = ?
            ORDER BY c.$COLUMN_CREATED_DATE DESC
        """.trimIndent()

        val cursor = db.rawQuery(query, arrayOf(categoryId.toString()))

        while (cursor.moveToNext()) {
            try {
                contentList.add(ContentItem.fromCursor(cursor))
            } catch (e: Exception) {
                Log.e(TAG, "Error parsing content item", e)
            }
        }
        cursor.close()
        return contentList
    }

    fun getContentById(contentId: Long): ContentItem? {
        val db = readableDatabase
        val query = """
            SELECT c.*, cat.$COLUMN_CATEGORY_NAME 
            FROM $TABLE_CONTENT c
            LEFT JOIN $TABLE_CATEGORIES cat ON c.$COLUMN_CATEGORY_FK = cat.$COLUMN_CATEGORY_ID
            WHERE c.$COLUMN_CONTENT_ID = ?
        """.trimIndent()

        val cursor = db.rawQuery(query, arrayOf(contentId.toString()))

        return if (cursor.moveToFirst()) {
            try {
                ContentItem.fromCursor(cursor)
            } catch (e: Exception) {
                Log.e(TAG, "Error parsing content item", e)
                null
            }
        } else {
            null
        }.also { cursor.close() }
    }

    fun getContentByUser(userId: Long): List<ContentItem> {
        val contentList = mutableListOf<ContentItem>()
        val db = readableDatabase

        // Проверяем, существует ли колонка user_creator_fk
        val tableInfoCursor = db.rawQuery("PRAGMA table_info($TABLE_CONTENT)", null)
        var hasUserCreatorColumn = false
        while (tableInfoCursor.moveToNext()) {
            val columnName = tableInfoCursor.getString(1)
            if (columnName == COLUMN_USER_CREATOR_FK) {
                hasUserCreatorColumn = true
                break
            }
        }
        tableInfoCursor.close()

        if (!hasUserCreatorColumn) {
            // Если колонки нет, возвращаем пустой список
            return emptyList()
        }

        val query = """
            SELECT c.*, cat.$COLUMN_CATEGORY_NAME 
            FROM $TABLE_CONTENT c
            LEFT JOIN $TABLE_CATEGORIES cat ON c.$COLUMN_CATEGORY_FK = cat.$COLUMN_CATEGORY_ID
            WHERE c.$COLUMN_USER_CREATOR_FK = ?
            ORDER BY c.$COLUMN_CREATED_DATE DESC
        """.trimIndent()

        val cursor = db.rawQuery(query, arrayOf(userId.toString()))

        while (cursor.moveToNext()) {
            try {
                contentList.add(ContentItem.fromCursor(cursor))
            } catch (e: Exception) {
                Log.e(TAG, "Error parsing content item", e)
            }
        }
        cursor.close()
        return contentList
    }

    fun incrementViews(contentId: Long) {
        val db = writableDatabase
        val currentViews = getContentById(contentId)?.viewsCount ?: 0
        val values = ContentValues().apply {
            put(COLUMN_VIEWS_COUNT, currentViews + 1)
        }
        db.update(TABLE_CONTENT, values, "$COLUMN_CONTENT_ID = ?", arrayOf(contentId.toString()))
    }

    // 🔹 СОЗДАНИЕ НОВОГО ПОСТА
    fun createContent(
        title: String,
        description: String,
        contentText: String,
        author: String,
        categoryId: Int,
        userId: Long
    ): Long {
        val db = writableDatabase
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val currentDate = dateFormat.format(Date())

        val values = ContentValues().apply {
            put(COLUMN_TITLE, title)
            put(COLUMN_DESCRIPTION, description)
            put(COLUMN_CONTENT_TEXT, contentText)
            put(COLUMN_AUTHOR, author)
            put(COLUMN_CATEGORY_FK, categoryId)
            put(COLUMN_USER_CREATOR_FK, userId)
            put(COLUMN_VIEWS_COUNT, 0)
            put(COLUMN_RATING, 4.0)
            put(COLUMN_CREATED_DATE, currentDate)
        }

        return try {
            val result = db.insert(TABLE_CONTENT, null, values)
            Log.d(TAG, "Content created with ID: $result by user: $userId")
            result
        } catch (e: Exception) {
            Log.e(TAG, "Error creating content", e)
            -1L
        }
    }

    // 🔹 УДАЛЕНИЕ ПОСТА
    fun deleteContent(contentId: Long, userId: Long): Boolean {
        val db = writableDatabase

        // Проверяем, существует ли колонка user_creator_fk
        val tableInfoCursor = db.rawQuery("PRAGMA table_info($TABLE_CONTENT)", null)
        var hasUserCreatorColumn = false
        while (tableInfoCursor.moveToNext()) {
            val columnName = tableInfoCursor.getString(1)
            if (columnName == COLUMN_USER_CREATOR_FK) {
                hasUserCreatorColumn = true
                break
            }
        }
        tableInfoCursor.close()

        if (hasUserCreatorColumn) {
            // Проверяем, принадлежит ли пост пользователю
            val checkQuery = """
                SELECT COUNT(*) FROM $TABLE_CONTENT 
                WHERE $COLUMN_CONTENT_ID = ? AND $COLUMN_USER_CREATOR_FK = ?
            """.trimIndent()

            val cursor = db.rawQuery(checkQuery, arrayOf(contentId.toString(), userId.toString()))
            val isOwner = if (cursor.moveToFirst()) {
                cursor.getInt(0) > 0
            } else {
                false
            }
            cursor.close()

            if (!isOwner) {
                return false
            }
        }

        // Удаляем пост
        val rowsDeleted = db.delete(
            TABLE_CONTENT,
            "$COLUMN_CONTENT_ID = ?",
            arrayOf(contentId.toString())
        )

        // Также удаляем из избранного всех пользователей
        db.delete(
            TABLE_USER_FAVORITES,
            "$COLUMN_CONTENT_FK = ?",
            arrayOf(contentId.toString())
        )

        return rowsDeleted > 0
    }

    // 🔹 МЕТОДЫ ДЛЯ ИЗБРАННОГО
    fun addToFavorites(userId: Long, contentId: Long): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_USER_FK, userId)
            put(COLUMN_CONTENT_FK, contentId)
        }
        return try {
            db.insert(TABLE_USER_FAVORITES, null, values)
        } catch (e: Exception) {
            Log.e(TAG, "Error adding to favorites", e)
            -1L
        }
    }

    fun removeFromFavorites(userId: Long, contentId: Long): Int {
        val db = writableDatabase
        return db.delete(
            TABLE_USER_FAVORITES,
            "$COLUMN_USER_FK = ? AND $COLUMN_CONTENT_FK = ?",
            arrayOf(userId.toString(), contentId.toString())
        )
    }

    fun getUserFavorites(userId: Long): List<ContentItem> {
        val favorites = mutableListOf<ContentItem>()
        val db = readableDatabase
        val query = """
            SELECT c.*, cat.$COLUMN_CATEGORY_NAME 
            FROM $TABLE_CONTENT c
            INNER JOIN $TABLE_USER_FAVORITES uf ON c.$COLUMN_CONTENT_ID = uf.$COLUMN_CONTENT_FK
            LEFT JOIN $TABLE_CATEGORIES cat ON c.$COLUMN_CATEGORY_FK = cat.$COLUMN_CATEGORY_ID
            WHERE uf.$COLUMN_USER_FK = ?
            ORDER BY uf.$COLUMN_ADDED_DATE DESC
        """.trimIndent()

        val cursor = db.rawQuery(query, arrayOf(userId.toString()))

        while (cursor.moveToNext()) {
            favorites.add(ContentItem.fromCursor(cursor))
        }
        cursor.close()
        return favorites
    }

    fun isContentInFavorites(userId: Long, contentId: Long): Boolean {
        val db = readableDatabase
        val query = """
            SELECT COUNT(*) FROM $TABLE_USER_FAVORITES 
            WHERE $COLUMN_USER_FK = ? AND $COLUMN_CONTENT_FK = ?
        """.trimIndent()

        val cursor = db.rawQuery(query, arrayOf(userId.toString(), contentId.toString()))
        val count = if (cursor.moveToFirst()) {
            cursor.getInt(0)
        } else {
            0
        }
        cursor.close()
        return count > 0
    }

    // 🔹 МЕТОДЫ ДЛЯ КАТЕГОРИЙ
    fun getAllCategories(): List<Category> {
        val categories = mutableListOf<Category>()
        val db = readableDatabase
        val query = "SELECT * FROM $TABLE_CATEGORIES ORDER BY $COLUMN_CATEGORY_NAME"

        val cursor = db.rawQuery(query, null)

        while (cursor.moveToNext()) {
            categories.add(Category.fromCursor(cursor))
        }
        cursor.close()
        return categories
    }

    fun getCategoryById(categoryId: Int): Category? {
        val db = readableDatabase
        val query = """
            SELECT * FROM $TABLE_CATEGORIES 
            WHERE $COLUMN_CATEGORY_ID = ?
        """.trimIndent()

        val cursor = db.rawQuery(query, arrayOf(categoryId.toString()))

        return if (cursor.moveToFirst()) {
            Category.fromCursor(cursor)
        } else {
            null
        }.also { cursor.close() }
    }

    // 🔹 ПОИСК КОНТЕНТА
    fun searchContent(queryText: String): List<ContentItem> {
        val contentList = mutableListOf<ContentItem>()
        val db = readableDatabase
        val query = """
            SELECT c.*, cat.$COLUMN_CATEGORY_NAME 
            FROM $TABLE_CONTENT c
            LEFT JOIN $TABLE_CATEGORIES cat ON c.$COLUMN_CATEGORY_FK = cat.$COLUMN_CATEGORY_ID
            WHERE c.$COLUMN_TITLE LIKE ? OR c.$COLUMN_DESCRIPTION LIKE ? OR c.$COLUMN_CONTENT_TEXT LIKE ?
            ORDER BY c.$COLUMN_CREATED_DATE DESC
        """.trimIndent()

        val searchQuery = "%$queryText%"
        val cursor = db.rawQuery(query, arrayOf(searchQuery, searchQuery, searchQuery))

        while (cursor.moveToNext()) {
            contentList.add(ContentItem.fromCursor(cursor))
        }
        cursor.close()
        return contentList
    }

    // 🔹 ПОЛУЧИТЬ ПОСЛЕДНИЙ КОНТЕНТ
    fun getLatestContent(limit: Int = 10): List<ContentItem> {
        val contentList = mutableListOf<ContentItem>()
        val db = readableDatabase
        val query = """
            SELECT c.*, cat.$COLUMN_CATEGORY_NAME 
            FROM $TABLE_CONTENT c
            LEFT JOIN $TABLE_CATEGORIES cat ON c.$COLUMN_CATEGORY_FK = cat.$COLUMN_CATEGORY_ID
            ORDER BY c.$COLUMN_CREATED_DATE DESC
            LIMIT $limit
        """.trimIndent()

        val cursor = db.rawQuery(query, null)

        while (cursor.moveToNext()) {
            contentList.add(ContentItem.fromCursor(cursor))
        }
        cursor.close()
        return contentList
    }

    // 🔹 СТАТИСТИКА БАЗЫ ДАННЫХ
    fun getDatabaseStats(): Map<String, Int> {
        val db = readableDatabase
        val stats = mutableMapOf<String, Int>()

        // Количество пользователей
        val usersCursor = db.rawQuery("SELECT COUNT(*) FROM $TABLE_USERS", null)
        usersCursor.moveToFirst()
        stats["users"] = usersCursor.getInt(0)
        usersCursor.close()

        // Количество категорий
        val categoriesCursor = db.rawQuery("SELECT COUNT(*) FROM $TABLE_CATEGORIES", null)
        categoriesCursor.moveToFirst()
        stats["categories"] = categoriesCursor.getInt(0)
        categoriesCursor.close()

        // Количество контента
        val contentCursor = db.rawQuery("SELECT COUNT(*) FROM $TABLE_CONTENT", null)
        contentCursor.moveToFirst()
        stats["content"] = contentCursor.getInt(0)
        contentCursor.close()

        // Количество избранного
        val favoritesCursor = db.rawQuery("SELECT COUNT(*) FROM $TABLE_USER_FAVORITES", null)
        favoritesCursor.moveToFirst()
        stats["favorites"] = favoritesCursor.getInt(0)
        favoritesCursor.close()

        // Общее количество просмотров
        val viewsCursor = db.rawQuery("SELECT SUM($COLUMN_VIEWS_COUNT) FROM $TABLE_CONTENT", null)
        viewsCursor.moveToFirst()
        stats["total_views"] = viewsCursor.getInt(0)
        viewsCursor.close()

        return stats
    }

    // 🔹 ПОЛУЧИТЬ СТАТИСТИКУ ПОЛЬЗОВАТЕЛЯ
    fun getUserStats(userId: Long): Map<String, Int> {
        val db = readableDatabase
        val stats = mutableMapOf<String, Int>()

        // Количество избранного пользователя
        val favoritesQuery = """
            SELECT COUNT(*) FROM $TABLE_USER_FAVORITES 
            WHERE $COLUMN_USER_FK = ?
        """.trimIndent()

        val favoritesCursor = db.rawQuery(favoritesQuery, arrayOf(userId.toString()))
        favoritesCursor.moveToFirst()
        stats["favorites"] = favoritesCursor.getInt(0)
        favoritesCursor.close()

        // Количество постов пользователя
        // Проверяем, существует ли колонка user_creator_fk
        val tableInfoCursor = db.rawQuery("PRAGMA table_info($TABLE_CONTENT)", null)
        var hasUserCreatorColumn = false
        while (tableInfoCursor.moveToNext()) {
            val columnName = tableInfoCursor.getString(1)
            if (columnName == COLUMN_USER_CREATOR_FK) {
                hasUserCreatorColumn = true
                break
            }
        }
        tableInfoCursor.close()

        if (hasUserCreatorColumn) {
            val postsQuery = """
                SELECT COUNT(*) FROM $TABLE_CONTENT 
                WHERE $COLUMN_USER_CREATOR_FK = ?
            """.trimIndent()

            val postsCursor = db.rawQuery(postsQuery, arrayOf(userId.toString()))
            postsCursor.moveToFirst()
            stats["posts"] = postsCursor.getInt(0)
            postsCursor.close()
        } else {
            // Если колонки нет, считаем по автору
            val user = getUserInfo(userId)
            if (user != null) {
                val postsQuery = """
                    SELECT COUNT(*) FROM $TABLE_CONTENT 
                    WHERE $COLUMN_AUTHOR = ?
                """.trimIndent()

                val postsCursor = db.rawQuery(postsQuery, arrayOf(user.username))
                postsCursor.moveToFirst()
                stats["posts"] = postsCursor.getInt(0)
                postsCursor.close()
            } else {
                stats["posts"] = 0
            }
        }

        return stats
    }

    // 🔹 УДАЛЕНИЕ ВСЕХ ДАННЫХ (для отладки)
    fun clearAllData() {
        val db = writableDatabase
        db.delete(TABLE_USER_FAVORITES, null, null)
        db.delete(TABLE_CONTENT, null, null)
        db.delete(TABLE_CATEGORIES, null, null)
        db.delete(TABLE_USERS, null, null)
        // Удаляем таблицу аватарок, если существует
        db.execSQL("DROP TABLE IF EXISTS user_avatars")
        insertInitialData(db)
    }

    // 🔹 ПОЛУЧИТЬ ПОПУЛЯРНЫЙ КОНТЕНТ
    fun getPopularContent(limit: Int = 10): List<ContentItem> {
        val contentList = mutableListOf<ContentItem>()
        val db = readableDatabase
        val query = """
            SELECT c.*, cat.$COLUMN_CATEGORY_NAME 
            FROM $TABLE_CONTENT c
            LEFT JOIN $TABLE_CATEGORIES cat ON c.$COLUMN_CATEGORY_FK = cat.$COLUMN_CATEGORY_ID
            ORDER BY c.$COLUMN_VIEWS_COUNT DESC
            LIMIT $limit
        """.trimIndent()

        val cursor = db.rawQuery(query, null)

        while (cursor.moveToNext()) {
            contentList.add(ContentItem.fromCursor(cursor))
        }
        cursor.close()
        return contentList
    }

    // 🔹 ПОЛУЧИТЬ КОНТЕНТ ПО АВТОРУ
    fun getContentByAuthor(author: String): List<ContentItem> {
        val contentList = mutableListOf<ContentItem>()
        val db = readableDatabase
        val query = """
            SELECT c.*, cat.$COLUMN_CATEGORY_NAME 
            FROM $TABLE_CONTENT c
            LEFT JOIN $TABLE_CATEGORIES cat ON c.$COLUMN_CATEGORY_FK = cat.$COLUMN_CATEGORY_ID
            WHERE c.$COLUMN_AUTHOR LIKE ?
            ORDER BY c.$COLUMN_CREATED_DATE DESC
        """.trimIndent()

        val cursor = db.rawQuery(query, arrayOf("%$author%"))

        while (cursor.moveToNext()) {
            contentList.add(ContentItem.fromCursor(cursor))
        }
        cursor.close()
        return contentList
    }

    // Вспомогательный data class для контента
    private data class ContentData(
        val title: String,
        val description: String,
        val contentText: String,
        val author: String,
        val categoryId: Int,
        val userCreatorId: Int
    )
}