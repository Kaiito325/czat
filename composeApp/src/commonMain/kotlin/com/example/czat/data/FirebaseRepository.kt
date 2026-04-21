package com.example.czat.data

import com.example.czat.domain.ChatMessage

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
expect class FirebaseRepository() {
    fun observeMessages(
        onStatusChanged: (String) -> Unit,
        onMessagesChanged: (List<ChatMessage>) -> Unit,
    )

    fun sendMessage(
        text: String,
        author: String,
        onStatusChanged: (String) -> Unit,
    )

    fun close()
}