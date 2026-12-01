-- =============================================================================
-- Seed dữ liệu mẫu cho bảng movie
-- -----------------------------------------------------------------------------
-- - Chạy được nhiều lần (idempotent): phim nào đã có (trùng title + release_date)
--   thì bỏ qua, không chèn trùng.
-- - KHÔNG nằm trong Liquibase changelog: dữ liệu seed không chạy cùng migration
--   thường (xem docs/cinema-booking-progress.md). Chạy tay bằng
--   scripts/seed/seed-movies.sh hoặc psql -f.
-- - status được gán theo mốc ~12/2026: phim cũ = ENDED, đang chiếu = NOW_SHOWING,
--   chưa ra = COMING_SOON. Thời lượng/ngày chiếu của phim
--   2026-2027 là ước lượng, chỉ dùng làm dữ liệu test.
-- - poster_key là S3 object key giả định, chưa có file thật.
-- =============================================================================

BEGIN;

WITH seed (title, duration_minutes, release_date, poster_key, status) AS (
    VALUES
    -- ---------------------------------------------------------------- ENDED
    ('Inception',                                   148, DATE '2010-07-16', 'posters/2010/inception.jpg',                     'ENDED'),
    ('Interstellar',                                169, DATE '2014-11-07', 'posters/2014/interstellar.jpg',                  'ENDED'),
    ('Parasite',                                    132, DATE '2019-05-30', 'posters/2019/parasite.jpg',                      'ENDED'),
    ('Avengers: Endgame',                           181, DATE '2019-04-26', 'posters/2019/avengers-endgame.jpg',              'ENDED'),
    ('Spider-Man: No Way Home',                     148, DATE '2021-12-17', 'posters/2021/spider-man-no-way-home.jpg',        'ENDED'),
    ('Top Gun: Maverick',                           130, DATE '2022-05-27', 'posters/2022/top-gun-maverick.jpg',              'ENDED'),
    ('Avatar: The Way of Water',                    192, DATE '2022-12-16', 'posters/2022/avatar-the-way-of-water.jpg',       'ENDED'),
    ('Oppenheimer',                                 180, DATE '2023-07-21', 'posters/2023/oppenheimer.jpg',                   'ENDED'),
    ('Barbie',                                      114, DATE '2023-07-21', 'posters/2023/barbie.jpg',                        'ENDED'),
    ('Mai',                                         131, DATE '2024-02-10', 'posters/2024/mai.jpg',                           'ENDED'),
    ('Dune: Part Two',                              166, DATE '2024-03-01', 'posters/2024/dune-part-two.jpg',                 'ENDED'),
    ('Inside Out 2',                                 96, DATE '2024-06-14', 'posters/2024/inside-out-2.jpg',                  'ENDED'),
    ('Deadpool & Wolverine',                        128, DATE '2024-07-26', 'posters/2024/deadpool-and-wolverine.jpg',        'ENDED'),
    ('Wicked',                                      160, DATE '2024-11-22', 'posters/2024/wicked.jpg',                        'ENDED'),
    ('Moana 2',                                     100, DATE '2024-11-27', 'posters/2024/moana-2.jpg',                       'ENDED'),
    ('Nhà Gia Tiên',                                117, DATE '2025-01-29', 'posters/2025/nha-gia-tien.jpg',                  'ENDED'),
    ('Địa Đạo: Mặt Trời Trong Bóng Tối',            128, DATE '2025-04-04', 'posters/2025/dia-dao.jpg',                       'ENDED'),
    ('Lật Mặt 8: Vòng Tay Nắng',                    133, DATE '2025-04-30', 'posters/2025/lat-mat-8.jpg',                     'ENDED'),
    ('Mission: Impossible - The Final Reckoning',   169, DATE '2025-05-23', 'posters/2025/mission-impossible-final-reckoning.jpg', 'ENDED'),
    ('How to Train Your Dragon',                    125, DATE '2025-06-13', 'posters/2025/how-to-train-your-dragon.jpg',      'ENDED'),
    ('F1',                                          155, DATE '2025-06-27', 'posters/2025/f1.jpg',                            'ENDED'),
    ('Jurassic World Rebirth',                      133, DATE '2025-07-02', 'posters/2025/jurassic-world-rebirth.jpg',        'ENDED'),
    ('Superman',                                    129, DATE '2025-07-11', 'posters/2025/superman.jpg',                      'ENDED'),
    ('The Fantastic Four: First Steps',             115, DATE '2025-07-25', 'posters/2025/the-fantastic-four-first-steps.jpg','ENDED'),
    ('Mưa Đỏ',                                      124, DATE '2025-08-22', 'posters/2025/mua-do.jpg',                        'ENDED'),
    ('Tử Chiến Trên Không',                         118, DATE '2025-09-19', 'posters/2025/tu-chien-tren-khong.jpg',           'ENDED'),
    ('Zootopia 2',                                  108, DATE '2025-11-26', 'posters/2025/zootopia-2.jpg',                    'ENDED'),
    ('Wicked: For Good',                            137, DATE '2025-11-21', 'posters/2025/wicked-for-good.jpg',               'ENDED'),
    ('Avatar: Fire and Ash',                        197, DATE '2025-12-19', 'posters/2025/avatar-fire-and-ash.jpg',           'ENDED'),
    ('Project Hail Mary',                           156, DATE '2026-03-20', 'posters/2026/project-hail-mary.jpg',             'ENDED'),
    ('Hoppers',                                     105, DATE '2026-03-06', 'posters/2026/hoppers.jpg',                       'ENDED'),
    ('The Super Mario Galaxy Movie',                 98, DATE '2026-04-03', 'posters/2026/the-super-mario-galaxy-movie.jpg',  'ENDED'),
    ('The Devil Wears Prada 2',                     120, DATE '2026-05-01', 'posters/2026/the-devil-wears-prada-2.jpg',       'ENDED'),
    ('The Mandalorian and Grogu',                   132, DATE '2026-05-22', 'posters/2026/the-mandalorian-and-grogu.jpg',     'ENDED'),
    ('Toy Story 5',                                 100, DATE '2026-06-19', 'posters/2026/toy-story-5.jpg',                   'ENDED'),
    ('The Odyssey',                                 165, DATE '2026-07-17', 'posters/2026/the-odyssey.jpg',                   'ENDED'),
    ('Spider-Man: Brand New Day',                   140, DATE '2026-07-31', 'posters/2026/spider-man-brand-new-day.jpg',      'ENDED'),

    -- ---------------------------------------------------------- NOW_SHOWING
    ('Street Fighter',                              115, DATE '2026-10-16', 'posters/2026/street-fighter.jpg',                'NOW_SHOWING'),
    ('The Cat in the Hat',                           95, DATE '2026-11-06', 'posters/2026/the-cat-in-the-hat.jpg',            'NOW_SHOWING'),
    ('The Hunger Games: Sunrise on the Reaping',    150, DATE '2026-11-20', 'posters/2026/hunger-games-sunrise-on-the-reaping.jpg', 'NOW_SHOWING'),
    ('Narnia',                                      130, DATE '2026-11-26', 'posters/2026/narnia.jpg',                        'NOW_SHOWING'),

    -- ---------------------------------------------------------- COMING_SOON
    ('Jumanji 3',                                   120, DATE '2026-12-11', 'posters/2026/jumanji-3.jpg',                     'COMING_SOON'),
    ('Avengers: Doomsday',                          165, DATE '2026-12-18', 'posters/2026/avengers-doomsday.jpg',             'COMING_SOON'),
    ('Dune: Part Three',                            160, DATE '2026-12-18', 'posters/2026/dune-part-three.jpg',               'COMING_SOON'),
    ('Shrek 5',                                     100, DATE '2027-06-30', 'posters/2027/shrek-5.jpg',                       'COMING_SOON'),
    ('The Batman Part II',                          170, DATE '2027-10-01', 'posters/2027/the-batman-part-ii.jpg',            'COMING_SOON'),
    ('Avengers: Secret Wars',                       170, DATE '2027-12-17', 'posters/2027/avengers-secret-wars.jpg',          'COMING_SOON')
)
INSERT INTO movie (title, duration_minutes, release_date, poster_key, status)
SELECT s.title, s.duration_minutes, s.release_date, s.poster_key, s.status
FROM seed s
WHERE NOT EXISTS (
    SELECT 1 FROM movie m
    WHERE LOWER(m.title) = LOWER(s.title)
      AND m.release_date = s.release_date
);

COMMIT;

-- Tóm tắt sau khi seed
SELECT status, COUNT(*) AS total
FROM movie
GROUP BY status
ORDER BY status;
