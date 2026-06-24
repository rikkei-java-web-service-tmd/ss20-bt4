# E-Learning Platform

Dự án này là Backend cho hệ thống Học trực tuyến (E-Learning Platform) được thiết kế theo kiến trúc Monolithic với Spring Boot. Trọng tâm của dự án là xây dựng luồng cấp phát, làm mới và thu hồi JWT, đồng thời sử dụng Java Stream API để xử lý tính toán tiến độ.

## Cơ chế chặn Token đã bị đăng xuất ở tầng Filter

Tại `JwtAuthenticationFilter`, sau khi giải mã và xác thực chữ ký của Access Token thành công, hệ thống không cấp quyền ngay lập tức mà thực hiện truy vấn Database:

```java
Student student = ((UserDetailsImpl) userDetails).getStudent();
boolean hasValidSession = studentTokenRepository.findAll().stream()
        .filter(t -> t.getStudent().getId().equals(student.getId()))
        .anyMatch(t -> !t.isRevoked() && !t.isExpired());
```

1. **Lấy toàn bộ Token**: Filter gọi `findAll()` để lấy toàn bộ danh sách Refresh Token từ CSDL.
2. **Stream API Filter**: Stream duyệt qua danh sách để lọc ra các token thuộc về `studentId` của user hiện tại.
3. **Stream API anyMatch**: Kiểm tra xem user này có ít nhất 1 phiên làm việc hợp lệ (chưa bị thu hồi `isRevoked == false` và chưa hết hạn `isExpired == false`) hay không.
4. **Quyết định**: Nếu `hasValidSession` trả về `false`, nghĩa là toàn bộ phiên của User đã bị đăng xuất (hoặc bị thu hồi), do đó Access Token gửi lên dù còn hạn cũng sẽ bị Filter từ chối thiết lập `SecurityContext`, dẫn tới lỗi 401 Unauthorized cho các API yêu cầu xác thực.

Cơ chế này đảm bảo được tính bảo mật cao và tuân thủ tuyệt đối yêu cầu sử dụng Stream API thay cho truy vấn SQL phức tạp hay vòng lặp thông thường.
