# Ôn luyện — Phân trang & Cinema CRUD (2026-12-05 → 2026-12-08)

> Cách dùng: đọc câu hỏi, **tự trả lời trước** (nói ra hoặc viết ra), rồi mới mở đáp án.
> Câu có 🧪 thì nên **chạy thử** để kiểm chứng, đừng chỉ đọc.

---

## A. Phân trang với Spring Data

**A1.** Gọi `GET /movies?page=1&size=3`. Bạn nhận được trang thứ mấy, và field `page` trong JSON bằng mấy?
<details><summary>Đáp án</summary>

Trang thứ 2. `page` trong JSON là `1`, vì Spring Data đếm trang **từ 0**. Frontend hiển thị "Trang 1" thì phải cộng/trừ 1.
</details>

**A2.** Tại sao không trả thẳng `Page<T>` ra API mà phải bọc trong `PageResponse`?
<details><summary>Đáp án</summary>

- JSON của `PageImpl` lộ nhiều field nội bộ (`pageable`, `sort`, `empty`...).
- Từ Spring Data 3.3, serialize thẳng `PageImpl` sẽ in warning, vì cấu trúc JSON không được đảm bảo ổn định.
- Lý do chính: **API contract là của mình**, không phụ thuộc vào thư viện.
</details>

**A3.** `page.map(MovieResponse::from)` khác `page.getContent().stream().map(...).toList()` ở chỗ nào?
<details><summary>Đáp án</summary>

`Page.map` trả về `Page<MovieResponse>` và giữ nguyên `totalElements`, `totalPages`, `number`, `size`. Còn `stream().toList()` chỉ trả về một `List`, mất hết thông tin phân trang. Cả hai đều map trong bộ nhớ, không gọi thêm query.
</details>

**A4.** 🧪 `@PageableDefault(sort = "updatedAt")` sẽ sort tăng hay giảm? Muốn phim mới cập nhật lên đầu thì viết thế nào?
<details><summary>Đáp án</summary>

Mặc định là **tăng dần** (`ASC`), nên bản ghi cũ nằm đầu. Muốn mới nhất lên đầu thì viết:
`@PageableDefault(sort = "updatedAt", direction = Sort.Direction.DESC)`
</details>

## B. Hibernate & SQL khi phân trang

**B1.** 🧪 `findByStatusIn(status, pageable)` trả về `Page` sinh ra mấy câu SQL? Vì sao?
<details><summary>Đáp án</summary>

Thường là 2 câu: `select ... limit ? offset ?` để lấy dữ liệu, và `select count(...)` để tính `totalElements`. Spring có thể bỏ câu count khi tự suy ra được tổng, ví dụ trang đầu mà nhận về ít dòng hơn `size`.
Bật `spring.jpa.show-sql=true` để kiểm chứng.
</details>

**B2.** Khi nào dùng `Slice<T>` thay cho `Page<T>`?
<details><summary>Đáp án</summary>

Khi frontend chỉ cần biết còn trang sau hay không (kiểu "Tải thêm", cuộn vô hạn) mà không cần tổng số trang. `Slice` không chạy câu count nên nhanh hơn khi bảng lớn.
</details>

**B3.** Vì sao `offset` lớn lại chậm? Cách khắc phục khi bảng rất lớn là gì?
<details><summary>Đáp án</summary>

DB vẫn phải duyệt qua tất cả các dòng bị bỏ qua. Cách khắc phục là keyset pagination: `where id > :lastId order by id limit ?`.
</details>

**B4.** 🧪 Trong một method `@Transactional`, lấy entity bằng `findById`, set field, rồi **không** gọi `save()`. Dữ liệu có được lưu không?
<details><summary>Đáp án</summary>

Có. Entity đang ở trạng thái **managed**, và khi commit Hibernate thực hiện *dirty checking*, tự sinh câu `UPDATE`. Xem thêm `2026-12-01-movie-crud-lessons.md`, mục 2.
</details>

## C. Xử lý lỗi & Validation

**C1.** `GET /movies?sort=abc` trước đây trả về 500. Exception nào gây ra, và nó nằm ở package nào trong Spring Data 4?
<details><summary>Đáp án</summary>

`PropertyReferenceException`, package `org.springframework.data.core`. Đây là package mới trong Spring Data 4; tài liệu cũ ghi `...data.mapping`.
</details>

**C2.** So sánh 2 cách trả về 400 cho sort sai: (A) bắt `PropertyReferenceException`, (B) whitelist + `BadRequestException`. Vì sao nên giữ cả hai?
<details><summary>Đáp án</summary>

