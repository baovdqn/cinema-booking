
Roadmap học code & design pattern (1 giờ mỗi ngày)
Lộ trình học song song với cinema-booking-roadmap.md. Roadmap kia nói làm gì, file này nói học gì để làm cho đúng. Mỗi buổi 1 giờ. Mỗi tuần 6 buổi học, 1 buổi nghỉ hoặc ôn tập. Tick [x] khi xong. Kẹt một buổi thì cứ học lại hôm sau, không cần đuổi theo lịch.

Nguyên tắc
Học cái gì thì gắn vào dự án cái đó. Mỗi pattern phải trả lời được: nó nằm ở đâu trong cinema-booking, và nếu không dùng nó thì sẽ vướng gì?
Học trước phase một tuần. Tuần học của một phase nên đi trước hoặc trùng với tuần code phase đó, đừng để chậm hơn.
Pattern là công cụ, không phải mục tiêu. Nếu một if đơn giản là đủ thì không cần Strategy. Mỗi khi dùng pattern, hãy viết một dòng giải thích vì sao.
Đọc code của Spring. Rất nhiều pattern kinh điển có sẵn trong Spring (Proxy, Template Method, Chain of Responsibility...). Hãy mở source bằng IDE (Ctrl+Click) mà xem.
Học bằng cách tự viết bằng tay. Gõ lại ví dụ, đừng copy-paste. Với dân FE, mỗi khái niệm mới hãy so với một thứ tương đương bên React/TS (ví dụ DI ↔ Context/Provider, Filter chain ↔ middleware, Observer ↔ event emitter).
Cấu trúc một buổi 1 giờ
Thời lượng	Việc	Ghi chú
5 phút	Ôn lại	Đọc lại ghi chú buổi trước, tự trả lời 2-3 câu hỏi mà không nhìn
20 phút	Học khái niệm	Đọc tài liệu hoặc xem video, chỉ về một chủ đề
25 phút	Thực hành	Bài tập nhỏ (kata) hoặc áp dụng vào code của dự án
10 phút	Ghi chép	Viết vào docs/study-notes/YYYY-MM-DD.md theo mẫu bên dưới
Mẫu ghi chép

# YYYY-MM-DD — <chủ đề>

## Ý chính (tối đa 5 gạch đầu dòng)
## Trong cinema-booking nó nằm ở đâu
## Code mình viết hôm nay (link file / commit)
## Câu hỏi còn thắc mắc
## 3 câu hỏi để tự ôn vào buổi sau
Ngày thứ 7 của tuần (buổi ôn tập, tùy chọn): đọc lại 6 file ghi chú, rồi viết một đoạn ngắn tự giải thích các chủ đề trong tuần mà không nhìn tài liệu. Chỗ nào không viết ra được thì chuyển sang tuần sau học lại.

Tổng quan
Tuần	Chủ đề	Song song với phase
MVP1		
1	Java hiện đại và Spring IoC	Phase 1
2	Kiến trúc phân tầng, DTO, xử lý lỗi	Phase 1
3	JPA/Hibernate: những pattern nằm bên dưới	Phase 1
4	Testing và test double	Phase 1
5	Spring Security và các pattern trong nó	Phase 2
6	SQL, truy vấn, phân trang	Phase 3
7	Concurrency, lock, Redis	Phase 4a-b
8	Tích hợp bên ngoài: Adapter, Idempotency, Retry	Phase 4c
9	State machine, event, scheduling	Phase 4d-e
10	Cache và SOLID	Phase 5
11	Kiến trúc: modular monolith, hexagonal	Phase 5
12	Refactoring, tổng kết MVP1	Phase 5
MVP2		
13-14	Hệ phân tán: stateless, distributed lock, routing	Phase 6-7
15-16	Rate limit, pub/sub, messaging	Phase 8-9
17-18	Pattern cho microservice và resilience	Phase 10
19-20	Saga, CQRS, tổng kết	Phase 11
MVP1
Tuần 1: Java hiện đại và Spring IoC
Mục tiêu: đọc hiểu mọi dòng trong CinemaBookingApplication, MovieController, MovieRepository, và biết Spring tạo chúng ra như thế nào.

 Buổi 1 — record, Optional, null. Viết MovieResponse bằng record. Vì sao findById trả Optional? Dùng orElseThrow thay cho .get().
 Buổi 2 — Stream API. map, filter, collect, groupingBy. Bài tập: nhóm danh sách Seat theo seatRow thành Map<String, List<Seat>> (chính là dữ liệu để vẽ sơ đồ ghế).
 Buổi 3 — Interface, abstract class, generics. Đọc JpaRepository<Movie, Long>: T và ID là gì, vì sao chỉ khai báo interface mà vẫn chạy được?
 Buổi 4 — Pattern: Dependency Injection và IoC. Constructor injection (@RequiredArgsConstructor sinh ra code gì?) so với field injection. Vì sao constructor injection dễ test hơn?
 Buổi 5 — Pattern: Singleton và Factory trong Spring. Bean scope singleton của Spring khác Singleton của GoF ở đâu? @Bean method là một factory method. Vì sao bean singleton không được giữ state theo request?
 Buổi 6 — Thực hành. Tạo MovieService nằm giữa controller và repository. Tự giải thích vì sao cần tầng này dù hiện tại nó chỉ gọi lại repository.
