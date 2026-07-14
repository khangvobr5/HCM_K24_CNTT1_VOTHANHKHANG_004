# Báo cáo - Phần 1: Cải tiến `EnrollmentService` theo nguyên tắc SOLID

## 1. Mục tiêu kỹ thuật

### Bối cảnh

Đoạn mã `EnrollmentService` hiện tại đang xử lý nhiều trách nhiệm trong cùng một phương thức `enroll()`, bao gồm:

-   Tính học phí.
-   Áp dụng mã giảm giá (Coupon).
-   Xử lý phương thức thanh toán.
-   Cấp quyền truy cập khóa học.
-   Gửi email chào mừng.
-   Tạo đối tượng `Enrollment`.

Thiết kế này làm cho các nghiệp vụ bị gộp chung vào một nơi, gây khó mở rộng và tăng nguy cơ ảnh hưởng đến các chức năng đang hoạt động khi cần bổ sung tính năng mới.

### Vấn đề

Thiết kế hiện tại vi phạm các nguyên tắc thiết kế hướng đối tượng:

-   **Single Responsibility Principle (SRP):** Một lớp đảm nhận quá nhiều trách nhiệm.
-   **Open/Closed Principle (OCP):** Muốn bổ sung khuyến mãi, phương thức thanh toán hoặc cách gửi thông báo đều phải sửa trực tiếp phương thức `enroll()`.

### Mục tiêu

Thiết kế lại hệ thống để:

-   Có thể thêm loại khuyến mãi mới mà không sửa `EnrollmentService`.
-   Có thể thêm phương thức thanh toán mới (ví dụ: Trả góp) mà không sửa `EnrollmentService`.
-   Có thể thay đổi hoặc bổ sung hình thức thông báo mà không sửa `EnrollmentService`.
-   Giảm sự phụ thuộc giữa các thành phần.
-   Áp dụng Strategy Pattern kết hợp Dependency Injection nhằm tuân thủ nguyên tắc Open/Closed Principle.

### Công nghệ và kiến trúc

-   Ngôn ngữ: Java
-   Nguyên tắc: SOLID (SRP, OCP)
-   Mẫu thiết kế: Strategy Pattern
-   Kỹ thuật: Dependency Injection (Constructor Injection)

------------------------------------------------------------------------

## 2. Lịch sử Prompt (Prompt Chain)

### Prompt 1

Phân tích đoạn mã `EnrollmentService` theo nguyên tắc SOLID và chỉ ra các điểm đang vi phạm.

### Prompt 2

Đề xuất kiến trúc mới sử dụng Strategy Pattern để tách riêng logic khuyến mãi, thanh toán và thông báo.

### Prompt 3

Sinh interface `DiscountStrategy` cùng các lớp `EarlyBirdDiscount`, `AlumniDiscount` và `NoDiscount`.

### Prompt 4

Sinh interface `PaymentStrategy` và các lớp `StripePayment`,`BankTransferPayment`, đồng thời bổ sung `InstallmentPayment` mà không sửa `EnrollmentService`.

### Prompt 5

Sinh interface `NotificationService` và các lớp `EmailNotification`, `SMSNotification`.

### Prompt 6

Viết lại `EnrollmentService` sử dụng Dependency Injection thay cho chuỗi `if-else`.

### Prompt 7

Đánh giá thiết kế mới theo nguyên tắc Open/Closed Principle và giải thích vì sao đáp ứng yêu cầu mở rộng.

------------------------------------------------------------------------

## 3. Phân tích lỗi AI

### Lỗi 1

Ở lần sinh mã đầu tiên, AI vẫn giữ đoạn:

``` java
if (paymentType.equals("STRIPE")) {
    ...
}
```

Điều này đồng nghĩa với việc mỗi khi bổ sung phương thức thanh toán mới
(MOMO, ZaloPay, Trả góp...), lập trình viên vẫn phải sửa
`EnrollmentService`, tiếp tục vi phạm OCP.

#### Cách khắc phục

Thay vì truyền `String paymentType`, sử dụng:

``` java
PaymentStrategy paymentStrategy;
```

Sau đó chỉ cần gọi:

``` java
paymentStrategy.pay(fee);
```

Muốn thêm phương thức thanh toán mới chỉ cần tạo lớp mới:

``` java
class InstallmentPayment implements PaymentStrategy
```

không cần sửa mã nguồn của `EnrollmentService`.

------------------------------------------------------------------------

### Lỗi 2

AI vẫn sử dụng:

``` java
if (coupon.equals("EARLYBIRD"))
```

để tính giảm giá.

Thiết kế này buộc phải sửa `EnrollmentService` mỗi khi có chương trình khuyến mãi mới.

