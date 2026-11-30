Tạo các Repository còn lại

CinemaRepository, RoomRepository, SeatRepository, ShowtimeRepository, ShowtimeSeatRepository.

Xây dựng Service & Nghiệp vụ tạo Suất chiếu (Admin)

API admin CRUD cho phim, rạp, phòng, suất chiếu.
Khi tạo một Showtime, tự động lấy toàn bộ Seat của Room đó để sinh sẵn các dòng showtime_seat tương ứng (trạng thái 0 = AVAILABLE).

API cho Khách hàng

Danh sách phim (có phân trang), chi tiết phim.
GET /showtimes?movieId={id}&date={YYYY-MM-DD} (lọc theo phim, rạp, ngày).
GET /showtimes/{id}/seats (xem sơ đồ ghế và trạng thái của suất chiếu).

DTO, Validation & Xử lý lỗi

Tách Request/Response DTO, không trả trực tiếp Entity ra Controller.
Thêm Bean Validation (@NotNull, @NotBlank, @Min, ...).
Thêm @RestControllerAdvice để xử lý lỗi tập trung.

Tài liệu API & Kiểm thử (cuối Phase 1)

Cấu hình springdoc-openapi (Swagger UI).
Viết test đầu tiên: JUnit 5, Mockito cho service và test repository với Testcontainers (Postgres thật).
Thí nghiệm N+1 query: cố tình gây N+1, bật log SQL đếm số câu truy vấn, sau đó tối ưu bằng JOIN FETCH hoặc @EntityGraph.

(Sau khi xong Phase 1 sẽ sang Phase 2: Identity — Spring Security, BCrypt, JWT và phân quyền admin/khách).