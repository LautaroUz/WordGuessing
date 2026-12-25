package com.example.wordguessing.data

data class Topic(
    val name: String,
    val words: List<String>,
    val description: String = ""
)