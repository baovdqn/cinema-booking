# Ôn luyện — Room CRUD (2026-12-09 → 2026-12-13)

> **Phase:** Phase 1 — Catalog
> **Phạm vi:** `RoomController`, `RoomService`/`RoomServiceImpl`, `RoomRepository`, `CreateRoomRequest`/`UpdateRoomRequest`, `RoomResponse`, `BusinessException`, `GlobalExceptionHandler`
> **Trạng thái:** compile OK, **chưa test tay** bằng app thật.
> **Cách dùng:** đọc câu hỏi, **tự trả lời trước**, rồi mới mở đáp án. Câu có 🧪 nên chạy thử để kiểm chứng.

---

## A. Request binding

**A1.** `@RequestParam` và `@ParameterObject` khác nhau thế nào? `Pageable` lấy dữ liệu từ đâu?
<details><summary>Đáp án</summary>

Cả hai đều đọc từ **query string trên URL**. Body JSON thì dùng `@RequestBody`.
- `Pageable` được `PageableHandlerMethodArgumentResolver` đọc tự động từ `?page=&size=&sort=`.
- `@PageableDefault` có tác dụng khi chạy: đặt giá trị mặc định.
- `@ParameterObject` là annotation của **springdoc**, chỉ ảnh hưởng tới Swagger: tách `Pageable` thành 3 ô nhập. Bỏ nó đi thì API vẫn chạy bình thường.
</details>

**A2.** `@NotNull Long cinemaId` đã được validate rồi, sao `room.setCinema(request.cinemaId())` vẫn không compile?
<details><summary>Đáp án</summary>

Sai kiểu: `cinema` có kiểu entity `Cinema`, không phải `Long`. `@NotNull` chỉ đảm bảo giá trị không null. Nó không kiểm tra rạp có tồn tại không, và không biến id thành entity. Phải lấy entity qua `CinemaRepository`.
</details>

**A3.** `findById(id)` khác `getReferenceById(id)` ở chỗ nào? Vì sao chọn `findById...` ở đây?
<details><summary>Đáp án</summary>

| | `findById` | `getReferenceById` |
|---|---|---|
| Query DB | Chạy `SELECT` ngay | Không, chỉ tạo proxy chứa id |
| Id không tồn tại | Bạn tự ném lỗi → 422/404 | Lỗi FK khi flush → 500 |

Ở đây cần trả về lỗi rõ ràng **và** kiểm tra `isActive`, nên phải query.
</details>

## B. Status code & chuẩn lỗi

**B1.** `POST /rooms` với `cinemaId` không tồn tại nên trả 404 hay 422? Vì sao?
<details><summary>Đáp án</summary>

**422 Unprocessable Content** (RFC 9110). 404 có nghĩa là *tài nguyên ở URL đang gọi* không tồn tại, mà `/rooms` vẫn tồn tại. Thứ không tồn tại là dữ liệu được tham chiếu trong body.

| Tình huống | Status |
|---|---|
| Thiếu field, sai kiểu, JSON hỏng | 400 |
| Tham chiếu trong body không hợp lệ | 422 |
| `GET /rooms/999` | 404 |
| Trùng tên phòng trong rạp | 409 |
</details>

**B2.** Chuẩn quốc tế cho body lỗi là gì? Spring hỗ trợ thế nào?
<details><summary>Đáp án</summary>

**RFC 9457 Problem Details** (`application/problem+json`, gồm các field `type`, `title`, `status`, `detail`, `instance`). Spring 6+ có sẵn class `ProblemDetail`. Dự án hiện vẫn dùng `ErrorResponse` riêng; chuyển sang `ProblemDetail` thì làm thành một PR riêng.
</details>

**B3.** Vì sao dùng `BusinessException(HttpStatus, message)` thay vì mỗi status một class?
<details><summary>Đáp án</summary>

Chỉ cần **1 handler** cho mọi status. Class con (ví dụ `class X extends BusinessException`) vẫn dùng chung handler đó, vì `@ExceptionHandler` bắt được cả class con. Nếu có cả handler riêng cho class con thì Spring chọn handler **cụ thể nhất**.
</details>

