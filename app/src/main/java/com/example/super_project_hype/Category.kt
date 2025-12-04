package com.example.super_project_hype

import android.database.Cursor

data class Category(
    val id: Int,
    val name: String,
    val description: String
) {
    companion object {
        fun fromCursor(cursor: Cursor): Category {
            return Category(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CATEGORY_ID)),
                name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CATEGORY_NAME)),
                description = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CATEGORY_DESCRIPTION))
            )
        }
    }
}