#### Cách khắc phục

Chuyển toàn bộ logic giảm giá sang `DiscountStrategy`.

Ví dụ:

-   `EarlyBirdDiscount`
-   `AlumniDiscount`
-   `StudentDiscount`
-   `NoDiscount`

`EnrollmentService` chỉ cần gọi:

``` java
fee = discountStrategy.calculate(course.getPrice());
```

------------------------------------------------------------------------

## 4. Thiết kế sau khi cải tiến

``` text
                    EnrollmentService
                            │
        ┌───────────────────┼────────────────────┐
        │                   │                    │
        ▼                   ▼                    ▼
DiscountStrategy      PaymentStrategy     NotificationService
        │                   │                    │
 ┌──────┼──────┐      ┌──────┼────────┐     ┌─────┼─────────┐
 ▼      ▼      ▼      ▼      ▼        ▼     ▼               ▼
Early  Alumni No    Stripe Bank Install Email            SMS
Bird          Discount      Transfer ment
```

------------------------------------------------------------------------

## 5. Đáp ứng mục tiêu bắt buộc

  -----------------------------------------------------------------------
  Yêu cầu                           Kết quả
  --------------------------------- -------------------------------------
  Thêm khuyến mãi mới               Chỉ cần tạo lớp mới triển khai `DiscountStrategy`
                                    
  Thêm phương thức thanh toán mới (trả góp)  Chỉ cần tạo lớp mới triển khai `PaymentStrategy`
                         
  Thay đổi hình thức thông báo      Chỉ cần tạo lớp mới triển khai `NotificationService`

  Không sửa `EnrollmentService`     Đạt

  Tuân thủ OCP                      Đạt

  Tuân thủ SRP                      Đạt
  -----------------------------------------------------------------------

------------------------------------------------------------------------

## 6. Kết luận

Thiết kế mới đáp ứng đúng yêu cầu của đề bài: việc bổ sung khuyến mãi,
phương thức thanh toán hoặc hình thức thông báo đều được thực hiện bằng
cách **thêm lớp mới** thay vì **chỉnh sửa mã nguồn hiện có**. Điều này
giúp hệ thống dễ bảo trì, dễ mở rộng, giảm rủi ro phát sinh lỗi khi nâng
cấp và tuân thủ các nguyên tắc thiết kế hướng đối tượng, đặc biệt là
**Open/Closed Principle (OCP)**.


# Báo cáo - Phần 2: Xử lý lỗi xác thực JWT tập trung trong Spring Security

## 1. Mục tiêu kỹ thuật

### Bối cảnh

Hệ thống sử dụng `JwtAuthenticationFilter` để kiểm tra JWT trước khi
request đi vào Controller. Khi client không gửi Header `Authorization`,
hệ thống phát sinh lỗi:

``` text
java.lang.NullPointerException:
Cannot invoke "String.substring(int)"
because "authHeader" is null
```

Thay vì trả về HTTP **401 Unauthorized**, server lại trả về **500
Internal Server Error**.

### Nguyên nhân gốc rễ

Đoạn mã:

``` java
String authHeader = request.getHeader("Authorization");
String token = authHeader.substring(7);
```

giả định rằng `Authorization` luôn tồn tại.

Khi Header không được gửi: - `authHeader == null` - gọi `substring(7)`
gây `NullPointerException` - Exception không được Spring Security xử lý
thành lỗi xác thực - Server trả về HTTP 500.

### Mục tiêu

-   Trả về HTTP 401 cho mọi lỗi xác thực.
-   Trả về JSON đồng nhất.
-   Xử lý lỗi tập trung ở tầng Security.
-   Không dùng try-catch rải rác trong Filter.

### Công nghệ

-   Spring Boot
-   Spring Security
-   JWT
-   AuthenticationEntryPoint

------------------------------------------------------------------------

# 2. Lịch sử Prompt (Prompt Chain)

### Prompt 1

Phân tích nguyên nhân khiến JwtAuthenticationFilter trả về HTTP 500 khi thiếu Authorization Header.

### Prompt 2

Giải thích luồng hoạt động của Spring Security Filter Chain và vị trí phát sinh lỗi.

### Prompt 3

Đề xuất giải pháp xử lý lỗi xác thực tập trung bằng AuthenticationEntryPoint.

### Prompt 4

Viết lớp CustomAuthenticationEntryPoint trả về JSON thống nhất.

### Prompt 5

Cấu hình SecurityFilterChain sử dụng AuthenticationEntryPoint.

### Prompt 6

Cải tiến JwtAuthenticationFilter để kiểm tra Header hợp lệ thay vì gọi substring trực tiếp.

### Prompt 7

Giải thích vì sao không nên chỉ dùng try-catch trong Filter.