**B4.** Ném `BusinessException` nhưng quên `@ExceptionHandler(BusinessException.class)` trên method xử lý thì client nhận gì?
<details><summary>Đáp án</summary>

**500**. Method không có annotation thì Spring không biết nó tồn tại.
</details>

**B5.** Vì sao handler `DataIntegrityViolationException` không được trả 409 cho mọi trường hợp?
<details><summary>Đáp án</summary>

Exception này xảy ra cả khi vi phạm **NOT NULL, FK, CHECK**, và những lỗi đó là bug của server. Trả 409 "trùng lặp" sẽ **che mất bug**. Cách làm hiện tại:
- Dò theo chuỗi `getCause()` để tìm `org.hibernate.exception.ConstraintViolationException`, rồi lấy `getConstraintName()`.
- Nếu là unique constraint đã biết (`uq_room_cinema_name`) thì trả **409**.
- Lỗi khác thì `log.error` và trả **500** với message chung, không lộ SQL.
</details>

## C. Lambda & Optional

**C1.** Đoạn sau sai ở đâu?
```java
.orElseThrow(() -> throw newBusinessException(...); );
```
<details><summary>Đáp án</summary>

`orElseThrow` cần lambda **trả về** exception, nó sẽ tự ném. Vì vậy không có `throw` trong lambda, phải có dấu cách trong `new BusinessException`, và không có `;` bên trong:
`.orElseThrow(() -> new BusinessException(...))`
</details>

**C2.** Lỗi logic trong `room.setIsActive(request.isActive() != null ? false : true);` là gì?
<details><summary>Đáp án</summary>

Logic bị **đảo**: gửi `true` thì nhận `false`, còn không gửi gì thì nhận `true`. Đây là lỗi nguy hiểm vì không ném exception nào. Đúng phải là: chỉ set khi `!= null`, còn lại giữ mặc định của entity.
</details>

## D. Repository & query

**D1.** `findByIdAndIsActiveTrue` hoạt động thế nào? Lỗi tên method được phát hiện khi nào?
<details><summary>Đáp án</summary>

Đây là **derived query**: Spring Data tách tên method thành từng phần `find` · `By` · `Id` · `And` · `IsActive` · `True`, rồi sinh JPQL `where c.id = ?1 and c.isActive = true`. Việc này diễn ra **lúc khởi động**, nên sai tên field thì app không khởi động được (`PropertyReferenceException`). Tên trong method là **field Java**, không phải tên cột DB.
</details>

**D2.** `findByIsActiveTrueAndCinemaIsActiveTrue` lọc theo những gì?
<details><summary>Đáp án</summary>

`room.isActive = true` **và** `room.cinema.isActive = true`. `CinemaIsActive` là field lồng, Spring tự sinh join sang `cinema`.
</details>

**D3.** Khi nào dùng derived query, `@Query` JPQL, native query và `Specification`?
<details><summary>Đáp án</summary>

| Tình huống | Dùng |
|---|---|
| 1–3 điều kiện cố định | Derived query |
| Có join, `join fetch`, điều kiện dài nhưng cố định | `@Query` JPQL |
| Cần cú pháp riêng của Postgres | Native query (không được kiểm tra lúc khởi động, dùng tên cột) |
| Bộ lọc tùy chọn theo request | `Specification` |
| Kết quả chỉ 1 dòng, lọc thêm đơn giản | `findById(...).filter(...)` |
</details>

**D4.** 🧪 Trong native query, viết sai `is_activ` thì app có khởi động được không?
<details><summary>Đáp án</summary>

Có. Spring **không** kiểm tra native SQL lúc khởi động, nên lỗi chỉ xuất hiện khi gọi tới method. Đây là điểm yếu lớn nhất so với derived query và JPQL.
</details>

**D5.** 🧪 `getAllRooms` gọi `room.getCinema().getId()` trên quan hệ LAZY. Với 10 phòng thì có bị N+1 không?
<details><summary>Đáp án</summary>

Thường là không. Proxy LAZY của Hibernate đã chứa sẵn id (lấy từ cột `cinema_id`), nên `getId()` không cần khởi tạo proxy. Nếu gọi `getName()` thì sẽ có thêm `SELECT`. Hãy bật `show-sql` để kiểm chứng.
</details>

