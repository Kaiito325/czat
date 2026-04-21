package com.example.czat

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform