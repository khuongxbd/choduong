package com.example.myapplication.ui.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FirebaseFirestore
import java.text.DecimalFormat

// Giữ nguyên data class
data class BookingDisplay(
    val email: String = "",
    val movieTitle: String = "",
    val seats: List<String> = emptyList(),
    val totalPrice: Double = 0.0
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderListScreen(onBack: () -> Unit) { // Thêm hàm lambda onBack để quay lại Dashboard
    val firestore = FirebaseFirestore.getInstance()
    var bookingList by remember { mutableStateOf<List<BookingDisplay>>(emptyList()) }

    // Hàm format định dạng tiền tệ (Ví dụ: 100000 -> 100,000)
    val currencyFormatter = remember { DecimalFormat("#,###") }

    // Lấy dữ liệu Real-time từ Firestore
    LaunchedEffect(Unit) {
        firestore.collection("bookings")
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    val list = snapshot.documents.map { doc ->
                        BookingDisplay(
                            email = doc.getString("userEmail") ?: "Khách vãng lai",
                            movieTitle = doc.getString("movieTitle") ?: "Phim chưa rõ",
                            seats = doc.get("seats") as? List<String> ?: emptyList(),
                            totalPrice = doc.getDouble("totalPrice") ?: 0.0
                        )
                    }
                    bookingList = list
                }
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Lịch Sử Đặt Vé", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // Thanh hiển thị tổng số lượng vé đã bán
            Surface(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = MaterialTheme.shapes.medium
            ) {
                Text(
                    text = "Tổng số đơn hàng: ${bookingList.size}",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }

            if (bookingList.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    Text("Chưa có lượt đặt vé nào hiện tại.", color = Color.Gray, fontSize = 16.sp)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(bookingList) { booking ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                            shape = MaterialTheme.shapes.large
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                // 1. Email khách hàng + Thẻ tag trạng thái Đã thanh toán
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AccountCircle,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = booking.email,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                    }

                                    // Tag trạng thái "Thành công" nhìn cho uy tín
                                    SuggestionChip(
                                        onClick = {},
                                        label = { Text("Đã thanh toán", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                                        colors = SuggestionChipDefaults.suggestionChipColors(
                                            labelColor = Color(0xFF2E7D32) // Màu xanh lá cây
                                        ),
                                        modifier = Modifier.height(28.dp)
                                    )
                                }

                                Divider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant)

                                // 2. Tên Phim
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Movie, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(text = "Phim: ", color = Color.Gray)
                                    Text(text = booking.movieTitle, fontWeight = FontWeight.Medium)
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                // 3. Vị trí ghế ngồi
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.ConfirmationNumber, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(text = "Ghế chọn: ", color = Color.Gray)
                                    Text(
                                        text = booking.seats.joinToString(", "),
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                // 4. Tổng tiền thanh toán
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Payments, contentDescription = null, tint = Color(0xFFE65100), modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(text = "Tổng tiền: ", color = Color.Gray)
                                    Text(
                                        text = "${currencyFormatter.format(booking.totalPrice)} VNĐ",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 16.sp,
                                        color = Color(0xFFD84315) // Tạo điểm nhấn màu đỏ cam cho tiền bạc
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}