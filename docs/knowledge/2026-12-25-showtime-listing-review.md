# Ôn luyện — Lịch chiếu và sơ đồ ghế (2026-12-25)

> **Phase:** Phase 1 — Catalog
> **Phạm vi:** `ShowtimeRepository.findSchedule`, `ShowtimeSeatRepository.findSeatMap`, `ShowtimeServiceImpl`, `TimeConfig`
> **Cách dùng:** đọc câu hỏi, **tự trả lời trước**, rồi mới mở đáp án. Câu có 🧪 nên tự chạy lại.

---

## A. N+1

**A1.** 🧪 Lấy 100 suất chiếu rồi đọc `showtime.getRoom().getCinema().getName()`. Vì sao thành 151 câu SQL?
<details><summary>Đáp án</summary>

`room` và `cinema` là `LAZY`, nên câu đầu chỉ lấy `showtime`. Mỗi lần đọc phòng chưa có trong persistence context là thêm một `SELECT`: 100 phòng khác nhau → 100 câu, 50 rạp khác nhau → 50 câu. Rạp thứ hai trở đi của cùng một id thì lấy từ persistence context, không tốn câu nào.
</details>

**A2.** Đổi `LAZY` thành `EAGER` có hết N+1 không?
<details><summary>Đáp án</summary>

Không. Với JPQL, Hibernate chạy đúng câu bạn viết, rồi mới lấy các quan hệ `EAGER` bằng câu riêng. Vẫn là N+1, và còn tệ hơn: mọi truy vấn khác cũng bị kéo theo dữ liệu không cần.
</details>

**A3.** Khi nào dùng `JOIN FETCH`, khi nào dùng DTO projection?
<details><summary>Đáp án</summary>

- Cần **sửa** entity: `JOIN FETCH` hoặc entity graph, vì phải có entity để Hibernate theo dõi thay đổi.
- Chỉ **đọc để hiển thị**: DTO projection. Chỉ lấy đúng cột cần, không tạo entity nên nhanh hơn.
</details>

**A4.** Làm sao để N+1 không lặng lẽ quay lại?
<details><summary>Đáp án</summary>

Viết test đếm số câu SQL bằng `Statistics.getPrepareStatementCount()` của Hibernate. Xem `ShowtimeRepositoryTest.findSchedule_usesTwoStatements_regardlessOfRowCount`.
</details>

## B. Ngày và múi giờ

**B1.** Khách chọn ngày 01/05. Phải tìm trong khoảng nào (UTC)?
<details><summary>Đáp án</summary>

`[30/04 17:00Z, 01/05 17:00Z)`, vì nửa đêm ở Việt Nam là 17:00 UTC hôm trước. Nếu cắt ngày theo UTC thì suất 06:00 sáng 01/05 (23:00Z ngày 30/04) bị xếp nhầm sang ngày 30/04.
</details>

**B2.** 🧪 Vì sao không viết `WHERE DATE(start_time) = '2027-05-01'`?
<details><summary>Đáp án</summary>

Index lưu `start_time`, không lưu `DATE(start_time)`. Chạy `EXPLAIN` sẽ thấy điều kiện ngày nằm ở `Filter` chứ không ở `Index Cond`: Postgres phải đọc mọi suất của phim rồi mới loại. Ngoài ra kết quả của `DATE()` phụ thuộc múi giờ của phiên kết nối.
</details>

**B3.** Vì sao inject `Clock` thay vì gọi `Instant.now()`?
<details><summary>Đáp án</summary>

Để test cố định được thời gian. Ví dụ test "20:00 UTC đã là ngày hôm sau ở Việt Nam" chỉ viết được khi đặt được đồng hồ.
</details>

## C. Phân trang và API

**C1.** Vì sao phải thêm `id` vào `ORDER BY start_time`?
<details><summary>Đáp án</summary>

Nhiều rạp chiếu cùng giờ. Khi `start_time` bằng nhau, Postgres không hứa thứ tự nào, nên một suất có thể xuất hiện ở cả hai trang còn suất khác biến mất. `id` là duy nhất nên thứ tự luôn cố định.
</details>

**C2.** Sơ đồ ghế rỗng thì vì sao phải kiểm tra thêm suất có tồn tại không?
<details><summary>Đáp án</summary>

Câu join không phân biệt được "suất không tồn tại" với "suất không có ghế". Chỉ kiểm tra khi rỗng, nên trường hợp bình thường vẫn chỉ tốn 1 câu SQL.
</details>

---

## Tự đánh giá

| Nhóm | Tự tin (1–5) | Cần làm lại thí nghiệm |
|---|---|---|
| A. N+1 | | A1 |
| B. Ngày và múi giờ | | B2 |
| C. Phân trang và API | | |
