# Sửa suất chiếu (2026-12-27)

`PUT /showtimes/{id}` nhận cùng body với lúc tạo.

- Suất đã đóng bán (còn dưới 15 phút) hoặc đã có ghế `SOLD`: 409.
- Kiểm tra phim, phòng, giá, trùng giờ như lúc tạo; trùng giờ bỏ qua chính suất đang sửa.
- Xóa rồi sinh lại `showtime_seat` trong cùng transaction.
- Sửa và xóa cùng khóa dòng `showtime`, để hai request không để lại ghế mồ côi (`showtime_seat` không có khóa ngoại).

## Còn để ngỏ

- Phase 4: việc bán ghế chen giữa lúc kiểm tra `SOLD` và lúc xóa ghế chưa được chặn.
- Xóa suất chưa chặn khi đã bán vé.
- Đổi thời lượng phim không cập nhật `end_time` của suất đã tạo.
