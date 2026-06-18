package com.example.myapplication.data.model

import com.google.firebase.Timestamp

data class Booking(
    val bookingId: String = "",
    val userId: String = "",
    val userEmail: String = "",
    val showtimeId: String = "",
    val movieTitle: String = "",
    val hallName: String = "",
    val startTime: Timestamp = Timestamp.now(),
    val seats: List<String> = emptyList(),
    val totalPrice: Double = 0.0,
    val timestamp: Timestamp = Timestamp.now()
)