Tự kiểm tra: giải thích được cho một người chưa biết Spring nghe: "Spring tìm thấy MovieRepository như thế nào và đưa nó vào MovieController ra sao?"

Tuần 2: Kiến trúc phân tầng, DTO, xử lý lỗi
Mục tiêu: chuẩn bị cho việc tách DTO và @RestControllerAdvice trong Phase 1.

 Buổi 1 — Layered architecture. Controller → Service → Repository: mỗi tầng được phép biết những gì? @Transactional nên đặt ở tầng nào và vì sao?
 Buổi 2 — Pattern: DTO và Mapper. Vì sao không trả entity ra ngoài (lộ cấu trúc DB, lỗi lazy loading khi serialize, vòng lặp Cinema ↔ Room)? Viết mapper bằng tay, sau đó tìm hiểu MapStruct (chỉ đọc, chưa cần dùng).
 Buổi 3 — Pattern: Builder. @Builder của Lombok. Khi nào nên dùng Builder, khi nào constructor là đủ? Nhận xét: record + factory method tĩnh (MovieResponse.from(movie)).
 Buổi 4 — Bean Validation. @NotBlank, @Positive, @Future, @Valid. Viết một custom validator: startTime của suất chiếu phải ở tương lai.
 Buổi 5 — Xử lý lỗi tập trung. Checked và unchecked exception. Tạo NotFoundException, BusinessException. Viết @RestControllerAdvice trả về ProblemDetail (RFC 9457).
 Buổi 6 — Thực hành. Chuyển GET /movies sang trả DTO và thêm GET /movies/{id} trả 404 có body chuẩn.
Tự kiểm tra: phân biệt được lỗi 400, 404, 409, 422 và biết exception nào trong dự án sẽ map sang mã nào.

Tuần 3: JPA/Hibernate — những pattern nằm bên dưới
Mục tiêu: hiểu vì sao JPA "tự làm" được nhiều thứ, và lúc nào nó sẽ cắn lại mình.

 Buổi 1 — Pattern: Repository và Data Mapper. Spring Data repository là cài đặt của pattern nào? Phân biệt với Active Record (kiểu Rails/Laravel).
 Buổi 2 — Pattern: Unit of Work và Identity Map. Persistence context, dirty checking: sửa field của entity mà không gọi save() thì DB vẫn được cập nhật, vì sao?
 Buổi 3 — Pattern: Proxy. FetchType.LAZY trả về một proxy. @Transactional cũng là proxy (AOP). Thử gọi một method @Transactional từ chính trong class đó (self-invocation) rồi quan sát transaction không được mở.
 Buổi 4 — N+1. Bật log SQL, cố tình gây N+1 với Room → Cinema. Sửa bằng JOIN FETCH và @EntityGraph. Đếm số câu SQL trước và sau.
 Buổi 5 — Ghi hàng loạt và Pattern: Template Method. Sinh khoảng 150 dòng showtime_seat khi tạo suất chiếu: so sánh saveAll với hibernate.jdbc.batch_size và JdbcTemplate.batchUpdate. JdbcTemplate là ví dụ kinh điển của Template Method. Lưu ý: GenerationType.IDENTITY làm Hibernate tắt batch insert cho bảng đó.
 Buổi 6 — Thực hành. Viết ShowtimeService.create(): kiểm tra phòng, lưu Showtime, sinh showtime_seat, tất cả nằm trong một transaction. Bắt lỗi exclusion constraint (trùng giờ) rồi trả 409.
