# Copilot Instructions — Concert Ticket Booking Platform

> Đặt file này tại `.github/copilot-instructions.md` ở root repo. GitHub Copilot Chat (VS Code) sẽ tự
> đọc file này làm ngữ cảnh mặc định cho mọi câu trả lời/gợi ý trong repo, không cần lặp lại yêu cầu
> mỗi lần hỏi.

## 1. Bối cảnh dự án

- Bài test backend 48h: Concert Ticket Booking Platform, có Flash Sale (~50.000 user, peak 300–500
  booking request/phút).
- Kiến trúc: **Modular Monolith** — chia package theo domain (`booking`, `voucher`, `catalog`,
  `dashboard`), giao tiếp qua interface nội bộ, không phụ thuộc chéo lộn xộn giữa các module.
- Stack: Java 17, Spring Boot, MySQL 8. **Không dùng Redis** ở MVP (không cache phân tán, không
  distributed lock) — chỉ dùng in-memory cache (Caffeine) và in-memory rate limiter (Bucket4j) vì hệ
  thống chỉ chạy 1 application instance.
- Trọng tâm được chấm điểm: xử lý concurrency đúng (oversell, duplicate booking, voucher abuse) —
  không phải độ đầy đủ tính năng. Khi phải chọn giữa "làm đủ tính năng" và "làm đúng cơ chế
  concurrency", luôn ưu tiên vế sau.

## 2. Nguyên tắc bắt buộc khi sinh code — KHÔNG được tự ý đổi

- **Không đề xuất Redis, distributed lock, hay message queue** cho bất kỳ luồng nào trong MVP. Nếu
  thấy cần, dừng lại và hỏi thay vì tự thêm dependency mới.
- **Không viết native SQL / raw JDBC** cho phần chống oversell hay trừ voucher. Dùng
  `@Lock(LockModeType.PESSIMISTIC_WRITE)` trên repository method của Spring Data JPA — nó tự dịch
  thành `SELECT ... FOR UPDATE` ở tầng MySQL.
- **Toàn bộ luồng Reserve ticket (chống oversell + idempotency key + trừ voucher + tạo booking) phải
  nằm trong CÙNG MỘT `@Transactional` method** ở service layer. Không tách thành nhiều method
  transaction riêng gọi tuần tự — sẽ tạo ra trạng thái nửa vời khi 1 bước fail.
- **Thứ tự lock cố định:** luôn lock `TicketCategory` trước `Voucher` trong mọi luồng có chạm cả 2
  entity. Không đảo thứ tự dù ở method nào.
- **`@Transactional` chỉ đặt ở service layer**, không đặt ở controller.
- Khi release vé (booking chuyển `EXPIRED`/`CANCELLED`): phải đồng thời giảm `held_quantity` của
  `TicketCategory` **và** giảm `used_count` + xoá `VoucherUsage` nếu booking có áp voucher, trong
  cùng transaction.

## 3. State machine (bám đúng, không tự thêm state)

States: `RECEIVED`, `WAITING_FOR_PAYMENT`, `COMPLETED`, `EXPIRED`, `CANCELLED`, `REFUND_PENDING`,
`REFUNDED`.

- Không có transition ngược từ `COMPLETED` về `RECEIVED`/`WAITING_FOR_PAYMENT`.
- Chỉ `COMPLETED` được tính vào doanh thu.
- Mọi transition sang `EXPIRED`/`CANCELLED` phải giải phóng tồn kho + voucher trong cùng transaction
  với việc đổi status — không tách riêng.
- Khi sinh code xử lý transition, luôn dùng enum `BookingStatus`, không dùng String literal.

## 4. Quy ước JPA Entity

- **Không dùng `@Data` của Lombok trên entity.** Chỉ dùng `@Getter` + `@Setter` có chọn lọc, hoặc tốt
  hơn là loại `@Setter` cho `id` và cho các quan hệ `@ManyToOne`/`@OneToMany` — set qua constructor
  hoặc method nghiệp vụ tường minh (kiểu `addItem()` đã có sẵn cho `Booking.items`).
