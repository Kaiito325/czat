package com.example.czat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.czat.data.FirebaseRepository
import com.example.czat.domain.ChatMessage

@Composable
fun App() {
    MaterialTheme {
        val repository = remember { FirebaseRepository() }
        var status by remember { mutableStateOf("Starting...") }
        var author by remember { mutableStateOf("User") }
        var draftMessage by remember { mutableStateOf("") }
        var messages by remember { mutableStateOf(emptyList<ChatMessage>()) }

        DisposableEffect(repository) {
            repository.observeMessages(
                onStatusChanged = { status = it },
                onMessagesChanged = { messages = it },
            )

            onDispose {
                repository.close()
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .safeContentPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Status: $status")

            OutlinedTextField(
                value = author,
                onValueChange = { author = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Author") },
                singleLine = true,
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                items(messages) { message ->
                    Text("${message.author}: ${message.text}")
                }
            }

            OutlinedTextField(
                value = draftMessage,
                onValueChange = { draftMessage = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Message") },
            )

            Button(
                onClick = {
                    if (draftMessage.isNotBlank()) {
                        repository.sendMessage(
                            text = draftMessage,
                            author = author,
                            onStatusChanged = { status = it },
                        )
                        draftMessage = ""
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Send")
            }
        }
    }
}