Tự kiểm tra: giải thích được LazyInitializationException xảy ra khi nào, và vì sao spring.jpa.open-in-view nên tắt.

Tuần 4: Testing và test double
Mục tiêu: viết được test cho service chính của Phase 1.

 Buổi 1 — Test pyramid. Unit, slice (@DataJpaTest, @WebMvcTest), integration (@SpringBootTest). Mỗi loại chậm hay nhanh, kiểm tra được gì?
 Buổi 2 — JUnit 5 và AssertJ. Cấu trúc Arrange-Act-Assert, @ParameterizedTest. Bài tập: test logic tính end_time = start_time + duration.
 Buổi 3 — Pattern: Test Double. Dummy, Stub, Fake, Mock, Spy. Dùng Mockito để mock repository khi test ShowtimeService.
 Buổi 4 — Testcontainers. Chạy Postgres thật trong test. Vì sao H2 không dùng được ở dự án này (exclusion constraint, btree_gist, TIMESTAMPTZ)?
 Buổi 5 — Pattern: Test Data Builder / Object Mother. Viết TestData.aMovie().withStatus(NOW_SHOWING).build() để test dễ đọc.
 Buổi 6 — Thực hành. Test repository: chèn hai suất trùng giờ cùng phòng thì bị DB từ chối. Test controller bằng MockMvc.
Tự kiểm tra: biết nên mock cái gì và không nên mock cái gì (đừng mock thứ mình không sở hữu, như DB).

Tuần 5: Spring Security và các pattern trong nó
 Buổi 1 — Pattern: Chain of Responsibility. SecurityFilterChain: mỗi filter xử lý xong rồi chuyển cho filter sau. So với middleware Express/Next.js.
 Buổi 2 — Pattern: Strategy. PasswordEncoder (BCrypt, Argon2), AuthenticationProvider: cùng một interface, thay được cách cài đặt. Vì sao BCrypt cố tình chậm?
 Buổi 3 — JWT. Cấu trúc header.payload.signature, exp, ký HMAC hay RSA. Vì sao không bỏ thông tin nhạy cảm vào payload?
 Buổi 4 — SecurityContext và ThreadLocal. Thông tin user đi theo request bằng cách nào? Chuyện gì xảy ra khi chuyển sang thread khác (@Async)?
 Buổi 5 — Phân quyền. hasRole, @PreAuthorize (lại là Proxy/AOP). 401 khác 403 ở đâu?
 Buổi 6 — Thực hành. Viết JwtAuthenticationFilter và test: không có token thì 401, khách gọi API admin thì 403.
Tuần 6: SQL, truy vấn, phân trang
 Buổi 1 — Đọc EXPLAIN ANALYZE. Seq scan, index scan, bitmap scan, cost và actual time.
 Buổi 2 — Index. Composite index và thứ tự cột (vì sao idx_showtime_movie_time là (movie_id, start_time) chứ không phải ngược lại?). Partial index, covering index (INCLUDE).
 Buổi 3 — Pattern: Projection / Read Model. Truy vấn sơ đồ ghế chỉ cần vài cột: dùng interface projection hoặc DTO projection (select new ...) thay vì load cả entity.
 Buổi 4 — Phân trang. Offset (Pageable) với keyset (seek) pagination. Đo trên bảng lớn: OFFSET 100000 chậm đến đâu?
 Buổi 5 — Pattern: Specification / Query Object. Lọc suất chiếu theo phim, rạp, ngày với tham số không bắt buộc. So sánh Specification, Criteria API và JPQL viết tay.
 Buổi 6 — Thực hành. Viết GET /showtimes?movieId&cinemaId&date có phân trang, ghi EXPLAIN vào bảng số đo của Phase 3.
