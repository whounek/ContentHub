package com.example.super_project_hype

data class Item(
    val id: Long,
    var title: String,
    var description: String,
    val userId: Long = 0
)