# Changelog — Bộ UT và IT cho Phase 1 (2026-12-25)

> **Nhánh:** `test/full-coverage` → `develop`
> **Trạng thái:** 116/116 test xanh (81 UT, 35 IT) trên Postgres 17.

## Cách chạy

| Lệnh | Chạy gì | Cần Docker |
|---|---|---|
| `./mvnw test` | UT: các class `*Test` | Không |
| `./mvnw verify` | UT rồi IT: thêm các class `*IT` | Có |

IT tự bật một Postgres 17 riêng bằng Testcontainers, không đụng tới DB dev. Lần đầu cần mạng để tải image.

## Added

- **UT** cho mọi service và controller, `PageableValidator`, `GlobalExceptionHandler`.
- **IT** gọi API qua đủ các tầng tới Postgres: `MovieApiIT`, `CinemaAndRoomApiIT`, `SeatApiIT`, `ShowtimeApiIT`.
- **`ConcurrencyIT`**: 4 tình huống chạy đồng thời, trước đây chỉ kiểm chứng bằng tay.
- Dependency test: `spring-boot-testcontainers`, `testcontainers-postgresql`. Plugin: `maven-failsafe-plugin`.

## Changed

- `ShowtimeRepositoryTest` → `ShowtimeRepositoryIT`, `CinemaBookingApplicationTests` → `CinemaBookingApplicationIT`. `./mvnw test` vì vậy không còn cần Postgres.

## Fixed

- Tên phim hoặc `posterKey` dài hơn 255 ký tự: trước trả **500**, nay trả **400**. `MovieApiIT` phát hiện lỗi này.

## Số đo

- Coverage (JaCoCo, chạy từ dòng lệnh, chưa thêm vào `pom.xml`): 97,5% số dòng, 96,7% số nhánh.
- Bỏ `@Lock` trong `RoomRepository`: 10–11 trên 13 lượt test của `ConcurrencyIT` đỏ (hai lần chạy). Hai test trùng giờ và trùng tên vẫn xanh nhờ constraint trong DB.

## Chưa làm

- Chưa có CI, nên test chỉ chạy khi bạn tự chạy.
- Redis chưa có IT vì app chưa dùng tới (Phase 4).

Chi tiết kiến thức: `docs/knowledge/2026-12-25-test-suite-review.md`.
