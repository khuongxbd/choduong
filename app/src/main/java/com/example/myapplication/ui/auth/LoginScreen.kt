package com.example.myapplication.ui.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun LoginScreen(
    onNavigateToAdmin: () -> Unit,
    onNavigateToCustomer: () -> Unit
) {
    // 1. Khởi tạo và liên kết với ViewModel chung cho luồng Auth
    val authViewModel: AuthViewModel = viewModel()

    // 2. Các State quản lý dữ liệu nhập vào ô Text
    var isLoginMode by remember { mutableStateOf(true) } // True: Đăng nhập, False: Đăng ký
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    // 3. Lắng nghe trạng thái từ phía ViewModel bắn về
    val loginState by authViewModel.loginState.collectAsState()
    val errorMessage by authViewModel.errorMessage.collectAsState()

    // Lắng nghe trạng thái đăng nhập thành công để điều hướng dựa vào Role
    LaunchedEffect(loginState) {
        when (loginState) {
            "admin" -> onNavigateToAdmin()
            "customer" -> onNavigateToCustomer()
            "register_success" -> {
                // Nếu đăng ký thành công, tự động chuyển về chế độ đăng nhập để user vào app
                isLoginMode = true
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Tiêu đề động thay đổi theo chế độ màn hình
        Text(
            text = if (isLoginMode) "Rạp Chiếu Phim Online" else "Đăng Ký Tài Khoản",
            fontSize = 24.sp,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        // Nếu ở chế độ Đăng Ký -> Hiện thêm ô nhập Họ tên
        if (!isLoginMode) {
            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = { Text("Họ và tên") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Ô nhập Email
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Ô nhập Mật khẩu
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Mật khẩu") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        // Hiển thị thông báo lỗi bằng chữ màu đỏ nếu Firebase phản hồi thất bại
        if (loginState == "error") {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Nút bấm chính thực hiện tác vụ hành động
        Button(
            onClick = {
                if (isLoginMode) {
                    authViewModel.login(email, password)
                } else {
                    // Khi đăng ký, gọi hàm tạo user (mặc định phân quyền "customer" trong Repository)
                    authViewModel.register(email, password, fullName)
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text(if (isLoginMode) "Đăng Nhập" else "Đăng Ký Ngay")
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Dòng chữ hỗ trợ người dùng chuyển đổi qua lại giữa 2 chế độ Đăng nhập / Đăng ký
        Text(
            text = if (isLoginMode) "Chưa có tài khoản? Đăng ký ngay" else "Đã có tài khoản? Quay lại Đăng nhập",
            color = MaterialTheme.colorScheme.primary,
            textDecoration = TextDecoration.Underline,
            modifier = Modifier
                .clickable {
                    isLoginMode = !isLoginMode
                    // Reset thông báo lỗi cũ khi chuyển chế độ
                    authViewModel.clearError()
                }
                .padding(8.dp)
        )
    }
}