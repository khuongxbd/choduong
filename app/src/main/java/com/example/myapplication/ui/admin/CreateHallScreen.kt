package com.example.myapplication.ui.admin

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.repository.AdminRepository
import com.google.firebase.firestore.FirebaseFirestore

// Định nghĩa Data Class tạm thời để hứng danh sách phòng chiếu từ Firestore đổ về
data class CinemaHallDisplay(
    val hallId: String = "",
    val hallName: String = "",
    val totalRows: Int = 0,
    val totalCols: Int = 0
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateHallScreen(onBack: () -> Unit) {
    val repository = AdminRepository()
    val context = LocalContext.current
    val firestore = FirebaseFirestore.getInstance()

    // State quản lý Form nhập
    var hallName by remember { mutableStateOf("") }
    var totalRows by remember { mutableStateOf("") }
    var totalCols by remember { mutableStateOf("") }

    // State lưu danh sách phòng lấy từ database về
    var hallList by remember { mutableStateOf<List<CinemaHallDisplay>>(emptyList()) }

    // Lắng nghe danh sách phòng chiếu theo thời gian thực (Real-time)
    LaunchedEffect(Unit) {
        firestore.collection("cinema_halls")
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    hallList = snapshot.documents.map { doc ->
                        CinemaHallDisplay(
                            hallId = doc.id,
                            hallName = doc.getString("hallName") ?: "",
                            totalRows = doc.getLong("totalRows")?.toInt() ?: 0,
                            totalCols = doc.getLong("totalCols")?.toInt() ?: 0
                        )
                    }
                }
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Quản Lý Phòng Chiếu", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ---- PHẦN 1: FORM TẠO PHÒNG CHIẾU ----
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Tạo phòng chiếu mới", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)

                    OutlinedTextField(
                        value = hallName,
                        onValueChange = { hallName = it },
                        label = { Text("Tên phòng (Ví dụ: Phòng 01 - IMAX)") },
                        leadingIcon = { Icon(Icons.Default.Home, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = totalRows,
                            onValueChange = { totalRows = it },
                            label = { Text("Số hàng") },
                            leadingIcon = { Icon(Icons.Default.Menu, contentDescription = null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            shape = MaterialTheme.shapes.medium
                        )

                        OutlinedTextField(
                            value = totalCols,
                            onValueChange = { totalCols = it },
                            label = { Text("Số cột") },
                            leadingIcon = { Icon(Icons.Default.Star, contentDescription = null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            shape = MaterialTheme.shapes.medium
                        )
                    }

                    Button(
                        onClick = {
                            val rows = totalRows.toIntOrNull() ?: 0
                            val cols = totalCols.toIntOrNull() ?: 0

                            if (hallName.isNotBlank() && rows > 0 && cols > 0) {
                                repository.createCinemaHall(hallName, rows, cols,
                                    onSuccess = {
                                        Toast.makeText(context, "Tạo phòng $hallName thành công!", Toast.LENGTH_SHORT).show()
                                        // Reset trắng form nhập sau khi thêm xong
                                        hallName = ""
                                        totalRows = ""
                                        totalCols = ""
                                    },
                                    onFailure = {
                                        Toast.makeText(context, "Lỗi: ${it.message}", Toast.LENGTH_SHORT).show()
                                    }
                                )
                            } else {
                                Toast.makeText(context, "Vui lòng nhập đầy đủ thông tin số!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = MaterialTheme.shapes.large
                    ) {
                        Text("KHỞI TẠO PHÒNG CHIẾU", fontWeight = FontWeight.Bold)
                    }
                }
            }

            Divider(modifier = Modifier.padding(vertical = 4.dp), color = Color.LightGray)

            // ---- PHẦN 2: DANH SÁCH CÁC PHÒNG CHIẾU ĐÃ CÓ ----
            Text(
                text = "Danh sách phòng hiện có (${hallList.size})",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            if (hallList.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    Text("Chưa có phòng chiếu nào được tạo.", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(hallList) { hall ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = hall.hallName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Cấu trúc: ${hall.totalRows} Hàng x ${hall.totalCols} Cột (${hall.totalRows * hall.totalCols} ghế)",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.Gray
                                    )
                                }

                                // Nút Xóa phòng chiếu
                                IconButton(
                                    onClick = {
                                        repository.deleteCinemaHall(hall.hallId,
                                            onSuccess = {
                                                Toast.makeText(context, "Đã xóa phòng thành công!", Toast.LENGTH_SHORT).show()
                                            },
                                            onFailure = {
                                                Toast.makeText(context, "Xóa thất bại: ${it.message}", Toast.LENGTH_SHORT).show()
                                            }
                                        )
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Xóa phòng",
                                        tint = MaterialTheme.colorScheme.error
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