Tuần 7: Concurrency, lock, Redis
Phần cốt lõi của dự án, học kỹ.

 Buổi 1 — Race condition. Check-then-act, lost update. Viết một đoạn Java có 2 thread cùng "mua" 1 ghế rồi quan sát bán trùng.
 Buổi 2 — Java concurrency cơ bản. ExecutorService, CountDownLatch, CompletableFuture. Đây là công cụ để viết test "500 request tranh 10 ghế".
 Buổi 3 — Pessimistic lock và optimistic lock. SELECT ... FOR UPDATE, @Version, isolation level (Read Committed, Repeatable Read, Serializable).
 Buổi 4 — Redis. Kiểu dữ liệu, TTL, vì sao một lệnh Redis là atomic. Lua script: all-or-nothing cho 4 ghế.
 Buổi 5 — Pattern: Strategy cho giữ ghế. Thiết kế interface SeatHoldStrategy với 2 cài đặt: RedisSeatHold và PostgresSeatHold. Nhờ đó so sánh được 2 phương án mà roadmap yêu cầu mà không phải viết lại luồng đặt vé.
 Buổi 6 — Thực hành. Viết test tranh chấp bằng ExecutorService + CountDownLatch, chạy cho cả 2 strategy.
Tự kiểm tra: vẽ được timeline 2 request giữ cùng một ghế, chỉ ra chỗ nào có thể xen kẽ, và chỗ nào Lua/lock chặn lại.

Tuần 8: Tích hợp bên ngoài — Adapter, Idempotency, Retry
 Buổi 1 — Pattern: Adapter / Port. Tạo interface PaymentGateway (port) và FakePaymentGateway (adapter). Sau này đổi sang cổng thật chỉ cần thêm adapter mới.
 Buổi 2 — Pattern: Idempotency Key. Lưu key ở đâu, khóa theo key thế nào, trả lại response cũ ra sao. So với cách FE chống double-submit.
 Buổi 3 — Timeout, retry, backoff, jitter. Khi nào retry an toàn (chỉ khi thao tác idempotent)? Mất response thì xử lý thế nào?
 Buổi 4 — Pattern: Facade. BookingFacade điều phối: kiểm tra hold → charge → ghi SOLD → xóa hold. Controller chỉ gọi một method.
 Buổi 5 — Pattern: Compensating action. Charge thành công nhưng ghi SOLD thất bại thì phải void. Đây là tiền đề của Saga ở MVP2.
 Buổi 6 — Thực hành. Viết 05-failure-modes.md cho luồng thanh toán trước, sau đó mới code.
Tuần 9: State machine, event, scheduling
 Buổi 1 — Pattern: State. Booking HELD → PAID → ..., HELD → EXPIRED, HELD → CANCELLED. So sánh State pattern của GoF (mỗi state một class) với enum + bảng chuyển trạng thái. Với dự án này cách nào đủ dùng?
 Buổi 2 — Compare-and-set bằng SQL. UPDATE booking SET status='PAID' WHERE id=? AND status='HELD', kiểm tra số dòng bị ảnh hưởng. Vì sao cách này an toàn hơn "đọc rồi ghi"?
 Buổi 3 — Pattern: Observer. ApplicationEventPublisher, @EventListener, @TransactionalEventListener(AFTER_COMMIT). Thanh toán xong phát BookingConfirmed, listener sinh vé.
 Buổi 4 — @Scheduled. Job chuyển booking quá hạn sang EXPIRED. Lazy expiration khi người dùng quay lại. Ghi nhớ: 3 instance sẽ chạy job 3 lần (học tiếp ở tuần 13).
 Buổi 5 — Pattern: Factory. TicketFactory sinh vé và mã QR cho từng ghế. Khi nào factory đáng giá hơn new?
 Buổi 6 — Thực hành. Test: hold hết hạn đúng lúc đang thanh toán. Xác định trạng thái nào thắng và vì sao.