## E. Thiết kế nghiệp vụ

**E1.** Vì sao PUT giữ nguyên tên lại từng bị 409? Cách sửa là gì?
<details><summary>Đáp án</summary>

`exists...` tìm thấy **chính phòng đang sửa**. Cách sửa: dùng `existsByCinemaIdAndNameAndIdNot(cinemaId, name, id)` để loại chính nó ra (tham số `excludeRoomId` trong `ensureNameAvailable`).
</details>

**E2.** Đã kiểm tra bằng `exists...` rồi, sao vẫn cần unique constraint trong DB và handler?
<details><summary>Đáp án</summary>

**Race condition**: 2 request cùng lúc đều vượt qua `exists`, rồi cùng insert. Chỉ DB mới chặn được tuyệt đối. Đây là cùng ý tưởng với bài sort whitelist: chặn chủ động ở service, và giữ lưới an toàn ở DB/handler.
</details>

**E3.** Vì sao tách `CreateRoomRequest` và `UpdateRoomRequest`?
<details><summary>Đáp án</summary>

`UpdateRoomRequest` không có `cinemaId`, nên không thể chuyển phòng sang rạp khác. Phòng là một phần cố định của rạp, và có thể đã có suất chiếu. Mỗi DTO chỉ chứa những field được phép thay đổi.
</details>

**E4.** Phòng đã xóa mềm vẫn "giữ chỗ" tên. Vấn đề là gì, và đang xử lý theo hướng nào?
<details><summary>Đáp án</summary>

Phòng đã ngừng hoạt động bị ẩn khỏi GET, nhưng `uq_room_cinema_name` vẫn tính nó. Vì vậy tạo lại cùng tên sẽ ra 409, dù admin không thấy phòng nào như vậy.
Các hướng có thể chọn:
- **A**: message gợi ý kích hoạt lại bằng PUT.
- **B**: partial unique index `WHERE is_active = true`.
- **C**: tự kích hoạt lại phòng cũ.

**Đã chọn A.**
</details>

**E5.** Vì sao `deleteRoom` phải xóa mềm?
<details><summary>Đáp án</summary>

`fk_seat_room` và `fk_showtime_room` đều `ON DELETE RESTRICT`, nên xóa cứng phòng đã có ghế hoặc suất chiếu sẽ lỗi 500. Ngoài ra, lịch sử vé vẫn cần tham chiếu tới phòng.
</details>

## F. Timestamp

**F1.** `Instant now = Instant.now()` trong `createMovie` có cần không? Vì sao dùng một biến thay vì gọi 2 lần?
<details><summary>Đáp án</summary>

Với `Movie` thì **có cần**, vì entity này không có `@PrePersist`. Dùng một biến để `createdAt == updatedAt` **chính xác**, vì 2 lần gọi `now()` sẽ lệch nhau vài µs. `Cinema.onCreate()` và `Room.onCreate()` đang gọi `now()` 2 lần, nên có thể lệch nhau.
**Việc cần làm:** thống nhất bằng `BaseEntity` gắn `@MappedSuperclass`.
</details>

---

## Câu hỏi còn mở

1. 🧪 Vi phạm unique lúc **commit** (khi update có race condition) có bị bọc thành `TransactionSystemException` không, và handler có còn bắt được không? Chưa kiểm chứng.
2. `uq_room_cinema_name` có phân biệt chữ hoa và chữ thường không (`"phòng 01"` so với `"Phòng 01"`)?
3. Phòng hoặc rạp ngừng hoạt động thì các suất chiếu đã mở bán xử lý thế nào? Cần quyết định trước khi làm Showtime.
4. API admin để xem cả phòng đã ngừng hoạt động: để Phase 2.

## Tự đánh giá

| Nhóm | Tự tin (1–5) | Cần làm lại thí nghiệm |
|---|---|---|
| A. Request binding | | |
| B. Status & lỗi | | Câu hỏi mở 1 |
| C. Lambda & Optional | | |
| D. Repository & query | | D4, D5 |
| E. Thiết kế nghiệp vụ | | |
| F. Timestamp | | |
