package com.example.czat.data

import com.example.czat.domain.ChatMessage
import com.example.czat.dto.FirebaseMessage
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

actual class FirebaseRepository {
    private val messagesRef = FirebaseDatabase.getInstance().reference.child("messages")

    private var listener: ValueEventListener? = null

    actual fun observeMessages(
        onStatusChanged: (String) -> Unit,
        onMessagesChanged: (List<ChatMessage>) -> Unit,
    ) {
        if (listener != null) return

        onStatusChanged("Listening for database changes")
        listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val messages = snapshot.children.mapNotNull { child ->
                    val value = child.getValue(FirebaseMessage::class.java) ?: return@mapNotNull null
                    val text = value.text ?: return@mapNotNull null

                    ChatMessage(
                        id = child.key ?: return@mapNotNull null,
                        text = text,
                        author = value.author ?: "unknown",
                        timeStamp = value.timestamp ?: 0L,
                    )
                }.sortedBy { it.timeStamp }

                onStatusChanged("Connected to Firebase")
                onMessagesChanged(messages)
            }

            override fun onCancelled(error: DatabaseError) {
                onStatusChanged("Database error: ${error.message}")
            }
        }

        messagesRef.addValueEventListener(listener!!)
    }

    actual fun sendMessage(
        text: String,
        author: String,
        onStatusChanged: (String) -> Unit,
    ) {
        onStatusChanged("Saving message...")

        val newMessageRef = messagesRef.push()
        val payload = FirebaseMessage(
            text = text,
            author = author,
            timestamp = System.currentTimeMillis(),
        )

        newMessageRef.setValue(payload)
            .addOnSuccessListener {
                onStatusChanged("Message saved")
            }
            .addOnFailureListener { error ->
                onStatusChanged("Save failed: ${error.message ?: "unknown"}")
            }
    }

    actual fun close() {
        listener?.let(messagesRef::removeEventListener)
        listener = null
    }
}