------------------------------------------------------------------------

# 3. Phân tích lỗi AI

## Lỗi lần sinh đầu tiên

AI đề xuất bọc mã bằng `try-catch` rồi gọi `response.sendError(401)`.

Giải pháp này chưa tối ưu vì: - Logic xử lý lỗi bị lặp. - Không thống
nhất JSON. - Khó bảo trì. - Không tận dụng Spring Security.

### Cách khắc phục

Sử dụng `AuthenticationEntryPoint` để xử lý tập trung mọi lỗi xác thực.

------------------------------------------------------------------------

# 4. Giải pháp

## 4.1 Cải tiến JwtAuthenticationFilter

``` java
String authHeader = request.getHeader("Authorization");

if (authHeader == null || !authHeader.startsWith("Bearer ")) {
    throw new InsufficientAuthenticationException("Missing or invalid token");
}

String token = authHeader.substring(7);
```

## 4.2 CustomAuthenticationEntryPoint

``` java
@Component
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException ex) throws IOException {

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");

        response.getWriter().write(
            "{\"error\":\"MISSING_TOKEN\",\"message\":\"Authorization token is missing or invalid\"}"
        );
    }
}
```

## 4.3 Security Configuration

``` java
@Bean
SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

    http.exceptionHandling(exception ->
        exception.authenticationEntryPoint(customAuthenticationEntryPoint)
    );

    return http.build();
}
```

------------------------------------------------------------------------

# 5. Vì sao không nên chỉ dùng try-catch trong Filter?

`try-catch` trong Filter chỉ xử lý cục bộ, dẫn đến:

-   Mỗi Filter phải tự trả về JSON.
-   Dễ trùng lặp mã nguồn.
-   Khó thay đổi format phản hồi.
-   Không tận dụng cơ chế xử lý lỗi của Spring Security.

`AuthenticationEntryPoint` giúp:

-   Xử lý lỗi tập trung.
-   JSON đồng nhất.
-   Dễ mở rộng.
-   Tuân thủ SRP.

------------------------------------------------------------------------

# 6. Đáp ứng mục tiêu bắt buộc

  Yêu cầu                        Kết quả
  ------------------------------ ---------
  HTTP 401 khi thiếu token       đạt
  Không còn HTTP 500             đạt
  JSON đồng nhất                 đạt
  Xử lý lỗi tập trung            đạt
  Không dùng try-catch rải rác   đạt

------------------------------------------------------------------------

# 7. Kết luận

Giải pháp sử dụng `AuthenticationEntryPoint` kết hợp với
`JwtAuthenticationFilter` giúp tách biệt trách nhiệm giữa xác thực và xử
lý lỗi. Filter chỉ kiểm tra token và phát sinh
`AuthenticationException`, còn mọi phản hồi lỗi được xử lý tập trung tại
`AuthenticationEntryPoint`. Thiết kế này giúp hệ thống trả về HTTP 401
cùng định dạng JSON thống nhất, tránh lỗi HTTP 500 và phù hợp với kiến
trúc của Spring Security.


# Báo cáo - Phần 3: Phân tích và thiết kế hệ thống với AI

## 1. Mục tiêu kỹ thuật

### Bối cảnh

Khách hàng yêu cầu xây dựng nền tảng **Rikkei LMS** với các chức năng:

-   Quản lý người dùng: Học viên, Giảng viên, Kiểm duyệt viên.
-   Chia sẻ doanh thu: 70% cho Giảng viên, 30% cho nền tảng.
-   Khuyến mãi: Giảm 15% khi mua từ 2 khóa học trở lên.
-   Gói Subscription Pro.
-   Theo dõi tiến độ học tập đồng bộ trên nhiều thiết bị.

### Mục tiêu

-   Đề xuất Tech Stack phù hợp.
-   Phân tích các thực thể cốt lõi của hệ thống.
-   Đưa ra nhận xét và phản biện đối với giải pháp AI đề xuất.

------------------------------------------------------------------------

# 2. Nhiệm vụ 1 -- Đề xuất giải pháp công nghệ

## Prompt Chain

### Prompt 1

Hãy đóng vai Chuyên viên phân tích hệ thống và đề xuất Tech Stack cho một nền tảng E-Learning (Rikkei LMS) có các yêu cầu: quản lý học viên, giảng viên, kiểm duyệt viên; chia sẻ doanh thu 70/30; khuyến mãi khi mua nhiều khóa học; gói Subscription Pro; theo dõi tiến độ học tập theo thời gian thực trên nhiều thiết bị. Giải thích lý do lựa chọn từng công nghệ. 
### Prompt 2

