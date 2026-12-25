# Changelog — Lịch chiếu và sơ đồ ghế cho khách (2026-12-25)

> **Nhánh:** `feat/showtime-listing` → `develop`
> **Trạng thái:** 38/38 test xanh, đã gọi thử API thật với Postgres 16 (dự án dùng Postgres 17).

## Added

| Method | Endpoint | Mô tả | Status |
|---|---|---|---|
| GET | `/showtimes?movieId=&cinemaId=&date=&page=&size=` | Các suất còn bán vé của một phim trong một ngày (UC3) | 200 / 400 |
| GET | `/showtimes/{id}/seats` | Giá và trạng thái từng ghế, nhóm theo hàng (UC4) | 200 / 404 |

- **`TimeConfig`**: bean `Clock`, để test cố định được "bây giờ".

## Changed

- **Mọi API**: thiếu tham số bắt buộc nay trả 400 theo format `ErrorResponse` chung.

## Behavior notes

- `movieId` bắt buộc; `cinemaId` và `date` tùy chọn. `date` tính theo giờ Việt Nam, không gửi thì lấy hôm nay.
- Suất còn dưới 15 phút là chiếu, hoặc đã chiếu, thì không hiện trong lịch (đã đóng bán).
- `movieId` không tồn tại → 200 với danh sách rỗng.
- Chỉ sắp xếp được theo `startTime`. Server tự thêm `id` để thứ tự giữa các trang cố định.
- Sơ đồ ghế có hai trạng thái `AVAILABLE` và `SOLD`. Trạng thái đang giữ nằm ở Redis, sẽ thêm ở Phase 4.

## Thí nghiệm N+1: lấy 100 suất kèm tên phòng và rạp

50 rạp, 100 phòng, mỗi phòng 3 suất. Trung bình 200 lần chạy, DB cùng máy.

| Cách | Số câu SQL | Thời gian |
|---|---|---|
| Đọc `getRoom().getCinema()` từng suất | 151 | 8,92 ms |
| `JOIN FETCH` | 1 | 1,34 ms |
| Entity graph | 1 | 1,77 ms |
| **DTO projection (đang dùng)** | 1 | 0,66 ms |

151 = 1 câu lấy suất + 100 câu lấy phòng + 50 câu lấy rạp. API thật tốn 2 câu vì phân trang cần thêm `COUNT`.

Chi tiết kiến thức: `docs/knowledge/2026-12-25-showtime-listing-review.md`.
