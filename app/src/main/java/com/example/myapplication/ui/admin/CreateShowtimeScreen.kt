package com.example.myapplication.ui.admin

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.model.Showtime
import com.example.myapplication.data.repository.AdminRepository
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateShowtimeScreen(onBack: () -> Unit) {
    val repository = AdminRepository()
    val context = LocalContext.current

    // Tự động quét dọn suất chiếu cũ ngay khi Admin vào màn hình này
    LaunchedEffect(Unit) {
        repository.autoDeleteExpiredShowtimes()
    }

    // Các State lưu danh sách lấy từ Firebase về
    var moviesList by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }
    var hallsList by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }

    // Tải dữ liệu lên Dropdown khi mở màn hình
    LaunchedEffect(Unit) {
        repository.getAllMovies(onSuccess = { moviesList = it }, onFailure = {})
        repository.getAllHalls(onSuccess = { hallsList = it }, onFailure = {})
    }

    // State quản lý việc lựa chọn từ Dropdown
    var selectedMovie by remember { mutableStateOf<Map<String, Any>?>(null) }
    var selectedHall by remember { mutableStateOf<Map<String, Any>?>(null) }
    var movieDropdownExpanded by remember { mutableStateOf(false) }
    var hallDropdownExpanded by remember { mutableStateOf(false) }

    // State quản lý Giá vé và Thời gian chọn
    var ticketPrice by remember { mutableStateOf("") }
    val calendar = remember { Calendar.getInstance() }
    var selectedDateTimeText by remember { mutableStateOf("Bấm chọn ngày & giờ chiếu") }
    var finalTimestamp by remember { mutableStateOf<Timestamp?>(null) }

    // Format hiển thị ngày giờ thân thiện với người dùng
    val sdf = SimpleDateFormat("dd/MM/yyyy - HH:mm", Locale.getDefault())

    // Hàm hiển thị Date & Time Picker liên tục
    val showDateTimePicker = {
        DatePickerDialog(context, { _, year, month, dayOfMonth ->
            calendar.set(Calendar.YEAR, year)
            calendar.set(Calendar.MONTH, month)
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)

            TimePickerDialog(context, { _, hourOfDay, minute ->
                calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                calendar.set(Calendar.MINUTE, minute)
                calendar.set(Calendar.SECOND, 0)

                finalTimestamp = Timestamp(calendar.time)
                selectedDateTimeText = sdf.format(calendar.time)
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show()
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tạo Suất Chiếu Mới", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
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
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // ---- DROPDOWN 1: CHỌN PHIM ----
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = selectedMovie?.get("title")?.toString() ?: "",
                    onValueChange = {},
                    label = { Text("Chọn Phim") },
                    readOnly = true, // Không cho gõ chữ bừa bãi
                    modifier = Modifier.fillMaxWidth().clickable { movieDropdownExpanded = true },
                    enabled = false, // Vô hiệu hóa gõ, kích hoạt click qua màu sắc TextField bằng cách bọc Box ngoài
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledTextColor = MaterialTheme.colorScheme.onSurface,
                        disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        disabledBorderColor = MaterialTheme.colorScheme.outline
                    )
                )
                DropdownMenu(
                    expanded = movieDropdownExpanded,
                    onDismissRequest = { movieDropdownExpanded = false },
                    modifier = Modifier.fillMaxWidth(0.85f)
                ) {
                    moviesList.forEach { movie ->
                        DropdownMenuItem(
                            text = { Text(movie["title"].toString()) },
                            onClick = {
                                selectedMovie = movie
                                movieDropdownExpanded = false
                            }
                        )
                    }
                }
                // Lớp phủ tàng hình bắt sự kiện click lên toàn bộ ô nhập
                Box(modifier = Modifier.matchParentSize().clickable { movieDropdownExpanded = true })
            }

            // ---- DROPDOWN 2: CHỌN PHÒNG CHIẾU ----
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = selectedHall?.get("name")?.toString() ?: "",
                    onValueChange = {},
                    label = { Text("Chọn Phòng Chiếu") },
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = false,
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledTextColor = MaterialTheme.colorScheme.onSurface,
                        disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        disabledBorderColor = MaterialTheme.colorScheme.outline
                    )
                )
                DropdownMenu(
                    expanded = hallDropdownExpanded,
                    onDismissRequest = { hallDropdownExpanded = false },
                    modifier = Modifier.fillMaxWidth(0.85f)
                ) {
                    hallsList.forEach { hall ->
                        DropdownMenuItem(
                            text = { Text("${hall["name"]} (${hall["rows"]}x${hall["cols"]} ghế)") },
                            onClick = {
                                selectedHall = hall
                                hallDropdownExpanded = false
                            }
                        )
                    }
                }
                Box(modifier = Modifier.matchParentSize().clickable { hallDropdownExpanded = true })
            }

            // ---- BỘ CHỌN: NGÀY & GIỜ CHIẾU PHIM ----
            OutlinedTextField(
                value = selectedDateTimeText,
                onValueChange = {},
                label = { Text("Thời Gian Chiếu") },
                readOnly = true,
                leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = null) },
                modifier = Modifier.fillMaxWidth().clickable { showDateTimePicker() },
                enabled = false,
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = if (finalTimestamp != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.error,
                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    disabledBorderColor = MaterialTheme.colorScheme.outline
                )
            )
            // Lớp phủ click cho thời gian
            Box(modifier = Modifier.fillMaxWidth().height(56.dp).clickable { showDateTimePicker() })

            // ---- Ô NHẬP: GIÁ VÉ (VNĐ) ----
            OutlinedTextField(
                value = ticketPrice,
                onValueChange = { ticketPrice = it },
                label = { Text("Giá vé (VNĐ)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium
            )

            Spacer(modifier = Modifier.height(16.dp))

            // ---- NÚT PHÁT HÀNH SUẤT CHIẾU ----
            Button(
                onClick = {
                    val price = ticketPrice.toDoubleOrNull() ?: 0.0
                    if (selectedMovie == null || selectedHall == null || finalTimestamp == null || price <= 0) {
                        Toast.makeText(context, "Vui lòng nhập chọn đầy đủ thông tin hợp lệ!", Toast.LENGTH_SHORT).show()
                    } else {
                        // Trích xuất cấu hình phòng đã chọn tự động để sinh số ghế
                        val rows = selectedHall!!["rows"] as Int
                        val cols = selectedHall!!["cols"] as Int

                        val newShowtime = Showtime(
                            movieId = selectedMovie!!["id"].toString(),
                            movieTitle = selectedMovie!!["title"].toString(),
                            hallId = selectedHall!!["id"].toString(),
                            hallName = selectedHall!!["name"].toString(),
                            startTime = finalTimestamp!!, // Lưu đúng mốc thời gian Admin chọn
                            ticketPrice = price,
                            totalRows = rows,
                            totalCols = cols
                        )

                        repository.createShowtime(newShowtime,
                            onSuccess = {
                                Toast.makeText(context, "Phát hành suất chiếu thành công!", Toast.LENGTH_SHORT).show()
                                onBack()
                            },
                            onFailure = {
                                Toast.makeText(context, "Lỗi: ${it.message}", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = MaterialTheme.shapes.large
            ) {
                Text("PHÁT HÀNH SUẤT CHIẾU", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}