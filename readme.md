PHẦN 1 - REFACTOR HỆ THỐNG (Open/Closed Principle)
Prompt 1 - Phân tích mã nguồn
Bạn là Senior Java Software Architect có hơn 15 năm kinh nghiệm về Clean Architecture, SOLID và Design Pattern.

Tôi sẽ gửi một class Java TicketingService.
[code]

Nhiệm vụ:

1. Phân tích tất cả các vấn đề về thiết kế.
2. Chỉ rõ các nguyên tắc SOLID đang bị vi phạm.
3. Giải thích vì sao việc thêm loại ghế mới hoặc chương trình khuyến mãi mới sẽ bắt buộc sửa hàm bookTicket().
4. Không viết code.
5. Chỉ phân tích kiến trúc.

Sau khi phân tích hãy đề xuất hướng refactor tổng thể.
Prompt 2 - Thiết kế kiến trúc mới
Dựa trên kết quả phân tích ở bước trước.

Hãy thiết kế lại hệ thống theo các yêu cầu:

- Tuân thủ SOLID
- Đặc biệt là Open/Closed Principle
- Có thể thêm:
    + loại ghế mới
    + khuyến mãi mới
    + cơ chế tích điểm mới
    + cơ chế notification mới

mà KHÔNG sửa TicketingService.

Yêu cầu:

1. Vẽ kiến trúc bằng PlantUML hoặc Mermaid.
2. Liệt kê các interface.
3. Liệt kê các class cần tạo.
4. Giải thích trách nhiệm từng class.

Chưa viết code.
Prompt 3 - Chọn Design Pattern
Dựa trên kiến trúc vừa đề xuất.

Hãy lựa chọn Design Pattern phù hợp.

Đối với mỗi thành phần hãy giải thích:

- Strategy
- Factory
- Chain of Responsibility
- Observer
- Dependency Injection

Nếu sử dụng thì giải thích lý do.

Nếu không sử dụng thì giải thích vì sao.

Sau đó đưa ra sơ đồ các Pattern được áp dụng.
Prompt 4 - Sinh code
Bây giờ hãy sinh toàn bộ source code Java.

Yêu cầu:

- Java 17
- Spring Boot
- Clean Code
- Không sử dụng switch-case hoặc if-else để quyết định loại ghế.
- Không hardcode chương trình khuyến mãi.
- Sử dụng Dependency Injection.

Mỗi class sinh riêng biệt.

Giải thích ngắn dưới mỗi class.


Phân tích điểm chưa tối ưu của mã nguồn ban đầu (Giả định lần sinh code thứ nhất)
Trong lần sinh code đầu tiên (giả định), TicketingService thường được triển khai bằng cách viết trực tiếp các cấu trúc rẽ nhánh bên trong hàm bookTicket().

java

// Minh họa cấu trúc chưa tối ưu trong lần sinh code đầu tiên
public Booking bookTicket(BookingRequest request) {
// Rẽ nhánh kiểm tra User
if (user.getStatus() == 0) throw new RuntimeException("Locked");
// Rẽ nhánh tính tiền theo loại ghế
double total = 0;
for (Seat seat : request.getSeats()) {
if (seat.getType() == SeatType.STANDARD) total += basePrice;
else if (seat.getType() == SeatType.VIP) total += basePrice * 1.2;
else if (seat.getType() == SeatType.SWEETBOX) total += basePrice * 1.5;
}
// Rẽ nhánh xử lý Khuyến mãi cứng
if (request.getPromoCode() != null) {
if (request.getPromoCode().equals("VIP20")) total = total * 0.8;
else if (request.getPromoCode().equals("FREESHIP30")) total = total - 30000;
}

    // Gửi email cứng
    emailService.sendEmail(user.getEmail(), "Success");
    
    return new Booking(total);
}
Các điểm chưa tối ưu về mặt thiết kế kỹ thuật:
Độ phức tạp Cyclomatic (Cyclomatic Complexity) cao: Việc chứa quá nhiều nhánh logic lồng nhau trong một hàm duy nhất làm tăng số lượng đường dẫn thực thi. Điều này khiến mã nguồn trở nên rối rắm, cực kỳ khó đọc và khó theo dõi luồng dữ liệu.
Khó viết Unit Test (Low Testability): Để kiểm thử tất cả các trường hợp của hàm bookTicket(), lập trình viên phải mock rất nhiều đối tượng liên quan (User, Seat, PromoCode, Email) trong cùng một Test Class. Khi một nhánh thay đổi, toàn bộ các bài test cũ đều có nguy cơ bị ảnh hưởng.
Mối quan hệ phụ thuộc đa hướng (High Coupling): TicketingService phụ thuộc trực tiếp vào các chi tiết cụ thể (các loại ghế, các mã voucher). Mọi thay đổi ở mức hạ tầng hoặc cấu hình kinh doanh đều tác động trực tiếp vào lõi ứng dụng.


