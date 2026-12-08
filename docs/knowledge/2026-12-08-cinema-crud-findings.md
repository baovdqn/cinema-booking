# Findings — Cinema CRUD (2026-12-08)

> **Phase:** Phase 1 — Catalog
> **Phạm vi:** `CinemaController`, `CinemaService`/`CinemaServiceImpl`, `CinemaRepository`, `CinemaRequest`/`CinemaResponse`
> **Trạng thái:** đã compile được, **chưa** chạy app để gọi thử API.

## Bug đã sửa qua các vòng review

| Bug | Hậu quả | Cách sửa |
|---|---|---|
| `createCinema` không set `name` | Mọi `POST /cinemas` lỗi 500 (vi phạm NOT NULL) | Set đủ field từ request |
| `@Size` trong DTO lệch với cột DB (`city` 500 so với `VARCHAR(100)`, `name` thiếu giới hạn) | Validation cho qua, DB từ chối, trả về 500 | `@Size` phải khớp với độ dài cột trong changelog |
| Xóa cứng `cinema` | Vướng `fk_room_cinema ... ON DELETE RESTRICT`, trả về 500 | Xóa mềm: `isActive = false` |
| `@RequestMapping("/movies")` trong `CinemaController` | Trùng mapping với `MovieController`, app không khởi động | Đổi sang `/cinemas` |
| Timestamp set cả trong service lẫn `@PrePersist`/`@PreUpdate` | Logic trùng, dễ lệch | Để entity tự quản lý timestamp |

**Bài học:** DB constraint (NOT NULL, độ dài, FK) phải được chặn sớm ở DTO hoặc service. Nếu không, lỗi rơi xuống DB và người dùng nhận về 500 thay vì 400.

## Câu hỏi thiết kế còn mở

1. **Rạp ngừng hoạt động: GET thì 404, nhưng PUT/DELETE vẫn dùng được.**
   `getCinemaById` lọc theo `isActive = true`, còn `update`/`delete` dùng `findById`. Admin có thể mở lại rạp bằng `PUT` với `isActive: true`.
   → Khi có Phase 2 (phân quyền): API cho khách chỉ thấy rạp đang hoạt động, API cho admin thấy tất cả. Có nên tách endpoint admin ra không?

2. **Tạo rạp với `isActive: false`** sẽ tạo được, nhưng ngay sau đó `GET` trả về 404. Có nên cho phép tạo rạp ở trạng thái ngừng hoạt động không?

3. **Dirty checking:** trong `updateCinema`, entity đã ở trạng thái managed, nên `save()` là thừa (xem `2026-12-01-movie-crud-lessons.md` mục 2).
   → Thử nghiệm: bỏ `save()`, bật `show-sql`, kiểm tra xem vẫn có câu `UPDATE` hay không.

4. **Ảnh hưởng tới các phần sau:** rạp đã ngừng hoạt động thì Room / Showtime của nó xử lý thế nào?
   - Có còn tạo được Showtime mới cho phòng của rạp đó không?
   - Các suất chiếu đã mở bán có còn đặt vé được không?
   → Cần quyết định trước khi làm nghiệp vụ tạo Showtime.

5. **`address` DTO giới hạn 500, khớp với DB.** Nếu sau này đổi độ dài cột thì phải sửa cả changelog lẫn DTO. Có nên gom các giới hạn độ dài vào hằng số dùng chung không?

## Việc tiếp theo

- [ ] Chạy app, test tay: tạo, sửa, xóa mềm, GET rạp đã ngừng hoạt động (404), `?sort=abc` (400), `city` dài 101 ký tự (400).
- [ ] Trả lời câu hỏi 4 trước khi làm Showtime.