Với yêu cầu tối ưu việc lưu trữ và đồng bộ tiến độ học tập, hãy đề xuất cơ sở dữ liệu, cache và kiến trúc phù hợp. 
------------------------------------------------------------------------

## Tóm tắt giải pháp AI đề xuất

  Thành phần       Công nghệ
  ---------------- ------------------------
  Frontend         React + TypeScript
  Backend          Spring Boot 3
  Database         PostgreSQL
  Cache            Redis
  ORM              Spring Data JPA
  Authentication   Spring Security + JWT
  Object Storage   Cloudinary hoặc AWS S3
  Message Queue    RabbitMQ (tùy chọn)
  Build Tool       Maven hoặc Gradle
  Container        Docker

### Lý do lựa chọn

-   **Spring Boot** phù hợp với hệ thống nhiều nghiệp vụ và dễ mở rộng.
-   **PostgreSQL** hỗ trợ tốt giao dịch, quan hệ dữ liệu và báo cáo
    doanh thu.
-   **Redis** lưu cache và đồng bộ nhanh tiến độ học tập giữa nhiều
    thiết bị.
-   **JWT** hỗ trợ xác thực Stateless.
-   **Cloudinary/AWS S3** lưu video và tài nguyên học tập.
-   **React** tạo giao diện hiện đại và trải nghiệm người dùng tốt.

### Nhận xét phản biện

Mình **đồng ý** với đề xuất trên vì:

-   Phù hợp với kiến trúc Web hiện đại.
-   Redis giúp cải thiện hiệu năng khi cập nhật tiến độ học tập liên
    tục.
-   PostgreSQL phù hợp với dữ liệu có nhiều quan hệ.

Tuy nhiên, đối với dự án quy mô nhỏ hoặc giai đoạn MVP, có thể **chưa
cần RabbitMQ** để giảm chi phí và độ phức tạp. Chỉ nên bổ sung khi hệ
thống phát sinh nhiều tác vụ bất đồng bộ như gửi email, thông báo hoặc
xử lý video.

------------------------------------------------------------------------

# 3. Nhiệm vụ 2 -- Phân tích thực thể (Entity Analysis)

## Prompt

Hãy phân tích nghiệp vụ của hệ thống Rikkei LMS và xác định các Entity cốt lõi của cơ sở dữ liệu cùng những thuộc tính quan trọng của từng Entity. 

## Danh sách Entity

### User

-   id
-   fullName
-   email
-   password
-   role
-   status
-   createdAt

### Course

-   id
-   title
-   description
-   price
-   level
-   instructorId
-   categoryId

### Enrollment

-   id
-   studentId
-   courseId
-   enrollDate
-   finalPrice
-   status

### Order

-   id
-   studentId
-   totalAmount
-   discount
-   paymentStatus
-   createdAt

### OrderDetail

-   id
-   orderId
-   courseId
-   price

### Subscription

-   id
-   studentId
-   packageName
-   startDate
-   endDate
-   status

### LearningProgress

-   id
-   studentId
-   courseId
-   lessonId
-   progressPercent
-   lastPosition
-   updatedAt

### Lesson

-   id
-   courseId
-   title
-   videoUrl
-   duration

### RevenueShare

-   id
-   orderId
-   instructorId
-   instructorAmount
-   platformAmount

### Coupon

-   id
-   code
-   discountPercent
-   startDate
-   endDate
-   status

------------------------------------------------------------------------

# 4. Phân tích lỗi AI

## Lỗi 1

AI ban đầu gộp toàn bộ tiến độ học tập vào bảng `Enrollment`.

### Vấn đề

-   Dữ liệu rất lớn.
-   Khó lưu trạng thái từng video.
-   Không hỗ trợ đồng bộ chi tiết.

### Khắc phục

Tách thành bảng `LearningProgress` để lưu tiến độ của từng bài học.

------------------------------------------------------------------------

## Lỗi 2

AI chưa tạo thực thể `RevenueShare`.

### Vấn đề

Không thể theo dõi chính xác số tiền chia cho giảng viên và nền tảng.

### Khắc phục

Thêm bảng `RevenueShare` để lưu lịch sử chia doanh thu.

------------------------------------------------------------------------

# 5. Kết luận

Giải pháp công nghệ do AI đề xuất đáp ứng tốt yêu cầu của khách hàng về
khả năng mở rộng, hiệu năng và bảo trì. Việc sử dụng Redis để tối ưu lưu
trữ tiến độ học tập và bổ sung các Entity như `LearningProgress` và
`RevenueShare` giúp mô hình dữ liệu phản ánh đầy đủ nghiệp vụ của hệ
thống Rikkei LMS, đồng thời sẵn sàng cho việc phát triển các chức năng
trong tương lai.