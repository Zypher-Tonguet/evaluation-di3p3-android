package com.example.evaluation_di3p3_kmp

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform