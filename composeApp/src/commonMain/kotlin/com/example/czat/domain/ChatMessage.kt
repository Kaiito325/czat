package com.example.czat.domain

data class ChatMessage (
    val id: String,
    val text: String,
    val author: String,
    val timeStamp: Long
)
