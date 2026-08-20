package com.example.moodtracker.dataclasses

data class Entry(
    val id: String,
    val authorId: String,
    val publicationTimestamp: String,
    val mood: Int,
    val note: String?
)