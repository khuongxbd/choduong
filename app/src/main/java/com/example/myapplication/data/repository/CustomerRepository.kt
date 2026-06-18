package com.example.myapplication.data.repository

import com.example.myapplication.data.model.Booking
import com.example.myapplication.data.model.Movie
import com.example.myapplication.data.model.Showtime
import com.google.firebase.firestore.FirebaseFirestore

class CustomerRepository {
    private val firestore = FirebaseFirestore.getInstance()

    // 1. Lấy danh sách tất cả phim đang có trên hệ thống
    fun getNowShowingMovies(onSuccess: (List<Movie>) -> Unit, onFailure: (Exception) -> Unit) {
        firestore.collection("movies").get()
            .addOnSuccessListener { snapshot ->
                val movies = snapshot.documents.mapNotNull { it.toObject(Movie::class.java) }
                onSuccess(movies)
            }
            .addOnFailureListener { onFailure(it) }
    }

    // 2. Lấy danh sách các suất chiếu khả dụng của một bộ phim cụ thể
    fun getShowtimesByMovie(movieId: String, onSuccess: (List<Showtime>) -> Unit, onFailure: (Exception) -> Unit) {
        firestore.collection("showtimes")
            .whereEqualTo("movieId", movieId)
            .get()
            .addOnSuccessListener { snapshot ->
                val showtimes = snapshot.documents.mapNotNull { it.toObject(Showtime::class.java)?.copy(showtimeId = it.id) }
                onSuccess(showtimes)
            }
            .addOnFailureListener { onFailure(it) }
    }

    // 3. ĐẶT VÉ AN TOÀN (Transaction): Vừa lưu hóa đơn vừa đổi trạng thái ghế sang "booked"
    fun bookTickets(booking: Booking, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        val showtimeRef = firestore.collection("showtimes").document(booking.showtimeId)
        val bookingRef = firestore.collection("bookings").document()

        firestore.runTransaction { transaction ->
            val snapshot = transaction.get(showtimeRef)
            val showtime = snapshot.toObject(Showtime::class.java) ?: throw Exception("Suất chiếu không tồn tại!")

            // Lấy map trạng thái ghế hiện tại hoặc tạo mới
            val currentSeatsStatus = showtime.seatsStatus.toMutableMap()

            // Kiểm tra xem có ghế nào khách chọn đã bị người khác mua mất chưa
            for (seat in booking.seats) {
                if (currentSeatsStatus[seat] == "booked") {
                    throw Exception("Ghế $seat đã có người đặt trước! Vui lòng chọn ghế khác.")
                }
                currentSeatsStatus[seat] = "booked" // Đánh dấu đã đặt
            }

            // Thực hiện cập nhật đồng thời lên Firestore
            transaction.update(showtimeRef, "seatsStatus", currentSeatsStatus)
            transaction.set(bookingRef, booking.copy(bookingId = bookingRef.id))
        }.addOnSuccessListener {
            onSuccess()
        }.addOnFailureListener {
            onFailure(it)
        }
    }

    // Thêm vào trong class CustomerRepository (file CustomerRepository.kt)

    // 1. Lấy danh sách vé đã mua của riêng User đang đăng nhập
    fun getMyBookings(userId: String, onSuccess: (List<Booking>) -> Unit, onFailure: (Exception) -> Unit) {
        firestore.collection("bookings")
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error -> // Dùng Snapshot để khi hủy vé, giao diện tự biến mất/cập nhật luôn
                if (error != null) {
                    onFailure(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { it.toObject(Booking::class.java)?.copy(bookingId = it.id) }
                    // Sắp xếp vé mới mua lên đầu tiên
                    onSuccess(list.sortedByDescending { it.timestamp })
                }
            }
    }

    // 2. HỦY VÉ AN TOÀN (Transaction): Vừa xóa hóa đơn vừa trả lại ghế trống cho người khác mua
    fun cancelBooking(booking: Booking, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        val showtimeRef = firestore.collection("showtimes").document(booking.showtimeId)
        val bookingRef = firestore.collection("bookings").document(booking.bookingId)

        firestore.runTransaction { transaction ->
            // 1. Đọc dữ liệu suất chiếu hiện tại để biết sơ đồ ghế
            val snapshot = transaction.get(showtimeRef)
            if (snapshot.exists()) {
                val showtime = snapshot.toObject(Showtime::class.java)
                val currentSeatsStatus = showtime?.seatsStatus?.toMutableMap() ?: mutableMapOf()

                // 2. Giải phóng các ghế đã đặt (Xóa trạng thái "booked" của các ghế trong vé này)
                for (seat in booking.seats) {
                    currentSeatsStatus.remove(seat)
                }
                transaction.update(showtimeRef, "seatsStatus", currentSeatsStatus)
            }

            // 3. Xóa document Vé này khỏi danh sách đặt vé
            transaction.delete(bookingRef)
        }.addOnSuccessListener {
            onSuccess()
        }.addOnFailureListener {
            onFailure(it)
        }
    }
}