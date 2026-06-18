package com.example.myapplication.ui.auth

import androidx.lifecycle.ViewModel
import com.example.myapplication.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class AuthViewModel : ViewModel() {
    private val repository = AuthRepository()

    private val _loginState = MutableStateFlow<String?>(null)
    val loginState: StateFlow<String?> = _loginState

    private val _errorMessage = MutableStateFlow("")
    val errorMessage: StateFlow<String> = _errorMessage

    fun login(email: String, pass: String) {
        repository.loginUser(email, pass,
            onSuccess = { role -> _loginState.value = role },
            onFailure = { error ->
                _loginState.value = "error"
                _errorMessage.value = error.localizedMessage ?: "Đăng nhập thất bại"
            }
        )
    }

    // THÊM HÀM NÀY: Xử lý đăng ký tài khoản mới cho người mua (User)
    fun register(email: String, pass: String, fullName: String) {
        if (email.isBlank() || pass.isBlank() || fullName.isBlank()) {
            _loginState.value = "error"
            _errorMessage.value = "Vui lòng nhập đầy đủ thông tin!"
            return
        }
        repository.registerUser(email, pass, fullName,
            onSuccess = {
                _loginState.value = "register_success"
            },
            onFailure = { error ->
                _loginState.value = "error"
                _errorMessage.value = error.localizedMessage ?: "Đăng ký thất bại"
            }
        )
    }

    // THÊM HÀM NÀY: Xóa thông báo lỗi cũ khi đổi chế độ màn hình
    fun clearError() {
        _loginState.value = null
        _errorMessage.value = ""
    }
}