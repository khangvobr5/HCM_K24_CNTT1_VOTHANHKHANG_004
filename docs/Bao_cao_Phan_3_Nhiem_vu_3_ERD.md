# Báo cáo - Phần 3 (Nhiệm vụ 3): Thiết kế sơ đồ ERD

## Mục tiêu kỹ thuật

Thiết kế sơ đồ ERD từ các Entity đã phân tích để mô tả cấu trúc cơ sở dữ
liệu và mối quan hệ giữa các bảng.

## Prompt sử dụng

Hãy tạo mã Mermaid ERD cho hệ thống Rikkei LMS dựa trên các Entity: User, Course, Enrollment, Order, OrderDetail, Subscription, Lesson, LearningProgress và RevenueShare. Thể hiện khóa chính (PK), khóa ngoại (FK) và các quan hệ một-nhiều hoặc một-một. 
## Mã Mermaid

``` mermaid

erDiagram
    USER ||--o{ ENROLLMENT : enrolls
    COURSE ||--o{ ENROLLMENT : contains
    USER ||--o{ COURSE : teaches
    USER ||--o{ ORDER : places
    ORDER ||--|{ ORDER_DETAIL : includes
    COURSE ||--o{ ORDER_DETAIL : purchased
    USER ||--o| SUBSCRIPTION : owns
    COURSE ||--o{ LESSON : contains
    USER ||--o{ LEARNING_PROGRESS : studies
    LESSON ||--o{ LEARNING_PROGRESS : tracks
    ORDER ||--|| REVENUE_SHARE : generates

    USER {
      bigint id PK
      string fullName
      string email
      string role
    }
    COURSE {
      bigint id PK
      string title
      decimal price
      bigint instructorId FK
    }
    ENROLLMENT {
      bigint id PK
      bigint studentId FK
      bigint courseId FK
      decimal finalPrice
    }
    ORDER {
      bigint id PK
      bigint studentId FK
      decimal totalAmount
    }
    ORDER_DETAIL {
      bigint id PK
      bigint orderId FK
      bigint courseId FK
    }
    SUBSCRIPTION {
      bigint id PK
      bigint studentId FK
      string packageName
    }
    LESSON {
      bigint id PK
      bigint courseId FK
      string title
    }
    LEARNING_PROGRESS {
      bigint id PK
      bigint studentId FK
      bigint lessonId FK
      int progressPercent
    }
    REVENUE_SHARE {
      bigint id PK
      bigint orderId FK
      decimal instructorAmount
      decimal platformAmount
    }
```

## Kết luận

Sơ đồ ERD mô tả các thực thể cốt lõi và các quan hệ phục vụ quản lý khóa
học, đơn hàng, gói thuê bao, tiến độ học tập và chia sẻ doanh thu.
