package com.example.myapplication.ui.customer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
// THÊM DÒNG IMPORT NÀY:
import coil.compose.AsyncImage
import com.example.myapplication.data.model.Movie
import com.example.myapplication.data.repository.AdminRepository
import com.example.myapplication.data.repository.CustomerRepository
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController) {
    val repository = CustomerRepository()
    val adminRepo = AdminRepository()
    var moviesList by remember { mutableStateOf<List<Movie>>(emptyList()) }

    LaunchedEffect(Unit) {
        adminRepo.autoDeleteExpiredShowtimes()
        repository.getNowShowingMovies(onSuccess = { moviesList = it }, onFailure = {})
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("🎬 Rạp Chiếu Phim", fontWeight = FontWeight.Bold) },
                actions = {
                    TextButton(
                        onClick = { navController.navigate("ticket_history") }
                    ) {
                        Text("Vé của tôi", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }

                    IconButton(onClick = {
                        FirebaseAuth.getInstance().signOut()
                        navController.navigate("login") { popUpTo(0) { inclusive = true } }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Đăng xuất", tint = MaterialTheme.colorScheme.error)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding).padding(16.dp)) {
            Text("Phim Đang Chiếu", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))

            if (moviesList.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    Text("Hiện chưa có phim nào được phát hành.", color = Color.Gray)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(moviesList) { movie ->
                        Card(
                            onClick = { navController.navigate("select_showtime/${movie.movieId}/${movie.title}") },
                            modifier = Modifier.fillMaxWidth().height(260.dp), // Tăng nhẹ chiều cao card để ảnh poster cân đối hơn
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Column(modifier = Modifier.padding(12.dp).fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {

                                // ---- SỬA TẠI ĐÂY: KHỐI HIỂN THỊ ẢNH POSTER THẬT ----
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(140.dp)
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (movie.posterUrl.isNotEmpty()) {
                                        AsyncImage(
                                            model = movie.posterUrl,
                                            contentDescription = "Poster ${movie.title}",
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop,
                                            // Hiển thị icon xem phim trong lúc ảnh đang tải từ trên mạng xuống
                                            placeholder = androidx.compose.ui.res.painterResource(id = android.R.drawable.ic_menu_gallery),
                                            // Hiển thị icon lỗi nếu link URL online bị chết hoặc sai định dạng
                                            error = androidx.compose.ui.res.painterResource(id = android.R.drawable.ic_delete)
                                        )
                                    } else {
                                        // Hiện icon dự phòng nếu link ảnh trống
                                        Icon(
                                            imageVector = Icons.Default.Movie,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(40.dp)
                                        )
                                    }
                                }

                                Column {
                                    Text(text = movie.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(text = "Thể loại: ${movie.genre}", fontSize = 12.sp, color = Color.Gray, maxLines = 1)
                                    Text(text = "Thời lượng: ${movie.duration} phút", fontSize = 12.sp, color = Color.Gray)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}