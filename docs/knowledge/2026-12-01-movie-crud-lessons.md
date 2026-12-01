# Kiến thức rút ra — Movie CRUD (2026-12-01)

> **Phase:** Phase 1 — Catalog
> **Phạm vi:** `MovieController`, `MovieService`/`MovieServiceImpl`, `MovieRepository`, `MovieRequest`/`UpdateMovieRequest`, `ErrorResponse`, `GlobalExceptionHandler`, `ResourceNotFoundException`
> **Nghiệm thu:** đã chạy app với Postgres thật và gọi thử các trường hợp sau.

| Trường hợp | Kết quả |
|---|---|
| `POST /movies` | 201, `status` mặc định `COMING_SOON` |
| `PUT /movies/{id}` đổi `status` | 200, `status` đổi đúng |
| `GET /movies?status=NOW_SHOWING` | Lọc đúng |
| `DELETE /movies/{id}` | 204, GET lại thấy `status: ENDED` (soft delete) |
| `GET /movies/999999` | 404, format `ErrorResponse` |
| Body sai (`title` rỗng, `durationMinutes: 0`) | 400, lỗi theo từng field bằng tiếng Việt |
| `?status=ABC`, `/movies/abc` | 400, báo rõ tham số sai |
| Swagger `GET /movies` | Có ô nhập `status` |

---

## 1. `@Transactional(readOnly = true)` và lỗi ghi "im lặng"

- Đặt `@Transactional(readOnly = true)` ở cấp class là mặc định tốt cho các method đọc. Method nào **ghi** thì phải gắn thêm `@Transactional`.
- Nếu quên, Hibernate đặt flush mode `MANUAL`: `save()` không sinh `UPDATE`, API vẫn trả 204 nhưng dữ liệu không đổi.
- **Bài học:** lỗi không văng exception là loại nguy hiểm nhất. Cần test kiểu "ghi xong đọc lại".

```java
@Service
@Transactional(readOnly = true)
public class MovieServiceImpl implements MovieService {
    @Override
    @Transactional          // bắt buộc cho method ghi
    public void deleteMovie(Long id) { ... }
}
```

## 2. Dirty checking

- Entity lấy bằng `findById` bên trong transaction là **managed**. Khi commit, Hibernate so sánh với trạng thái ban đầu và tự sinh `UPDATE`.
- Vì vậy gọi `save()` sau khi set field là thừa. Có thể kiểm chứng bằng cách bỏ `save()` và bật `show-sql`.
- Liên quan trực tiếp tới bài N+1 và việc ghi nhiều dòng `showtime_seat` sau này.

## 3. Controller phụ thuộc vào interface

- Inject `MovieService` (interface), không inject `MovieServiceImpl`.
- Lý do: controller không cần biết lớp cài đặt cụ thể, `@Transactional` hoạt động qua proxy của bean, và dễ mock khi viết test.

## 4. Thiết kế REST

- **Path variable dùng để định danh** (`/movies/{id}`), **query param dùng để lọc** (`/movies?status=...`).
- `@GetMapping("/{status}")` và `@GetMapping("/{id}")` có cùng mẫu URL. App vẫn khởi động được, nhưng mọi request đều lỗi *Ambiguous handler methods* và trả 500.
- Mỗi cặp *phương thức + đường dẫn* chỉ nên có **một** method. OpenAPI cũng chỉ cho một operation mỗi cặp, nên Swagger không hiển thị được hai method cùng `GET /movies`.
- **Status code:** 201 khi tạo, 204 khi xóa, 404 khi không tìm thấy, 400 khi dữ liệu sai.
- **PUT và PATCH:**
  - PUT ghi đè toàn bộ: mọi field bắt buộc và đều được gán.
  - PATCH cập nhật một phần: field `null` thì bỏ qua.
  - Đổi annotation mà không đổi hành vi thì chưa phải PATCH.
