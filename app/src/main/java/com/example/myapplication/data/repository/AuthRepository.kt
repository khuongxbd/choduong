package com.example.myapplication.data.repository

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AuthRepository {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    // Đăng nhập bằng Email/Password và lấy Role về
    fun loginUser(email: String, pass: String, onSuccess: (String) -> Unit, onFailure: (Exception) -> Unit) {
        auth.signInWithEmailAndPassword(email, pass)
            .addOnSuccessListener { authResult ->
                val uid = authResult.user?.uid ?: ""

                // Lấy quyền role từ Firestore
                firestore.collection("users").document(uid).get()
                    .addOnSuccessListener { document ->
                        if (document != null && document.exists()) {
                            val role = document.getString("role")?.trim() ?: "customer"
                            Log.d("DEBUG_ROLE", "User UID: $uid có quyền là: $role")
                            onSuccess(role)
                        } else {
                            Log.d("DEBUG_ROLE", "Không tìm thấy Document của User này, tự động gán customer")
                            onSuccess("customer")
                        }
                    }
                    .addOnFailureListener {
                        Log.e("DEBUG_ROLE", "Lỗi đọc Firestore: ${it.message}")
                        onFailure(it)
                    }
            }
            .addOnFailureListener { onFailure(it) }
    }

    // Đăng ký tài khoản mới (Mặc định tạo tài khoản khách hàng, admin sẽ tạo thủ công trên Firebase)
    fun registerUser(email: String, pass: String, fullName: String, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        auth.createUserWithEmailAndPassword(email, pass)
            .addOnSuccessListener { authResult ->
                val uid = authResult.user?.uid ?: ""
                val userData = hashMapOf(
                    "uid" to uid,
                    "email" to email,
                    "fullName" to fullName,
                    "role" to "customer" // Mặc định là người mua vé
                )
                firestore.collection("users").document(uid).set(userData)
                    .addOnSuccessListener { onSuccess() }
                    .addOnFailureListener { onFailure(it) }
            }
            .addOnFailureListener { onFailure(it) }
    }
}