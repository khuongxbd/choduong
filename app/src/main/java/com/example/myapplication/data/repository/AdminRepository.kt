package com.example.myapplication.data.repository

import com.example.myapplication.data.model.Movie
import com.google.firebase.firestore.FirebaseFirestore
import com.example.myapplication.data.model.Showtime

class AdminRepository {
    private val firestore = FirebaseFirestore.getInstance()

    // 1. Tạo Danh mục phim mới
    fun addMovie(
        title: String,
        genre: String,
        director: String,
        castRaw: String,
        duration: Int,
        posterUrl: String, // Thêm tham số link ảnh ở đây
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val movieRef = firestore.collection("movies").document()
        val castList = castRaw.split(",").map { it.trim() }.filter { it.isNotEmpty() }

        val movieData = hashMapOf(
            "movieId" to movieRef.id,
            "title" to title,
            "genre" to genre,
            "director" to director,
            "cast" to castList,
            "duration" to duration,
            "posterUrl" to posterUrl // Lưu đường dẫn ảnh vào Firestore
        )

        movieRef.set(movieData)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it) }
    }

    // 2. Tạo phòng chiếu và tự động sinh ma trận danh sách ghế trống ban đầu
    fun createCinemaHall(hallName: String, totalRows: Int, totalCols: Int, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        val hallRef = firestore.collection("cinema_halls").document()
        val hallData = hashMapOf(
            "hallId" to hallRef.id,
            "hallName" to hallName,
            "totalRows" to totalRows,
            "totalCols" to totalCols
        )
        hallRef.set(hallData).addOnSuccessListener { onSuccess() }.addOnFailureListener { onFailure(it) }
    }

    // 3. Tạo Sự kiện Chiếu phim (Suất chiếu bán vé)
    fun createShowtime(showtime: Showtime, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        val showtimeRef = firestore.collection("showtimes").document()

        // Khởi tạo toàn bộ ghế trong phòng ở trạng thái trống ("available") để người mua lựa chọn
        val initialSeatsStatus = mutableMapOf<String, String>()
        for (r in 0 until showtime.totalRows) {
            val rowLetter = ('A' + r).toString()
            for (c in 1..showtime.totalCols) {
                initialSeatsStatus["$rowLetter$c"] = "available"
            }
        }

        val finalShowtime = showtime.copy(showtimeId = showtimeRef.id, seatsStatus = initialSeatsStatus)

        showtimeRef.set(finalShowtime)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it) }
    }

    // Thêm hàm này vào bên trong class AdminRepository trong file AdminRepository.kt
    fun deleteCinemaHall(hallId: String, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        firestore.collection("cinema_halls").document(hallId)
            .delete()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it) }
    }

    // Thêm các hàm này vào trong class AdminRepository (file AdminRepository.kt)

    // 1. Lấy danh sách phim để bỏ vào Dropdown
    fun getAllMovies(onSuccess: (List<Map<String, Any>>) -> Unit, onFailure: (Exception) -> Unit) {
        firestore.collection("movies").get()
            .addOnSuccessListener { snapshot ->
                val list = snapshot.documents.map { doc ->
                    mapOf("id" to doc.id, "title" to (doc.getString("title") ?: ""))
                }
                onSuccess(list)
            }
            .addOnFailureListener { onFailure(it) }
    }

    // 2. Lấy danh sách phòng chiếu để bỏ vào Dropdown
    fun getAllHalls(onSuccess: (List<Map<String, Any>>) -> Unit, onFailure: (Exception) -> Unit) {
        firestore.collection("cinema_halls").get()
            .addOnSuccessListener { snapshot ->
                val list = snapshot.documents.map { doc ->
                    mapOf(
                        "id" to doc.id,
                        "name" to (doc.getString("hallName") ?: ""),
                        "rows" to (doc.getLong("totalRows")?.toInt() ?: 0),
                        "cols" to (doc.getLong("totalCols")?.toInt() ?: 0)
                    )
                }
                onSuccess(list)
            }
            .addOnFailureListener { onFailure(it) }
    }

    // 3. Hàm tự động quét và xóa các suất chiếu đã kết thúc (Thời gian chiếu nhỏ hơn thời gian hiện tại)
    fun autoDeleteExpiredShowtimes() {
        val now = com.google.firebase.Timestamp.now()
        firestore.collection("showtimes")
            .whereLessThan("startTime", now) // Điều kiện: suất chiếu đã diễn ra trong quá khứ
            .get()
            .addOnSuccessListener { snapshot ->
                val batch = firestore.batch()
                for (doc in snapshot.documents) {
                    batch.delete(doc.reference)
                }
                batch.commit() // Thực hiện xóa hàng loạt (nếu có suất chiếu hết hạn)
            }
    }

    fun listenToMovies(onSuccess: (List<Movie>) -> Unit, onFailure: (Exception) -> Unit) {
        firestore.collection("movies")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onFailure(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { it.toObject(Movie::class.java) }
                    onSuccess(list)
                }
            }
    }

    // 2. Hàm Cập nhật (Sửa) phim đã có
    fun updateMovie(
        movieId: String,
        title: String,
        genre: String,
        director: String,
        castRaw: String,
        duration: Int,
        posterUrl: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val castList = castRaw.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val updateData = mapOf(
            "title" to title,
            "genre" to genre,
            "director" to director,
            "cast" to castList,
            "duration" to duration,
            "posterUrl" to posterUrl
        )
        firestore.collection("movies").document(movieId)
            .update(updateData)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it) }
    }

    // 3. Hàm Xóa phim
    fun deleteMovie(movieId: String, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        firestore.collection("movies").document(movieId)
            .delete()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it) }
    }
}