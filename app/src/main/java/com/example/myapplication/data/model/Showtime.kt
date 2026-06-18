package com.example.myapplication.data.model

import com.google.firebase.Timestamp

data class Showtime(
    val showtimeId: String = "",
    val movieId: String = "",
    val movieTitle: String = "",
    val hallId: String = "",
    val hallName: String = "",
    val startTime: Timestamp = Timestamp.now(),
    val ticketPrice: Double = 0.0,
    val totalRows: Int = 0,
    val totalCols: Int = 0,
    val seatsStatus: Map<String, String> = emptyMap()
)