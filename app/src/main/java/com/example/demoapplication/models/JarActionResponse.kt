package com.example.demoapplication.models

data class JarActionResponse(
    val jar: String,
    val pid: Int?,
    val status: String
)