- **Không tự sinh `equals()`/`hashCode()`/`toString()` dựa trên toàn bộ field** (tránh
  `@EqualsAndHashCode`, `@ToString` mặc định của Lombok trên entity có quan hệ lazy) — dễ gây
  `LazyInitializationException` hoặc vòng lặp vô hạn giữa 2 entity liên kết 2 chiều (vd
  `Booking` ↔ `BookingItem`). Nếu cần, chỉ định `@ToString.Exclude` / loại field quan hệ ra.
- **Mọi field tiền tệ (`BigDecimal`) phải khai báo `precision`/`scale` khớp với DDL**, ví dụ:
  ```java
  @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
  private BigDecimal totalAmount;
  ```
- **Enum lưu dạng STRING nên khai báo `length` khớp giá trị dài nhất**, ví dụ:
  ```java
  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 30)
  private BookingStatus status = BookingStatus.RECEIVED;
  ```
- `TicketCategory` và `Voucher` là 2 entity bị nhiều luồng cùng ghi — cân nhắc thêm `@Version` làm
  lớp phòng thủ thứ 2, dù cơ chế chính vẫn là pessimistic lock.
- Quan hệ `@ManyToOne` luôn `fetch = FetchType.LAZY` — không đổi sang `EAGER`.
- `TicketCategory` là **nguồn duy nhất (source of truth)** cho tồn kho: mọi nơi đọc "còn bao nhiêu
  vé" phải tính `available = total_quantity - held_quantity - confirmed_quantity` từ chính entity
  này, không được có field/bảng tồn kho thứ 2.

## 5. Quy ước tầng Service / API

- Controller **không thao tác trực tiếp với Entity** — luôn qua Request DTO / Response DTO. Không
  trả Entity JPA thẳng ra JSON (tránh lộ field, tránh lazy-loading serialize ngoài ý muốn).
- Mọi API có đọc hoặc ghi tồn kho vé (browse, reserve, validate availability, update status thủ
  công) phải gọi chung 1 service method tính `available`, không viết lại công thức ở nhiều nơi.
- API `Reserve ticket` bắt buộc nhận `Idempotency-Key` (UUID) từ client — kiểm tra qua bảng
  `idempotency_keys` (UNIQUE constraint) trước khi chạy logic đặt vé.
- Validate voucher chia 2 phase: Phase 1 (stateless, không transaction — voucher tồn tại, còn hạn,
  user chưa dùng) chạy trước; chỉ khi qua Phase 1 mới mở `@Transactional` để lock và trừ lượt
  (Phase 2).
- API update trạng thái booking thủ công (operator) phải tái sử dụng cùng service method kiểm tra
  tồn kho với API reserve — không bypass thẳng vào repository/DB.

## 6. Quy ước cấu hình (`application.yml`)

- `spring.jpa.hibernate.ddl-auto` phải là `validate` hoặc `none` — **không dùng `update`**. Schema
  quản lý bằng migration script viết tay (hoặc Flyway/Liquibase nếu thêm vào), không để Hibernate tự
  sinh DDL.
- `spring.jpa.open-in-view` phải set **`false`** — tránh giữ session mở tới hết request, dễ che giấu
  N+1 query và giữ connection lâu hơn cần thiết (ảnh hưởng trực tiếp tới connection pool lúc flash
  sale).
- Cấu hình rõ connection pool (HikariCP): `maximum-pool-size`, `connection-timeout` — không để mặc
  định, vì traffic ghi tập trung vào vài row nóng (`ticket_categories`, `vouchers`) lúc flash sale.
- Tách profile: `application.yml` (base) + `application-local.yml` (chạy qua Docker Compose) +
  `application-test.yml` nếu có test tích hợp. Không hardcode connection string MySQL trong code.
- Không thêm cấu hình Redis/RabbitMQ/Kafka vào file cấu hình — không nằm trong scope MVP.

## 7. Khi không chắc

Nếu 1 yêu cầu code có vẻ cần thêm thư viện, đổi cơ chế lock, hoặc đổi kiến trúc so với các mục trên —
**dừng lại và hỏi lại** thay vì tự chọn giải pháp khác, dù giải pháp đó phổ biến hơn trong codebase
Spring Boot thông thường. Dự án này ưu tiên nhất quán với các quyết định đã chốt, không phải best
practice tổng quát.