Tuần 10: Cache và SOLID
 Buổi 1 — Pattern: Cache-aside. Đọc cache, miss thì đọc DB rồi ghi cache. So với read-through và write-through.
 Buổi 2 — Pattern: Decorator và Proxy cho cache. @Cacheable (proxy) so với tự viết CachingMovieService bọc MovieService (decorator). Ưu và nhược của mỗi cách.
 Buổi 3 — Các vấn đề của cache. Invalidation, TTL, stampede (khóa hoặc làm mới sớm), penetration (cache cả kết quả rỗng).
 Buổi 4 — SOLID (S, O, L). Tìm trong code của mình một class đang làm quá nhiều việc. SeatHoldStrategy của tuần 7 chính là ví dụ cho O.
 Buổi 5 — SOLID (I, D). Port PaymentGateway là ví dụ cho D. Interface nào trong dự án đang quá to?
 Buổi 6 — Thực hành. Cache danh sách phim, đo trước và sau bằng k6.
Tuần 11: Kiến trúc — modular monolith, hexagonal
 Buổi 1 — Package by layer và package by feature. Hiện tại code đang chia theo tầng (controller/, entity/, repository/). Thử phác thảo cách chia theo module: catalog/, identity/, booking/, payment/. Cách nào giúp tách microservice ở Phase 10 dễ hơn?
 Buổi 2 — Ranh giới module. Module này được gọi module kia qua đâu (public API của module, không truy cập thẳng repository của nhau)? Spring Modulith (đọc để biết).
 Buổi 3 — Hexagonal / Ports and Adapters. Domain ở giữa, DB, Redis, payment là adapter ở ngoài. So với Clean Architecture. Áp dụng toàn bộ có quá tay với dự án này không?
 Buổi 4 — Kiểm tra kiến trúc bằng test. ArchUnit: "controller không được gọi thẳng repository", "booking không được import catalog.internal".
 Buổi 5 — Viết ADR. Viết ADR về cách tổ chức package: bối cảnh, các lựa chọn, quyết định, đánh đổi.
 Buổi 6 — Thực hành. Áp dụng quyết định của ADR (nếu quyết định đổi cấu trúc), chạy lại toàn bộ test.
Tuần 12: Refactoring và tổng kết MVP1
 Buổi 1 — Code smell. Long method, God class, primitive obsession (VND là Long hay nên có record Money?), feature envy.
 Buổi 2 — Kỹ thuật refactoring. Extract method/class, introduce parameter object, replace conditional with polymorphism. Luôn refactor khi có test làm lưới an toàn.
 Buổi 3 — Pattern: Value Object. Money, SeatCode("A", 5), TimeRange. Bất biến, so sánh theo giá trị. record là công cụ rất hợp.
 Buổi 4 — Refactor thực tế. Chọn chỗ tệ nhất trong code của mình và refactor.
 Buổi 5 — Ôn tập pattern. Điền cột "Đã dùng ở đâu" trong bảng tra cứu ở cuối file này.
 Buổi 6 — Tổng kết. Viết một trang: 5 pattern có ích nhất, 2 pattern mình dùng quá tay, và điều sẽ làm khác nếu làm lại.
MVP2
Từ đây mỗi tuần chỉ liệt kê chủ đề. Chia thành 6 buổi theo cấu trúc như trên: 4-5 buổi khái niệm và 1-2 buổi thực hành.

Tuần 13-14: Hệ phân tán cơ bản (Phase 6-7)
 Stateless service, vì sao session và cache local hỏng khi có nhiều instance
 Distributed lock (ShedLock, Redis SET NX PX), cạm bẫy: lock hết hạn khi việc chưa xong, fencing token
 Health check, readiness, graceful shutdown
 Log có cấu trúc, correlation ID (MDC, lại là ThreadLocal)
 Read/write splitting bằng AbstractRoutingDataSource (Strategy + Proxy), read-your-writes
 Connection pool: HikariCP, công thức kích thước pool
Tuần 15-16: Rate limit và messaging (Phase 8-9)
 Thuật toán rate limit: fixed window, sliding window, token bucket, leaky bucket
 Pattern: Producer-Consumer, back-pressure
 Pattern: Publish-Subscribe (Redis pub/sub, SSE)
 Pattern: Transactional Outbox, Polling Publisher
 Pattern: Idempotent Consumer, Dead Letter Queue, retry có backoff
 Đảm bảo giao nhận: at-most-once, at-least-once, "exactly-once" thực chất là gì
