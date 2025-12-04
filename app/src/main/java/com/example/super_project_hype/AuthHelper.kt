package com.example.super_project_hype

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteConstraintException
import android.database.sqlite.SQLiteDatabase
import android.util.Log

class AuthHelper(context: Context) {
    private val dbHelper = DatabaseHelper(context)

    companion object {
        private const val TAG = "AuthHelper"
    }

    fun registerUser(username: String, email: String, password: String): Long {
        val db: SQLiteDatabase = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(DatabaseHelper.COLUMN_USERNAME, username)
            put(DatabaseHelper.COLUMN_EMAIL, email)
            put(DatabaseHelper.COLUMN_PASSWORD, password)
        }

        return try {
            val newRowId = db.insert(DatabaseHelper.TABLE_USERS, null, values)
            if (newRowId == -1L) {
                Log.e(TAG, "Registration failed for username: $username")
            }
            newRowId
        } catch (e: SQLiteConstraintException) {
            Log.e(TAG, "Username or email already exists", e)
            -1L
        }
    }

    fun loginUser(username: String, password: String): Long {
        val db: SQLiteDatabase = dbHelper.readableDatabase
        var userId: Long = -1L

        val projection = arrayOf(DatabaseHelper.COLUMN_USER_ID)
        val selection = "${DatabaseHelper.COLUMN_USERNAME} = ? AND ${DatabaseHelper.COLUMN_PASSWORD} = ?"
        val selectionArgs = arrayOf(username, password)

        val cursor: Cursor = db.query(
            DatabaseHelper.TABLE_USERS,
            projection,
            selection,
            selectionArgs,
            null, null, null
        )

        with(cursor) {
            if (moveToFirst()) {
                userId = getLong(getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_ID))
            }
        }
        cursor.close()
        return userId
    }

    fun getUserInfo(userId: Long): User? {
        val db: SQLiteDatabase = dbHelper.readableDatabase
        val projection = arrayOf(
            DatabaseHelper.COLUMN_USER_ID,
            DatabaseHelper.COLUMN_USERNAME,
            DatabaseHelper.COLUMN_EMAIL,
            DatabaseHelper.COLUMN_REGISTER_DATE
        )
        val selection = "${DatabaseHelper.COLUMN_USER_ID} = ?"
        val selectionArgs = arrayOf(userId.toString())

        val cursor: Cursor = db.query(
            DatabaseHelper.TABLE_USERS,
            projection,
            selection,
            selectionArgs,
            null, null, null
        )

        return with(cursor) {
            if (moveToFirst()) {
                User(
                    id = getLong(getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_ID)),
                    username = getString(getColumnIndexOrThrow(DatabaseHelper.COLUMN_USERNAME)),
                    email = getString(getColumnIndexOrThrow(DatabaseHelper.COLUMN_EMAIL)),
                    registerDate = getString(getColumnIndexOrThrow(DatabaseHelper.COLUMN_REGISTER_DATE))
                )
            } else {
                null
            }
        }.also { cursor.close() }
    }
}