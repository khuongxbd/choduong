package com.example.myapplication.ui.customer

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.example.myapplication.data.model.Showtime
import com.example.myapplication.data.repository.CustomerRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeatSelectScreen(navController: NavController, showtimeId: String) {
    val repository = CustomerRepository()
    val context = LocalContext.current
    val firestore = FirebaseFirestore.getInstance()

    var showtime by remember { mutableStateOf<Showtime?>(null) }
    val selectedSeats = remember { mutableStateListOf<String>() }

    // Lắng nghe real-time trạng thái ghế của suất chiếu này từ Firestore
    LaunchedEffect(showtimeId) {
        firestore.collection("showtimes").document(showtimeId)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null && snapshot.exists()) {
                    showtime = snapshot.toObject(Showtime::class.java)?.copy(showtimeId = snapshot.id)
                }
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sơ Đồ Chọn Ghế", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { innerPadding ->
        if (showtime == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else {
            val st = showtime!!
            val totalSeatsInGrid = st.totalRows * st.totalCols

            Column(modifier = Modifier.fillMaxSize().padding(innerPadding).padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
                // Biểu thị màn hình rạp chiếu phim
                Card(
                    modifier = Modifier.fillMaxWidth().height(10.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.LightGray)
                ) {}
                Text("MÀN HÌNH CHIẾU", fontSize = 11.sp, color = Color.Gray, modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 20.dp))

                // VẼ MA TRẬN SƠ ĐỒ GHẾ NGỒI
                LazyVerticalGrid(
                    columns = GridCells.Fixed(st.totalCols),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(totalSeatsInGrid) { index ->
                        val rowIndex = index / st.totalCols
                        val colIndex = index % st.totalCols
                        val rowLetter = ('A' + rowIndex).toString()
                        val seatName = "$rowLetter${colIndex + 1}"

                        val isBooked = st.seatsStatus[seatName] == "booked"
                        val isSelected = selectedSeats.contains(seatName)

                        val backgroundColor = when {
                            isBooked -> Color(0xFFD32F2F).copy(alpha = 0.2f) // Ghế đã bán (Đỏ nhạt)
                            isSelected -> MaterialTheme.colorScheme.primary // Ghế đang chọn (Xanh)
                            else -> Color.White // Ghế trống
                        }

                        val contentColor = if (isSelected) Color.White else if (isBooked) Color.LightGray else Color.Black

                        Box(
                            modifier = Modifier
                                .aspectRatio(1f)
                                .background(backgroundColor, shape = MaterialTheme.shapes.extraSmall)
                                .border(1.dp, if (isBooked) Color.Transparent else Color.Gray, shape = MaterialTheme.shapes.extraSmall)
                                .clickable(enabled = !isBooked) {
                                    if (isSelected) selectedSeats.remove(seatName) else selectedSeats.add(seatName)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = seatName, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = contentColor)
                        }
                    }
                }

                // THANH TÍNH TIỀN & XÁC NHẬN MUA
                val totalPrice = selectedSeats.size * st.ticketPrice
                Column(modifier = Modifier.fillMaxWidth().padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "Ghế chọn: ${selectedSeats.joinToString(", ")}", fontWeight = FontWeight.Medium)
                        Text(text = "Tổng: ${String.format("%,.0f", totalPrice)} đ", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
                    }

                    Button(
                        onClick = {
                            val user = FirebaseAuth.getInstance().currentUser
                            if (selectedSeats.isEmpty()) {
                                Toast.makeText(context, "Vui lòng chọn ít nhất 1 vị trí ghế!", Toast.LENGTH_SHORT).show()
                            } else if (user != null) {
                                val newBooking = Booking(
                                    userId = user.uid,
                                    userEmail = user.email ?: "Khách hàng",
                                    showtimeId = st.showtimeId,
                                    movieTitle = st.movieTitle,
                                    hallName = st.hallName,
                                    startTime = st.startTime,
                                    seats = selectedSeats.toList(),
                                    totalPrice = totalPrice
                                )

                                repository.bookTickets(newBooking,
                                    onSuccess = {
                                        Toast.makeText(context, "🎉 Đặt vé thành công!", Toast.LENGTH_LONG).show()
                                        navController.navigate("customer_home") { popUpTo("customer_home") { inclusive = true } }
                                    },
                                    onFailure = {
                                        Toast.makeText(context, "Lỗi: ${it.message}", Toast.LENGTH_LONG).show()
                                    }
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = MaterialTheme.shapes.large
                    ) {
                        Text("XÁC NHẬN THANH TOÁN VÉ", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}