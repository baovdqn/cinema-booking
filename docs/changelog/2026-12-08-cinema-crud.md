# Changelog — Cinema CRUD (2026-12-08)

> **Nhánh:** `feat/cinema-crud` → `develop`
> **Commit:** `e702ff4` (code), `640b017` (docs)
> **Trạng thái:** compile OK, **chưa test tay** bằng app thật.

## Added

- **`CinemaController`** (`/cinemas`)
  | Method | Endpoint | Mô tả | Status |
  |---|---|---|---|
  | GET | `/cinemas?page=&size=&sort=` | Danh sách rạp đang hoạt động, phân trang | 200 |
  | GET | `/cinemas/{id}` | Chi tiết rạp đang hoạt động | 200 / 404 |
  | POST | `/cinemas` | Tạo rạp | 201 / 400 |
  | PUT | `/cinemas/{id}` | Cập nhật rạp (kể cả rạp đã ngừng hoạt động) | 200 / 400 / 404 |
  | DELETE | `/cinemas/{id}` | Xóa mềm: `isActive = false` | 204 / 404 |
- **`CinemaService` / `CinemaServiceImpl`**: `@Transactional(readOnly = true)` ở cấp class, `@Transactional` cho các method ghi.
- **`CinemaRequest`**:
  - `name`: `@NotBlank`, `@Size(max = 255)`
  - `city`: `@NotBlank`, `@Size(max = 100)`
  - `address`: `@NotBlank`, `@Size(max = 500)`
  - `isActive`: tùy chọn, mặc định `true`
- **`CinemaResponse`**: `id, name, address, city, isActive, createdAt, updatedAt`.
- **`CinemaRepository`**: thêm `findByIsActiveTrue(Pageable)` và `findByIdAndIsActiveTrue(Long)`.
- **Sort whitelist** cho `/cinemas`: `id, name, city, createdAt, updatedAt`, dùng lại `PageableValidator`. Sort theo field khác trả về 400.
- **Docs**: `docs/knowledge/2026-12-08-cinema-crud-findings.md`.

## Changed

- `MovieController`: chỉ format lại khai báo `SORTABLE_FIELDS`, không đổi logic.

## Behavior notes

- Rạp có `isActive = false` **không xuất hiện** ở `GET /cinemas` và `GET /cinemas/{id}` (404), nhưng vẫn `PUT`/`DELETE` được. Admin có thể mở lại rạp bằng `PUT` với `isActive: true`.
- Dùng xóa mềm vì có `fk_room_cinema ... ON DELETE RESTRICT`. Xóa cứng rạp đã có phòng sẽ lỗi.
- `createdAt` và `updatedAt` do entity tự set qua `@PrePersist`/`@PreUpdate`, service không set.

## Chưa làm / cần quyết định

- Ảnh hưởng của rạp ngừng hoạt động lên Room và Showtime (xem findings, câu 4).
- Tách API admin và API khách (Phase 2).
- Chưa có test tự động.