- B chủ động: chặn cả những field có tồn tại nhưng không cho sort (`posterKey`), và không lộ tên entity ra ngoài.
- A là lưới an toàn cho các endpoint sau này lỡ quên validate.
</details>

**C3.** Đoạn sau có bao nhiêu phần tử? Vì sao message lỗi lúc đó lại đánh lừa bạn?
```java
Set.of("id", "title", "releaseDate", "durationMinutes", "createdAt, updatedAt");
```
<details><summary>Đáp án</summary>

5 phần tử, vì `"createdAt, updatedAt"` là **một chuỗi**. `toString()` của Set nối các phần tử bằng `", "`, nên khi in ra trông như có 6 field.
Thêm một điểm: `Set.of` không đảm bảo thứ tự khi duyệt. Vì vậy message dùng `TreeSet` để thứ tự luôn ổn định.
</details>

**C4.** 🧪 `CinemaRequest.city` có `@Size(max = 500)`, trong khi cột DB là `VARCHAR(100)`. Gửi `city` dài 150 ký tự thì nhận về status gì?
<details><summary>Đáp án</summary>

500. Validation cho qua, DB từ chối với `DataIntegrityViolationException`. **Quy tắc:** `@NotBlank`/`@Size` trong DTO phải khớp với ràng buộc của cột trong changelog, để lỗi được bắt ở tầng DTO và trả về 400.
</details>

**C5.** Validate sort ở controller hay ở service? Đánh đổi là gì?
<details><summary>Đáp án</summary>

Whitelist sort là một phần của **API contract**, nên đặt ở controller, và service chỉ chứa logic. Đánh đổi: nếu có client khác gọi thẳng service mà không đi qua controller thì sẽ không được validate. Handler cách A (C2) che chắn phần này.
</details>

## D. Thiết kế code

**D1.** Vì sao `PageableValidator` là `final` và có constructor `private`?
<details><summary>Đáp án</summary>

Class chỉ chứa hàm `static`. `private` constructor ngăn tạo object, còn `final` ngăn kế thừa.
</details>

**D2.** Vì sao chọn xóa mềm (`isActive = false`) cho Cinema thay vì `repository.delete()`?
<details><summary>Đáp án</summary>

Có `fk_room_cinema ... ON DELETE RESTRICT`, nên xóa rạp đã có phòng sẽ lỗi 500. Ngoài ra, dữ liệu lịch sử (suất chiếu, vé) vẫn cần tham chiếu tới rạp.
</details>

**D3.** `Cinema` có `@PrePersist`/`@PreUpdate`. Service có nên set `createdAt`/`updatedAt` nữa không?
<details><summary>Đáp án</summary>

Không. Logic bị trùng, và `@PrePersist` chạy sau nên ghi đè giá trị service đã set. Chỉ nên chọn một nơi quản lý timestamp.
</details>

**D4.** Hai controller cùng `@RequestMapping("/movies")` và cùng có `@GetMapping`. Chuyện gì xảy ra?
<details><summary>Đáp án</summary>

App không khởi động được, Spring báo lỗi *Ambiguous mapping*.
</details>

**D5.** Tên method `findByIdAndIsActiveTrue(Long id)` sinh ra câu SQL gì?
<details><summary>Đáp án</summary>

`select ... from cinema where id = ? and is_active = true`. Đây là *derived query*: Spring Data đọc tên method để tạo query.
</details>

## E. Git workflow

**E1.** Nhánh `feature` đã merge vào `develop`. Bạn có nên tiếp tục code tính năng mới trên nhánh đó không?
<details><summary>Đáp án</summary>

Không. Hãy tạo nhánh mới từ `develop` đã cập nhật. Các thay đổi chưa commit được mang theo khi `git switch -c`.
</details>

**E2.** `develop` chậm hơn `master` 3 commit và không có commit riêng nào. Đồng bộ thế nào mà không sinh merge commit?
<details><summary>Đáp án</summary>

Dùng fast-forward, ví dụ `git fetch . origin/master:develop` rồi `git push origin develop`. Fast-forward chỉ thực hiện được khi `develop` không có commit riêng.
</details>

**E3.** Trên GitHub thì gọi là PR hay MR? Tạo bằng công cụ gì từ terminal?
<details><summary>Đáp án</summary>

Pull Request (MR là tên gọi của GitLab). Tạo bằng `gh pr create`, không cần MCP.
</details>

---

## Tự đánh giá

| Nhóm | Tự tin (1–5) | Cần làm lại thí nghiệm nào |
|---|---|---|
| A. Phân trang | | |
| B. Hibernate/SQL | | B1, B4 |
| C. Lỗi & Validation | | C4 |
| D. Thiết kế | | |
| E. Git | | |
