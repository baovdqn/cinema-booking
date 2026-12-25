# Ôn luyện — Tạo suất chiếu (2026-12-25)

> **Phase:** Phase 1 — Catalog
> **Phạm vi:** `ShowtimeServiceImpl`, `ShowtimeRepository`, `ShowtimeSeatRepository`, `RoomServiceImpl`, `CinemaServiceImpl`, `GlobalExceptionHandler`
> **Cách dùng:** đọc câu hỏi, **tự trả lời trước**, rồi mới mở đáp án. Câu có 🧪 nên tự chạy lại.

---

## A. Ghi hàng loạt

**A1.** 🧪 `saveAll` 150 `ShowtimeSeat` sinh 300 câu SQL. 150 câu thừa từ đâu ra?
<details><summary>Đáp án</summary>

`save()` phải đoán entity là mới hay cũ. `ShowtimeSeat` có id gán sẵn (không phải `@GeneratedValue`), nên Spring Data coi là **đã tồn tại** và gọi `merge()`. `merge()` phải `SELECT` trước để tìm dòng cũ, không thấy mới `INSERT`: 150 + 150 = 300.

`Seat` thì khác: id do DB sinh và đang `null`, nên Spring Data biết là mới và chỉ `INSERT`.
</details>

**A2.** Vì sao `INSERT ... SELECT` nhanh hơn hẳn?
<details><summary>Đáp án</summary>

Dữ liệu ghế đã nằm trong DB. Cách này để DB tự chép, không kéo 150 dòng lên app rồi gửi ngược về. Chỉ còn 1 lượt đi về.
</details>

**A3.** `@Modifying` để làm gì? Cẩn thận điều gì khi dùng?
<details><summary>Đáp án</summary>

Báo cho Spring Data đây là câu ghi, và trả về số dòng bị ảnh hưởng. Câu này ghi thẳng xuống DB, **không qua persistence context**: entity đã load trước đó không tự cập nhật theo.
</details>

**A4.** Vì sao không dùng derived query `deleteByShowtimeId`?
<details><summary>Đáp án</summary>

Nó `SELECT` hết các dòng rồi `DELETE` từng dòng một. `@Query("delete ...")` chỉ tốn một câu.
</details>

## B. Chống trùng giờ

**B1.** Hai khoảng thời gian chồng nhau khi nào?
<details><summary>Đáp án</summary>

`start cũ < end mới` **và** `end cũ > start mới`. Dùng `<` và `>` chứ không phải `<=` và `>=`, nên suất 21:00 ngay sau suất 19:00–21:00 vẫn hợp lệ. Khớp với `[start, end)` của `tstzrange`.
</details>

**B2.** Vì sao không dùng được unique constraint cho trường hợp này?
<details><summary>Đáp án</summary>

Unique chỉ so sánh **bằng nhau**. Suất 19:00 và suất 20:00 có giờ khác nhau nhưng vẫn chồng nhau. `EXCLUDE` cho phép dùng toán tử khác, ở đây là `&&` (chồng nhau).
</details>

**B3.** 🧪 Vì sao handler nhận diện lỗi này bằng `23P01` mà không bằng tên constraint như `uq_room_cinema_name`?
<details><summary>Đáp án</summary>

Hibernate không đọc được tên của exclusion constraint, `getConstraintName()` trả `null`. Dựa vào tên thì client nhận 500. `ShowtimeRepositoryTest` phát hiện điều này; test có mock thì không, vì exception sẽ do mình tự dựng.
</details>

## C. Transaction và khóa

**C1.** Vì sao tạo suất, tắt phòng và tắt rạp đều phải khóa dòng `room`?
<details><summary>Đáp án</summary>

Nếu không: admin A kiểm tra "phòng không còn suất", admin B tạo suất mới, rồi A tắt phòng. Kết quả là phòng đã tắt nhưng còn suất sắp chiếu. Khóa chỉ có tác dụng khi **mọi bên** liên quan cùng xin một khóa.
</details>

**C2.** Tắt rạp phải khóa nhiều phòng. Vì sao có `order by r.id`?
<details><summary>Đáp án</summary>

Để tránh **deadlock**. Nếu hai transaction khóa cùng các phòng theo thứ tự khác nhau, mỗi bên có thể giữ thứ bên kia đang chờ. Luôn khóa theo cùng một thứ tự thì không xảy ra.
</details>

**C3.** Lưu `showtime` xong mà sinh ghế bị lỗi thì sao?
<details><summary>Đáp án</summary>

Cả hai cùng rollback vì nằm trong một `@Transactional`, nên không có suất chiếu thiếu ghế.
</details>

## D. Thời gian

**D1.** Vì sao dùng `Instant`, không dùng `LocalDateTime`?
<details><summary>Đáp án</summary>

`Instant` là một thời điểm xác định, khớp với `TIMESTAMPTZ`. `LocalDateTime` không có múi giờ: "19:00" không cho biết là 19:00 ở đâu. Vì vậy request thiếu múi giờ bị từ chối (400).
</details>

**D2.** Request gửi `19:00+07:00`, response trả `12:00Z`. Có sai không?
<details><summary>Đáp án</summary>

Không, đó là cùng một thời điểm. Chỉ đổi sang `Asia/Ho_Chi_Minh` khi hiển thị cho người đọc, như trong message lỗi 409.
</details>

---

## Tự đánh giá

| Nhóm | Tự tin (1–5) | Cần làm lại thí nghiệm |
|---|---|---|
| A. Ghi hàng loạt | | A1 |
| B. Chống trùng giờ | | B3 |
| C. Transaction và khóa | | |
| D. Thời gian | | |
