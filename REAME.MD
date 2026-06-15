# WorkFlow Service (Flowable)

Service quản lý quy trình nghiệp vụ, quy trình công việc nội bộ ngân hàng.

## Mục tiêu
Xây dựng WorkFlow service để quản lý quy trình nghiệp vụ, quy trình công việc cho hoạt động nội bộ ngân hàng.

## Phạm vi giai đoạn 1
Quản lý & phê duyệt **đi công tác** cho cán bộ ngân hàng.

## Tech stack
- Java 21 (Gradle toolchain — tự tải nếu máy chưa có)
- Spring Boot 3.3, Gradle 9.5.1 (wrapper)
- Flowable 7.1 (Process engine nhúng)
- PostgreSQL 16
- springdoc-openapi (Swagger UI)

## Tính năng chính
- **Quản lý workflow**: deploy / liệt kê / xem / xóa định nghĩa BPMN (`/api/v1/workflows`). Flowable tự versioning.
- **Trình đi công tác**: tạo đơn, khởi động quy trình duyệt (`/api/v1/business-trips`).
- **Phê duyệt**: task chờ duyệt của tôi, phê duyệt / từ chối (`/api/v1/tasks`).

## Quy trình phê duyệt (BPMN)
`src/main/resources/processes/business-trip.bpmn20.xml`:
1. Cán bộ trình đơn → **Quản lý duyệt** (candidate group `MANAGER`).
2. Nếu chi phí dự kiến **> 10.000.000đ** → **Giám đốc duyệt** (candidate group `DIRECTOR`).
3. Kết thúc: cập nhật trạng thái `APPROVED` / `REJECTED` về bảng `business_trip_request`.

## Xác thực (giai đoạn 1 — mock)
Truyền 2 header trên mỗi request:
- `X-User-Id`: mã cán bộ, vd `nv001`
- `X-User-Role`: `STAFF` | `MANAGER` | `DIRECTOR`

## Chạy ứng dụng
```bash
# 1. Khởi động PostgreSQL
docker compose up -d postgres

# 2. Chạy service (Gradle wrapper tự tải Gradle 9.5.1 + JDK 21)
./gradlew bootRun          # Linux/macOS
gradlew.bat bootRun        # Windows

# 3. Mở Swagger UI
#    http://localhost:8080/swagger-ui.html
```

Cấu hình DB qua biến môi trường (mặc định trỏ tới docker-compose):
`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`.

## Chạy test (không cần PostgreSQL — dùng H2)
```bash
./gradlew test
```

## Thử nhanh bằng curl
```bash
# Tạo đơn (vai STAFF)
curl -X POST http://localhost:8080/api/v1/business-trips \
  -H "Content-Type: application/json" \
  -H "X-User-Id: nv001" -H "X-User-Role: STAFF" \
  -d '{"destination":"Hà Nội","purpose":"Khảo sát chi nhánh",
       "startDate":"2026-07-01","endDate":"2026-07-03","estimatedCost":5000000}'

# Quản lý xem task chờ duyệt
curl http://localhost:8080/api/v1/tasks/my \
  -H "X-User-Id: ql001" -H "X-User-Role: MANAGER"

# Quản lý phê duyệt task
curl -X POST http://localhost:8080/api/v1/tasks/{taskId}/approve \
  -H "Content-Type: application/json" \
  -H "X-User-Id: ql001" -H "X-User-Role: MANAGER" \
  -d '{"comment":"Đồng ý"}'
```

## Ngoài phạm vi giai đoạn 1 (dự kiến sau)
- Auth thật (Spring Security + JWT), quản lý user/role trong DB.
- Flowable Modeler UI (vẽ BPMN kéo-thả).
- Thông báo (email), đính kèm tài liệu, báo cáo nâng cao.
