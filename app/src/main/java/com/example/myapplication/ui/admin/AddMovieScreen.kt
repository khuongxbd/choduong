package com.example.myapplication.ui.admin

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.myapplication.data.model.Movie
import com.example.myapplication.data.repository.AdminRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMovieScreen(onBack: () -> Unit) {
    val repository = AdminRepository()
    val context = LocalContext.current

    // List lưu danh sách phim lấy real-time từ Database về
    var moviesList by remember { mutableStateOf<List<Movie>>(emptyList()) }

    // State quản lý dữ liệu nhập vào Form
    var title by remember { mutableStateOf("") }
    var genre by remember { mutableStateOf("") }
    var director by remember { mutableStateOf("") }
    var cast by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("") }
    var posterUrl by remember { mutableStateOf("") } // Dùng URL Online bằng chữ

    // State nhận biết đang ở chế độ Thêm mới hay đang Sửa phim
    var editingMovieId by remember { mutableStateOf<String?>(null) }

    // Lắng nghe danh sách phim tự động cập nhật
    LaunchedEffect(Unit) {
        repository.listenToMovies(
            onSuccess = { moviesList = it },
            onFailure = { Toast.makeText(context, "Lỗi tải phim: ${it.message}", Toast.LENGTH_SHORT).show() }
        )
    }

    // Hàm xóa sạch form để đưa về trạng thái thêm mới
    val clearForm = {
        title = ""
        genre = ""
        director = ""
        cast = ""
        duration = ""
        posterUrl = ""
        editingMovieId = null
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (editingMovieId == null) "Thêm Phim Mới" else "Chỉnh Sửa Phim", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                    }
                },
                actions = {
                    if (editingMovieId != null) {
                        IconButton(onClick = { clearForm() }) {
                            Icon(Icons.Default.Clear, contentDescription = "Hủy sửa", tint = MaterialTheme.colorScheme.error)
                        }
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
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // ---- KHỐI HIỂN THỊ TRỰC QUAN ẢNH QUA URL ----
            Text(
                text = "Xem trước Poster Phim",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.align(Alignment.Start),
                fontWeight = FontWeight.Bold
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                if (posterUrl.isNotBlank()) {
                    AsyncImage(
                        model = posterUrl,
                        contentDescription = "Poster preview",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Movie, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(44.dp))
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Dán URL ảnh xuống ô dưới để hiển thị", color = Color.Gray, fontSize = 13.sp)
                    }
                }
            }

            // Ô Nhập Link URL Ảnh Online
            OutlinedTextField(
                value = posterUrl,
                onValueChange = { posterUrl = it },
                label = { Text("Đường dẫn URL ảnh online (https://...)") },
                leadingIcon = { Icon(Icons.Default.Image, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium
            )

            // Các trường điền thông tin chữ
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Tên phim") },
                leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium
            )

            OutlinedTextField(
                value = genre,
                onValueChange = { genre = it },
                label = { Text("Thể loại (Ví dụ: Hành động, Hài)") },
                leadingIcon = { Icon(Icons.Default.List, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium
            )

            OutlinedTextField(
                value = director,
                onValueChange = { director = it },
                label = { Text("Đạo diễn") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium
            )

            OutlinedTextField(
                value = cast,
                onValueChange = { cast = it },
                label = { Text("Danh sách diễn viên (Cách nhau bởi dấu phẩy)") },
                placeholder = { Text("Ví dụ: Trấn Thành, Ninh Dương Lan Ngọc") },
                leadingIcon = { Icon(Icons.Default.AccountBox, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium
            )

            OutlinedTextField(
                value = duration,
                onValueChange = { duration = it },
                label = { Text("Thời lượng (phút)") },
                leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium
            )

            Spacer(modifier = Modifier.height(4.dp))

            // ---- NÚT LƯU HOẶC CẬP NHẬT BIẾN THIÊN THEO TRẠNG THÁI ----
            Button(
                onClick = {
                    val durationInt = duration.toIntOrNull() ?: 0
                    if (title.isBlank() || genre.isBlank() || director.isBlank() || cast.isBlank() || durationInt <= 0) {
                        Toast.makeText(context, "Vui lòng nhập đầy đủ dữ liệu hợp lệ!", Toast.LENGTH_SHORT).show()
                    } else {
                        if (editingMovieId == null) {
                            // Chế độ: THÊM MỚI
                            repository.addMovie(
                                title = title, genre = genre, director = director, castRaw = cast,
                                duration = durationInt, posterUrl = posterUrl,
                                onSuccess = {
                                    Toast.makeText(context, "Thêm phim thành công!", Toast.LENGTH_SHORT).show()
                                    clearForm()
                                },
                                onFailure = { Toast.makeText(context, "Lỗi: ${it.message}", Toast.LENGTH_SHORT).show() }
                            )
                        } else {
                            // Chế độ: SỬA ĐỔI (CẬP NHẬT)
                            repository.updateMovie(
                                movieId = editingMovieId!!, title = title, genre = genre, director = director,
                                castRaw = cast, duration = durationInt, posterUrl = posterUrl,
                                onSuccess = {
                                    Toast.makeText(context, "Cập nhật phim thành công!", Toast.LENGTH_SHORT).show()
                                    clearForm()
                                },
                                onFailure = { Toast.makeText(context, "Lỗi sửa: ${it.message}", Toast.LENGTH_SHORT).show() }
                            )
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = MaterialTheme.shapes.large,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (editingMovieId == null) MaterialTheme.colorScheme.primary else Color(0xFFE65100)
                )
            ) {
                Text(
                    text = if (editingMovieId == null) "XÁC NHẬN LƯU PHIM" else "CẬP NHẬT THÔNG TIN PHIM",
                    fontWeight = FontWeight.Bold, fontSize = 15.sp
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), thickness = 2.dp)

            // ---- DANH SÁCH TOÀN BỘ CÁC PHIM ĐÃ TẠO (QUẢN LÝ SỬA / XÓA) ----
            Text(
                text = "Danh Sách Danh Mục Phim (${moviesList.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Start)
            )

            if (moviesList.isEmpty()) {
                Text("Chưa có bộ phim nào được tạo.", color = Color.Gray, fontSize = 14.sp)
            } else {
                // Hiển thị danh sách lặp tuần tự
                moviesList.forEach { movie ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Ảnh nhỏ bên trái hàng danh sách
                            Card(modifier = Modifier.size(60.dp, 80.dp), shape = MaterialTheme.shapes.small) {
                                AsyncImage(
                                    model = movie.posterUrl,
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            // Nội dung chữ
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = movie.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1)
                                Text(text = "Thể loại: ${movie.genre}", fontSize = 12.sp, color = Color.Gray)
                                Text(text = "${movie.duration} phút", fontSize = 12.sp, color = Color.Gray)
                            }

                            // Cụm icon Sửa / Xóa tác vụ nhanh
                            Row {
                                // Nút Sửa: Bấm vào đẩy dữ liệu lên form để chỉnh sửa
                                IconButton(onClick = {
                                    editingMovieId = movie.movieId
                                    title = movie.title
                                    genre = movie.genre
                                    director = movie.director
                                    cast = movie.cast.joinToString(", ")
                                    duration = movie.duration.toString()
                                    posterUrl = movie.posterUrl
                                }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Sửa", tint = MaterialTheme.colorScheme.primary)
                                }

                                // Nút Xóa hẳn phim
                                IconButton(onClick = {
                                    repository.deleteMovie(movie.movieId,
                                        onSuccess = { Toast.makeText(context, "Đã xóa: ${movie.title}", Toast.LENGTH_SHORT).show() },
                                        onFailure = { Toast.makeText(context, "Lỗi xóa: ${it.message}", Toast.LENGTH_SHORT).show() }
                                    )
                                }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Xóa", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}