package com.example.myapplication.ui.customer

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.myapplication.data.model.Showtime
import com.example.myapplication.data.repository.CustomerRepository
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowtimeSelectScreen(navController: NavController, movieId: String, movieTitle: String) {
    val repository = CustomerRepository()
    var showtimeList by remember { mutableStateOf<List<Showtime>>(emptyList()) }
    val sdf = remember { SimpleDateFormat("dd/MM/yyyy - HH:mm", Locale.getDefault()) }

    LaunchedEffect(movieId) {
        repository.getShowtimesByMovie(movieId, onSuccess = { showtimeList = it }, onFailure = {})
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Chọn Suất Chiếu", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding).padding(16.dp)) {
            Text(text = movieTitle, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(text = "Vui lòng chọn khung giờ chiếu phù hợp bên dưới:", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = 16.dp))

            if (showtimeList.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    Text("Bộ phim này hiện chưa có lịch chiếu mới.", color = androidx.compose.ui.graphics.Color.Gray)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(showtimeList) { showtime ->
                        Card(
                            onClick = { navController.navigate("select_seat/${showtime.showtimeId}") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        ) {
                            Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column {
                                    Text(text = "⏰ Giờ chiếu: ${sdf.format(showtime.startTime.toDate())}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text(text = "🏛 Phòng: ${showtime.hallName}", style = MaterialTheme.typography.bodyMedium)
                                }
                                Text(
                                    text = "${String.format("%,.0f", showtime.ticketPrice)}đ",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}