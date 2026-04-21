package com.example.czat.data

import com.example.czat.domain.ChatMessage

actual class FirebaseRepository {
    actual fun observeMessages(
        onStatusChanged: (String) -> Unit,
        onMessagesChanged: (List<ChatMessage>) -> Unit,
    ) {
        onStatusChanged("Firebase Realtime Database is configured only on Android")
        onMessagesChanged(emptyList())
    }

    actual fun sendMessage(
        text: String,
        author: String,
        onStatusChanged: (String) -> Unit,
    ) {
        onStatusChanged("Sending is not implemented on iOS")
    }

    actual fun close() = Unit
}