package com.example.myapplication.ui.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AddCard
import androidx.compose.material.icons.filled.EventSeat
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Theaters
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Quản Trị Hệ Thống",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                },
                actions = {
                    // Nút Đăng xuất tiện lợi cho Admin
                    IconButton(
                        onClick = {
                            FirebaseAuth.getInstance().signOut()
                            navController.navigate("login") {
                                popUpTo(0) { inclusive = true } // Xóa sạch bộ nhớ lịch sử điều hướng
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Đăng xuất",
                            tint = MaterialTheme.colorScheme.error
                        )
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
                .verticalScroll(rememberScrollState()) // Chống tràn màn hình
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Lời chào trạng thái của Admin
            Text(
                text = "Xin chào Quản trị viên,",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Vui lòng chọn một tác vụ quản lý dữ liệu rạp chiếu dưới đây để cấu hình hệ thống.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            // ---- DANH SÁCH CÁC THẺ CHỨC NĂNG (DASHBOARD BUTTONS) ----

            AdminMenuItem(
                title = "1. Quản lý Danh Mục Phim",
                subtitle = "Thêm mới phim, đạo diễn, diễn viên & thời lượng",
                icon = Icons.Default.Theaters,
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                onClick = { navController.navigate("add_movie") }
            )

            AdminMenuItem(
                title = "2. Cấu hình Phòng Chiếu & Số Ghế",
                subtitle = "Tạo sơ đồ ma trận số hàng, số cột ghế ngồi",
                icon = Icons.Default.EventSeat,
                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f),
                onClick = { navController.navigate("create_hall") }
            )

            AdminMenuItem(
                title = "3. Phát Hành Suất Chiếu & Giá Vé",
                subtitle = "Lên lịch ngày giờ chiếu phim và thiết lập giá",
                icon = Icons.Default.AddCard,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.3f),
                onClick = { navController.navigate("create_showtime") }
            )

            AdminMenuItem(
                title = "4. Xem Đơn Hàng & Người Mua",
                subtitle = "Quản lý danh sách lịch sử khách hàng đã đặt vé",
                icon = Icons.Default.ListAlt,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                onClick = { navController.navigate("order_list") }
            )
        }
    }
}

// Thành phần UI custom cho từng nút menu chức năng của Admin
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminMenuItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    containerColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Khối chứa biểu tượng Icon
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )

            Spacer(modifier = Modifier.width(18.dp))

            // Khối chữ tiêu đề và mô tả
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}