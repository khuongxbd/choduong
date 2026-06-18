package com.example.myapplication.ui.customer

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.myapplication.data.model.Booking
import com.example.myapplication.data.repository.CustomerRepository
import com.google.firebase.auth.FirebaseAuth
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicketHistoryScreen(navController: NavController) {
    val repository = CustomerRepository()
    val context = LocalContext.current
    val currentUser = FirebaseAuth.getInstance().currentUser

    var myTickets by remember { mutableStateOf<List<Booking>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    val sdf = remember { SimpleDateFormat("dd/MM/yyyy - HH:mm", Locale.getDefault()) }
    val formatter = remember { DecimalFormat("#,###") }

    // Tải dữ liệu vé cá nhân
    LaunchedEffect(currentUser) {
        if (currentUser != null) {
            repository.getMyBookings(
                userId = currentUser.uid,
                onSuccess = {
                    myTickets = it
                    isLoading = false
                },
                onFailure = {
                    isLoading = false
                }
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Vé Của Tôi", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            )
        }
    ) { innerPadding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (myTickets.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text("Bạn chưa đặt vé xem phim nào.", color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(innerPadding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(myTickets) { ticket ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // Tiêu đề Phim
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Movie, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = ticket.movieTitle, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            }

                            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                            // Phòng & Thời gian chiếu
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Event, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = "${ticket.hallName}  |  ${sdf.format(ticket.startTime.toDate())}", fontSize = 14.sp)
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            // Số Ghế chọn
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.ConfirmationNumber, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = "Ghế ngồi: ", fontSize = 14.sp, color = Color.Gray)
                                Text(text = ticket.seats.joinToString(", "), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Dòng dưới cùng: Giá tiền và Nút Hủy Vé
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = "Tổng tiền thanh toán:", fontSize = 12.sp, color = Color.Gray)
                                    Text(text = "${formatter.format(ticket.totalPrice)} đ", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = Color(0xFFD84315))
                                }

                                // Nút bấm yêu cầu hủy vé
                                TextButton(
                                    onClick = {
                                        repository.cancelBooking(ticket,
                                            onSuccess = {
                                                Toast.makeText(context, "Đã hủy vé & hoàn tiền ghế thành công!", Toast.LENGTH_SHORT).show()
                                            },
                                            onFailure = {
                                                Toast.makeText(context, "Lỗi hủy: ${it.message}", Toast.LENGTH_SHORT).show()
                                            }
                                        )
                                    },
                                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                                ) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = null)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Hủy Vé")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}