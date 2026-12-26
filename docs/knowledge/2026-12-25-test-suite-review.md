# Ôn luyện — Unit test và integration test (2026-12-25)

> **Phase:** Phase 1 — Catalog
> **Phạm vi:** `src/test/java`, `pom.xml`
> **Cách dùng:** đọc câu hỏi, **tự trả lời trước**, rồi mới mở đáp án. Câu có 🧪 nên tự chạy lại.

---

## A. Chọn loại test

**A1.** Dự án có 4 loại test. Mỗi loại kiểm tra gì?
<details><summary>Đáp án</summary>

| Loại | Ví dụ | Kiểm tra |
|---|---|---|
| Mockito | `RoomServiceImplTest` | Logic nghiệp vụ, chạy trong vài mili giây |
| `@WebMvcTest` | `RoomControllerTest` | URL, JSON, validation, mã lỗi |
| `@DataJpaTest` | `ShowtimeRepositoryIT` | Câu query và constraint |
| `@SpringBootTest` | `ShowtimeApiIT` | Các tầng ghép lại có chạy đúng không |
</details>

**A2.** 🧪 Tên phim dài 256 ký tự làm API trả 500. Vì sao UT của service không thể phát hiện?
<details><summary>Đáp án</summary>

Repository là mock nên nhận chuỗi dài bao nhiêu cũng được. Giới hạn `VARCHAR(255)` chỉ tồn tại trong Postgres. Đó là lý do cần IT.
</details>

**A3.** Vậy sao không viết toàn IT?
<details><summary>Đáp án</summary>

IT chậm hơn, cần Docker, và khi đỏ thì khó biết sai ở tầng nào. Dùng UT cho nhiều nhánh logic, IT cho những chỗ chỉ DB thật mới trả lời được.
</details>

## B. Testcontainers và Maven

**B1.** Testcontainers hơn gì so với dùng DB trong `docker compose`?
<details><summary>Đáp án</summary>

Mỗi lần chạy có một DB sạch, đúng phiên bản, tự bật và tự tắt. Không xóa nhầm dữ liệu dev, và máy khác chỉ cần có Docker.
</details>

**B2.** `@ServiceConnection` làm gì?
<details><summary>Đáp án</summary>

Lấy địa chỉ, username và password của container để cấu hình datasource, thay cho giá trị trong `application.yaml`. Cổng của container là ngẫu nhiên nên không ghi cứng được.
</details>

**B3.** Vì sao tách `*Test` và `*IT`?
<details><summary>Đáp án</summary>

Surefire chạy `*Test` ở phase `test`, Failsafe chạy `*IT` ở phase `integration-test`. Nhờ vậy `./mvnw test` chạy nhanh và không cần Docker, dùng liên tục lúc code; `./mvnw verify` chạy đủ trước khi mở PR.
</details>

## C. Test đồng thời

**C1.** Vì sao `IntegrationTest` không dùng `@Transactional` để tự rollback?
<details><summary>Đáp án</summary>

Hai lý do. Transaction của test không lan sang các thread khác, nên những request chạy song song không thấy dữ liệu chưa commit. Ngoài ra, request sẽ dùng chung transaction với test, nên không kiểm tra được việc service tự commit hay rollback. Vì vậy test xóa bảng trước mỗi lần chạy.
</details>

**C2.** `CountDownLatch` trong `runTogether` để làm gì?
<details><summary>Đáp án</summary>

Giữ mọi thread ở vạch xuất phát rồi thả cùng lúc. Không có nó, request đầu có thể xong trước khi request cuối bắt đầu, và test xanh dù code sai.
</details>

**C3.** 🧪 Làm sao biết một test đồng thời thật sự có tác dụng?
<details><summary>Đáp án</summary>

Cố ý phá code rồi xem test có đỏ không. Xóa hai dòng `@Lock` trong `RoomRepository`, chạy `./mvnw verify -Dit.test=ConcurrencyIT`, xem test nào đỏ, rồi khôi phục lại.
</details>

**C4.** Coverage 97% có nghĩa là hết lỗi chưa?
<details><summary>Đáp án</summary>

Chưa. Coverage chỉ cho biết dòng code **đã chạy**, không cho biết kết quả đã được kiểm tra đúng. Lỗi tên phim 256 ký tự nằm ở chỗ **thiếu** code, nên coverage không thể chỉ ra.
</details>

---

## Tự đánh giá

| Nhóm | Tự tin (1–5) | Cần làm lại thí nghiệm |
|---|---|---|
| A. Chọn loại test | | A2 |
| B. Testcontainers và Maven | | |
| C. Test đồng thời | | C3 |
