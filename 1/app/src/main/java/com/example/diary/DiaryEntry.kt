package com.example.diary

data class DiaryEntry(
    val filename: String,
    val title: String,
    val preview: String,
    val timestamp: Long
)
