package com.example.super_project_hype

import android.database.Cursor

data class ContentItem(
    val id: Long,
    val title: String,
    val description: String,
    val contentText: String,
    val author: String,
    val createdDate: String,
    val viewsCount: Int,
    val rating: Double,
    val categoryId: Int,
    val categoryName: String,
    val userCreatorId: Long = 0 // Значение по умолчанию для обратной совместимости
) {
    companion object {
        fun fromCursor(cursor: Cursor): ContentItem {
            val userCreatorId = try {
                cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_CREATOR_FK))
            } catch (e: Exception) {
                0L // Если колонки нет, возвращаем 0
            }

            return ContentItem(
                id = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CONTENT_ID)),
                title = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TITLE)),
                description = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DESCRIPTION)),
                contentText = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CONTENT_TEXT)),
                author = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_AUTHOR)),
                createdDate = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CREATED_DATE)),
                viewsCount = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_VIEWS_COUNT)),
                rating = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_RATING)),
                categoryId = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CATEGORY_FK)),
                categoryName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CATEGORY_NAME)),
                userCreatorId = userCreatorId
            )
        }
    }
}