Tuần 17-18: Pattern cho microservice (Phase 10)
 Database per service, vì sao không join chéo
 Pattern: API Gateway, Backend for Frontend
 Pattern: Circuit Breaker, Bulkhead, Timeout, Retry (Resilience4j)
 Pattern: Strangler Fig (tách dần từng phần khỏi monolith)
 Pattern: Anti-Corruption Layer (khi model của 2 service khác nhau)
 Version hóa API và event, consumer-driven contract test
Tuần 19-20: Saga, CQRS, tổng kết (Phase 11)
 Pattern: Saga, so sánh orchestration và choreography, compensating transaction
 Pattern: CQRS (tách model đọc sơ đồ ghế khỏi model ghi)
 Event Sourcing (đọc để biết, không bắt buộc áp dụng)
 Chaos testing: chủ động gây lỗi và quan sát
 Tổng kết: viết bài "Từ monolith tới microservice: cái gì thật sự cần, cái gì làm chỉ để học"
Bảng tra cứu pattern trong dự án
Cột "Đã dùng ở đâu" để tự điền khi đã áp dụng thật.

Pattern	Nhóm	Vị trí dự kiến trong cinema-booking	Tuần	Đã dùng ở đâu
Dependency Injection	Kiến trúc	Toàn bộ bean Spring	1	
Singleton, Factory Method	GoF tạo lập	Bean scope, @Bean	1	
DTO, Mapper	Enterprise	Request/Response của mọi API	2	
Builder	GoF tạo lập	Tạo entity, test data	2	
Repository, Data Mapper	Enterprise	Spring Data JPA	3	
Unit of Work, Identity Map	Enterprise	Persistence context của Hibernate	3	
Proxy	GoF cấu trúc	Lazy loading, @Transactional, @Cacheable	3, 10	
Template Method	GoF hành vi	JdbcTemplate, RedisTemplate	3	
Test Double, Test Data Builder	Testing	Test service, test repository	4	
Chain of Responsibility	GoF hành vi	SecurityFilterChain, JWT filter	5	
Strategy	GoF hành vi	PasswordEncoder, SeatHoldStrategy	5, 7	
Projection, Specification	Enterprise	Sơ đồ ghế, lọc suất chiếu	6	
Pessimistic / Optimistic Lock	Concurrency	Phương án "chỉ Postgres"	7	
Adapter, Port	GoF cấu trúc / Hexagonal	PaymentGateway	8	
Idempotency Key	Distributed	Thanh toán	8	
Facade	GoF cấu trúc	BookingFacade	8	
State	GoF hành vi	Trạng thái booking	9	
Observer	GoF hành vi	BookingConfirmed → sinh vé	9	
Cache-aside, Decorator	Caching / GoF cấu trúc	Cache catalog	10	
Value Object	DDD	Money, SeatCode, TimeRange	12	
Transactional Outbox	Distributed	Event BookingConfirmed	15-16	
Idempotent Consumer, DLQ	Messaging	Consumer gửi email	15-16	
Circuit Breaker, Bulkhead	Resilience	Gọi Payment service	17-18	
Strangler Fig, API Gateway	Microservice	Tách service	17-18	
Saga, CQRS	Distributed	Đặt vé phân tán, sơ đồ ghế	19-20	
Nguồn học
Java: dev.java/learn, Effective Java (Joshua Bloch) — đọc theo item, mỗi buổi 1-2 item
Spring: spring.io/guides, Spring Boot Reference, Baeldung để tra cứu
Design pattern: refactoring.guru (có ví dụ Java, hình minh họa dễ hiểu), Head First Design Patterns
Enterprise pattern: Patterns of Enterprise Application Architecture (Martin Fowler), martinfowler.com
JPA: vladmihalcea.com, High-Performance Java Persistence
Database và hệ phân tán: Designing Data-Intensive Applications (Martin Kleppmann), use-the-index-luke.com
Microservice: microservices.io (Chris Richardson)
Refactoring: Refactoring (Martin Fowler), refactoring.guru/refactoring
