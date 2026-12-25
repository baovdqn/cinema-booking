# Ôn luyện — Seat layout (2026-12-25)

> **Phase:** Phase 1 — Catalog
> **Phạm vi:** `SeatController`, `SeatServiceImpl`, `SeatRepository`, `RoomRepository.findByIdForUpdate`, `SeatMapResponse`, test
> **Cách dùng:** đọc câu hỏi, **tự trả lời trước**, rồi mới mở đáp án. Câu có 🧪 nên tự chạy lại.

---

## A. Concurrency (quan trọng nhất)

**A1.** `createSeatLayout` đã kiểm tra `existsByRoomId` và DB có `uq_seat_room_row_number`. Vì sao vẫn phải khóa dòng `room`?
<details><summary>Đáp án</summary>

Đây là lỗi **check-then-act**: nhiều request cùng thấy "chưa có ghế" rồi cùng insert. Unique constraint chỉ chặn khi **trùng hàng và số ghế**. Hai sơ đồ có tên hàng khác nhau thì không vi phạm gì cả.

Kết quả đo với 8 request cùng lúc, mỗi request một tên hàng khác nhau, 50 ghế:

| | Kết quả | Số ghế trong phòng |
|---|---|---|
| Không khóa | 8 request đều 201 | 400 (8 sơ đồ trộn lẫn) |
| Có khóa | 1 request 201, 7 request 409 | 50 |
</details>

**A2.** Vì sao khóa dòng `room` mà không khóa `seat`?
<details><summary>Đáp án</summary>

Lúc đó chưa có dòng `seat` nào để khóa. Cần một dòng **đã tồn tại** đại diện cho cả nhóm, ở đây là phòng cha.
</details>

**A3.** Khóa được giữ tới khi nào? Bỏ `@Transactional` trên method thì sao?
<details><summary>Đáp án</summary>

Giữ tới khi transaction commit hoặc rollback. Cả ba bước khóa, kiểm tra, insert phải nằm trong **một** transaction thì khóa mới có tác dụng.
</details>

**A4.** 🧪 `PESSIMISTIC_WRITE` sinh ra SQL gì trên Postgres?
<details><summary>Đáp án</summary>

`select ... for no key update`. Loại này nhẹ hơn `for update`: vẫn chặn request khác cùng xin khóa đó, nhưng không chặn giao dịch chỉ cần kiểm tra khóa ngoại tới dòng `room`.
</details>

## B. Thiết kế API

**B1.** Vì sao không có `POST /seats` để tạo từng ghế?
<details><summary>Đáp án</summary>

Admin nghĩ theo **sơ đồ phòng**, không theo từng ghế. Một request trong một transaction thì hoặc tạo đủ, hoặc không tạo gì. 150 request riêng lẻ có thể dừng giữa chừng.
</details>

**B2.** `PATCH /seats/{id}` khác `PUT` ở chỗ nào? Vì sao dùng `Boolean` thay vì `boolean`?
<details><summary>Đáp án</summary>

PATCH chỉ sửa field được gửi, field `null` thì giữ nguyên. `boolean` không có `null`, nên "không gửi" sẽ lẫn với "gửi `false`" và ghế có thể bị tắt nhầm.
</details>

**B3.** Vì sao cho `PATCH` từng ghế nhưng cấm tạo lại sơ đồ?
<details><summary>Đáp án</summary>

Sửa ghế giữ nguyên `seat_id`. Tạo lại sẽ đổi `seat_id`, làm vé và `showtime_seat` trỏ tới ghế không còn tồn tại. `showtime_seat` không có khóa ngoại nên DB cũng không báo lỗi.
</details>

## C. Validation

**C1.** Bỏ `@Valid` trong `List<@NotNull @Valid SeatRowRequest>` thì chuyện gì xảy ra?
<details><summary>Đáp án</summary>

`@Valid` ở controller chỉ kiểm tra object ngoài. Các ràng buộc bên trong từng hàng (`@Min`, `@Max`...) sẽ **không chạy**. Khi có `@Valid`, lỗi chỉ rõ vị trí: `rows[1].seatCount`.
</details>

**C2.** Vì sao kiểm tra trùng hàng nằm trong service, không dùng annotation?
<details><summary>Đáp án</summary>

Annotation có sẵn kiểm tra từng giá trị riêng lẻ, còn đây là so sánh **giữa các phần tử**, và phải làm sau khi `trim()` và viết hoa. Viết custom validator cũng được, nhưng nhiều code hơn.
</details>

**C3.** `{"seatType": "GOLD"}` lỗi ở bước nào? Vì sao không vào `MethodArgumentNotValidException`?
<details><summary>Đáp án</summary>

Lỗi lúc Jackson chuyển JSON thành object, **trước** khi validation chạy, nên là `HttpMessageNotReadableException`.
</details>

## D. JPA và Stream

**D1.** `updateSeat` không gọi `save()`, sao DB vẫn được cập nhật?
<details><summary>Đáp án</summary>

**Dirty checking**: `seat` lấy trong transaction nên đang managed, Hibernate tự sinh `UPDATE` khi commit. Nếu quên `@Transactional` ghi đè `readOnly = true` của class thì API vẫn trả 200 nhưng DB không đổi.
</details>

**D2.** 🧪 `saveAll` 150 ghế sinh bao nhiêu câu `INSERT`?
<details><summary>Đáp án</summary>

150. `GenerationType.IDENTITY` buộc Hibernate insert ngay từng dòng để lấy id, nên không gom batch được. Chấp nhận được vì mỗi phòng chỉ tạo một lần. `showtime_seat` thì mỗi suất chiếu đều tạo, nên sẽ phải tối ưu.
</details>

**D3.** Vì sao `groupingBy` cần `LinkedHashMap::new`, và query sắp theo `id` thay vì `seatRow`?
<details><summary>Đáp án</summary>

`groupingBy` mặc định trả `HashMap`, không giữ thứ tự. Còn sắp theo chữ thì `"AA"` đứng trước `"B"`. Id tăng theo thứ tự admin khai báo nên giữ đúng thứ tự hàng.
</details>

## E. Test

**E1.** Mockito test và `@WebMvcTest` kiểm tra những gì khác nhau?
<details><summary>Đáp án</summary>

| | `SeatServiceImplTest` | `SeatControllerTest` |
|---|---|---|
| Khởi động Spring | Không | Chỉ tầng web |
| Kiểm tra | Logic nghiệp vụ | Status, validation, JSON, handler lỗi |
| Mock | Repository | Service |
</details>

**E2.** Vì sao hai loại test này không phát hiện được lỗi ở A1?
<details><summary>Đáp án</summary>

Khóa nằm trong Postgres, mà repository đã bị mock. Xóa `@Lock` thì 12 test vẫn xanh. Muốn bắt được phải test với Postgres thật (Testcontainers) và nhiều thread.
</details>

---

## Tự đánh giá

| Nhóm | Tự tin (1–5) | Cần làm lại thí nghiệm |
|---|---|---|
| A. Concurrency | | A1, A4 |
| B. Thiết kế API | | |
| C. Validation | | |
| D. JPA và Stream | | D2 |
| E. Test | | |