PHẦN 2 - Root Cause Security Filter
Prompt 1
Bạn là Senior Spring Security Architect.

Tôi sẽ gửi Security Filter và Log Exception.

Nhiệm vụ:

1. Phân tích Root Cause.
2. Không sửa code ngay.
3. Giải thích toàn bộ luồng xác thực JWT.
4. Chỉ ra vị trí phát sinh SignatureException.
5. Giải thích vì sao lỗi này xuất hiện.

Trình bày theo từng bước.
Prompt 2
Dựa trên Root Cause vừa phân tích.

Hãy đề xuất nhiều giải pháp xử lý.

So sánh:

- try-catch trong Filter
- HandlerExceptionResolver
- AuthenticationEntryPoint
- AccessDeniedHandler
- Global Exception Handler

Đánh giá ưu nhược điểm.

Chưa viết code.
Prompt 3
Hãy thiết kế giải pháp đúng chuẩn Spring Security.

Yêu cầu:

- Mọi lỗi Authentication đều trả về JSON thống nhất.

Ví dụ:

{
"error":"UNAUTHORIZED",
"message":"Invalid JWT Token"
}

Giải thích luồng xử lý.

Vẽ sơ đồ request flow.
Prompt 4
Hãy sinh đầy đủ code cho:

- JwtAuthenticationFilter
- JwtAuthenticationEntryPoint
- SecurityConfig
- AuthenticationException Handler
- ErrorResponse DTO

Đảm bảo:

- Clean Code
- Spring Boot 3
- Spring Security 6

Giải thích từng đoạn code.


PHẦN 3
Nhiệm vụ 1 - Tech Stack
Prompt 1
Bạn là Enterprise Solution Architect.

Hãy đề xuất Tech Stack cho hệ thống "Rikkei Cinema".

Yêu cầu:

- Quy mô doanh nghiệp
- Khả năng mở rộng
- Có Real-time Seat Booking
- Có Notification
- Có Authentication
- Có Logging
- Có Monitoring
- Có CI/CD
- Có Cloud Deployment

Đưa ra:

Backend

Frontend

Database

Cache

Message Queue

Real-time

Authentication

Storage

Monitoring

DevOps

Testing

Đối với từng công nghệ hãy giải thích lý do lựa chọn.
Prompt 2
Đóng vai khách hàng.

Hãy phản biện Tech Stack vừa đề xuất.

Nêu các rủi ro:

- Chi phí
- Độ phức tạp
- Nhân sự
- Khả năng bảo trì

Sau đó đề xuất phương án tối ưu hơn nếu dự án chỉ có 8 lập trình viên.
Entity Analysis
Prompt 1
Bạn là Senior System Analyst.

Dựa trên mô tả nghiệp vụ.

Hãy xác định toàn bộ Entity.

Yêu cầu:

Không bỏ sót.

Đối với mỗi Entity hãy liệt kê:

- Tên
- Ý nghĩa
- Thuộc tính
- Primary Key
- Foreign Key

Không thiết kế ERD.
Prompt 2
Phân tích quan hệ giữa các Entity.

Đối với từng quan hệ hãy chỉ rõ:

- One-to-One
- One-to-Many
- Many-to-Many

Giải thích lý do.

Nếu cần bảng trung gian hãy chỉ rõ.
Thiết kế ERD
Prompt 1
Dựa trên toàn bộ Entity đã xác định.

Hãy tạo sơ đồ ERD bằng Mermaid.

Yêu cầu:

- Đúng cú pháp Mermaid
- Có đầy đủ Cardinality
- Có PK
- Có FK
- Có kiểu dữ liệu
  Prompt 2
  Kiểm tra lại sơ đồ ERD.

Thực hiện:

1. Kiểm tra chuẩn hóa (1NF, 2NF, 3NF).
2. Kiểm tra Entity dư thừa.
3. Kiểm tra khóa ngoại.
4. Kiểm tra quan hệ.
5. Nếu phát hiện vấn đề hãy sinh lại sơ đồ Mermaid hoàn chỉnh.