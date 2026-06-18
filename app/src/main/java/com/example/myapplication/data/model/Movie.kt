package com.example.myapplication.data.model

data class Movie(
    val movieId: String = "",
    val title: String = "",
    val genre: String = "",
    val director: String = "",
    val cast: List<String> = emptyList(), // Cập nhật từ String sang List<String> ở đây
    val duration: Int = 0,
    val posterUrl: String = ""
)