- **Soft delete:** đổi `status` sang `ENDED` thay vì xóa cứng, vì `showtime` có khóa ngoại trỏ tới `movie`. Ghi rõ hành vi này trong mô tả API.

```java
@GetMapping
public List<MovieResponse> getAllMovies(@RequestParam(required = false) List<MovieStatus> status) {
    return movieService.getAllMovies(status);   // null/rỗng -> findAll, ngược lại -> findByStatusIn
}
```

## 5. Tách DTO và Bean Validation

- Không trả entity ra ngoài: dùng `MovieResponse.from(movie)`.
- `MovieRequest` (tạo mới, `status` không bắt buộc, mặc định `COMING_SOON`) và `UpdateMovieRequest` (cập nhật, `status` bắt buộc) trông giống nhau nhưng quy tắc khác nhau, nên tách riêng là đúng.
- `@Valid` đặt trên `@RequestBody` mới kích hoạt các ràng buộc `@NotBlank`, `@NotNull`, `@Min`.
- **Cẩn thận annotation trùng tên:** `io.swagger.v3.oas.annotations.parameters.RequestBody` không bind body. Phải dùng `org.springframework.web.bind.annotation.RequestBody`.
- Khi sửa code, kiểm tra lại các dòng xung quanh. Khi bỏ `if (status != null)`, dòng `setStatus` bên trong suýt bị xóa theo, khiến PUT bắt buộc gửi `status` nhưng lại bỏ qua giá trị đó.

## 6. Xử lý lỗi tập trung bằng `@RestControllerAdvice`

- Dùng exception riêng (`ResourceNotFoundException`) thay cho `IllegalArgumentException`, để ánh xạ đúng sang 404.
- Một format lỗi thống nhất (`ErrorResponse`) và một hàm `buildErrorResponse` dùng chung.

| Exception | Khi nào | Mã |
|---|---|---|
| `ResourceNotFoundException` | Không tìm thấy tài nguyên | 404 |
| `MethodArgumentNotValidException` | `@Valid` trên body thất bại | 400 + `errors` theo từng field |
| `MethodArgumentTypeMismatchException` | Tham số sai kiểu (`?status=ABC`, `/movies/abc`) | 400 |

- `LinkedHashMap` kết hợp `putIfAbsent`: mỗi field chỉ giữ lỗi đầu tiên, giữ đúng thứ tự.
- `@JsonInclude(JsonInclude.Include.NON_NULL)` trên `ErrorResponse` giúp bỏ `"errors": null` khỏi JSON.

## 7. Spring Data query method

- Spring Data tự sinh `WHERE status IN (...)` từ tên method `List<Movie> findByStatusIn(Collection<MovieStatus> statuses)`.
- Xử lý danh sách `null` hoặc rỗng ở tầng service trước khi gọi repository.

## 8. Quy trình làm việc

- Mỗi lần sửa, chạy thử API thật (Swagger hoặc curl). Code biên dịch được chưa có nghĩa là đúng.
- Sửa xong một lỗi, kiểm tra lại các chỗ bị ảnh hưởng.
- Nên bổ sung integration test cho các ca: ghi xong đọc lại, 404, 400 validation.

---

## Còn để ngỏ / làm tiếp

- [ ] Integration test cho Movie CRUD.
- [ ] Bổ sung `@Schema` cho `MovieRequest` để đồng bộ với `UpdateMovieRequest`.
- [ ] (Tùy chọn) Chuyển `createdAt`/`updatedAt` sang `@PrePersist`/`@PreUpdate` hoặc `@CreationTimestamp`/`@UpdateTimestamp`.
- [ ] Phân trang cho `GET /movies` khi dữ liệu lớn.
- [ ] Phase 1 tiếp theo: tạo `Showtime` kèm sinh sẵn `showtime_seat`, `GET /showtimes?movieId=&date=`, `GET /showtimes/{id}/seats`.
