# Changelog — Tạo và xóa suất chiếu (2026-12-25)

> **Nhánh:** `feat/showtime-create` → `develop`
> **Trạng thái:** 30/30 test xanh, đã gọi thử API thật với Postgres 16 (dự án dùng Postgres 17).

## Added

- **`ShowtimeController`** (`/showtimes`)
  | Method | Endpoint | Mô tả | Status |
  |---|---|---|---|
  | GET | `/showtimes/{id}` | Xem một suất | 200 / 404 |
  | POST | `/showtimes` | Tạo suất và sinh `showtime_seat` cho mọi ghế đang hoạt động | 201 / 400 / 409 / 422 |
  | DELETE | `/showtimes/{id}` | Xóa hẳn suất và ghế của suất | 204 / 404 |
- **`ShowtimeSeatRepository.insertActiveSeats`**: sinh ghế bằng một câu `INSERT ... SELECT`.
- **`ShowtimeRepositoryTest`**: test repository đầu tiên chạy trên Postgres thật.

## Changed

- **Tắt rạp hoặc phòng** (`DELETE`, hoặc `PUT` với `isActive = false`) khi còn suất chưa kết thúc → **409**. Trước đây luôn thành công.
- **`PUT /rooms/{id}` và `DELETE /rooms/{id}`** nay khóa dòng `room` trong lúc xử lý.
- **`GlobalExceptionHandler`**: lỗi `23P01` (exclusion violation) → **409**.

## Behavior notes

- `endTime` do server tính: giờ bắt đầu + thời lượng phim, không cộng thời gian dọn phòng.
- `startTime` phải có múi giờ (`+07:00` hoặc `Z`), thiếu thì **400**.
- **422** khi: phim không tồn tại hoặc đã `ENDED`; phòng không tồn tại, hoặc phòng/rạp đã tắt; phòng chưa có ghế hoạt động; thiếu giá cho loại ghế phòng đang có.
- Thừa giá cho loại ghế phòng không có thì bỏ qua.
- Suất nối tiếp nhau (19:00–21:00 rồi 21:00–23:00) được phép.

## Số đo: sinh 150 ghế cho một suất

| Cách | Số câu SQL | Thời gian (trung bình 20 lần, DB cùng máy) |
|---|---|---|
| `saveAll` | 300 | 26,7 ms |
| `INSERT ... SELECT` | 1 | 1,3 ms |

Khi DB ở máy khác, chênh lệch sẽ lớn hơn vì mỗi câu SQL tốn thêm một lượt đi về qua mạng.

## Chưa làm

- `PUT /showtimes/{id}`: hiện muốn sửa thì xóa rồi tạo lại.
- API cho khách: lịch chiếu và sơ đồ ghế của suất (PR tiếp theo).
- Chặn xóa suất đã có người đặt: khóa ngoại của `booking` sẽ lo ở Phase 4.
- Các trường hợp chạy đồng thời mới kiểm chứng bằng tay, chưa có test tự động.

Chi tiết kiến thức: `docs/knowledge/2026-12-25-showtime-create-review.md`.
