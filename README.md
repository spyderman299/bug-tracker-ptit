# Static UI – Hệ thống quản lý Bug (HTML + CSS + Bootstrap + JS)



## Cấu trúc

- `sign-in.html`: Đăng nhập
- `sign-up.html`: Đăng ký (có chọn Role: Admin, Manager, Developer, Tester)
- `dashboard.html`: Dashboard + thống kê bug (theo trạng thái, developer, priority) + danh sách workspaces
- `workspace.html`: Board Kanban 4 cột (Open, In Progress, Resolved, Closed) + CRUD bug + Comment + Upload file
- `assets/styles.css`: CSS bổ sung
- `assets/app.js`: Logic mock (localStorage, bug CRUD, assignee, comment, thống kê)

## Chức năng 

- **Quản lý người dùng**: Đăng ký, đăng nhập, phân quyền (Admin, Manager, Developer, Tester)
- **Quản lý Bug**: ID, Title, Description, Priority, Status, Reporter, Assignee, Create date
- **Trạng thái bug** (như Jira): Open, In Progress, Resolved, Closed
- **Phân công bug**: Gán/đổi assignee
- **Comment bug**: Thảo luận trên từng bug
- **Upload file**: Đính kèm file (mock)
- **Dashboard**: Số bug theo trạng thái, theo developer, theo priority

## Hướng dẫn chạy

### Yêu cầu
- Java 17+
- MySQL (XAMPP/MariaDB), chạy ở cổng 3307
- Tạo database tên `new_ui`, rồi import file `database.sql`

### Backend
cd backend
.\mvnw spring-boot:run
→ Chạy ở http://localhost:8080 (Swagger: http://localhost:8080/swagger-ui.html)

### Frontend
Mở file frontend/sign-in.html bằng trình duyệt (hoặc Live Server)

### Tài khoản mẫu
- admin@test.com   (ADMIN - quản trị toàn hệ thống)
- manager@test.com (Manager dự án)
- dev@test.com     (Developer)
- tester@test.com  (Tester)
Mật khẩu: secret123


