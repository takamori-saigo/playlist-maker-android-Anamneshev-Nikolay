package com.example.yandex

data class MenuItem (
    val title: String,
    val iconId: Int,
    val targetActivity: Class<out Any>?
)