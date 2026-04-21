package com.example.czat.dto

data class FirebaseMessage(
    var text: String? = null,
    var author: String? = null,
    var timestamp: Long? = null,
)
