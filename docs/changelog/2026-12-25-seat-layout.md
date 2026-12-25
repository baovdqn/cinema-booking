# Changelog — Seat layout (2026-12-25)

> **Nhánh:** `feat/seat-layout` → `develop`
> **Trạng thái:** 12/12 test xanh, đã gọi thử API thật với Postgres 16 (dự án dùng Postgres 17).

## Added

- **`SeatController`**
  | Method | Endpoint | Mô tả | Status |
  |---|---|---|---|
  | POST | `/rooms/{roomId}/seats` | Tạo toàn bộ ghế của phòng trong một lần | 201 / 400 / 404 / 409 |
  | GET | `/rooms/{roomId}/seats` | Sơ đồ ghế nhóm theo hàng, kể cả ghế đang tắt | 200 / 404 |
  | PATCH | `/seats/{id}` | Đổi `seatType` hoặc `isActive` | 200 / 400 / 404 |
- **DTO**: `CreateSeatLayoutRequest`, `SeatRowRequest`, `UpdateSeatRequest`, `SeatMapResponse`, `SeatResponse`.
- **`RoomRepository.findByIdForUpdate`**: khóa dòng `room` khi tạo sơ đồ.
- **Test tự động đầu tiên**: `SeatServiceImplTest` (Mockito), `SeatControllerTest` (`@WebMvcTest`).

## Changed

- **`GlobalExceptionHandler`** (ảnh hưởng mọi API)
  - Thêm handler `HttpMessageNotReadableException`: JSON hỏng hoặc sai enum vẫn là 400, nhưng nay theo format `ErrorResponse`.
  - Thêm `uq_seat_room_row_number` vào danh sách unique constraint trả 409.

## Behavior notes

- Phòng đã có ghế thì không tạo lại sơ đồ được (**409**), vì vé và `showtime_seat` trỏ tới `seat_id`.
- Phòng hoặc rạp ngừng hoạt động → **404** với POST và GET.
- Tên hàng được `trim()` và chuyển thành chữ hoa; trùng sau khi chuẩn hóa → **400**.
- Tối đa 26 hàng, mỗi hàng tối đa 50 ghế.
- Thứ tự hàng trả về là thứ tự admin khai báo.
- Ghế `COUPLE` là 1 dòng, 1 giá, tính là 1 ghế.
- Phòng chưa có ghế → GET trả 200 với `rows` rỗng.

## Chưa làm

- Test tự động cho trường hợp 2 request tạo sơ đồ cùng lúc (cần Testcontainers). Hiện mới kiểm chứng bằng tay.
- Thêm hoặc bớt ghế sau khi đã tạo sơ đồ.
- Tắt ghế chỉ được ảnh hưởng tới suất chiếu tạo sau đó: thực hiện khi làm Showtime.

Chi tiết kiến thức: `docs/knowledge/2026-12-25-seat-layout-review.md`.
