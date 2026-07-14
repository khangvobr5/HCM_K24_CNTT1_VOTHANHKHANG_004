public class EnrollmentService {

    private final DiscountStrategy discountStrategy;
    private final PaymentStrategy paymentStrategy;
    private final NotificationService notificationService;

    public EnrollmentService(
            DiscountStrategy discountStrategy,
            PaymentStrategy paymentStrategy,
            NotificationService notificationService) {

        this.discountStrategy = discountStrategy;
        this.paymentStrategy = paymentStrategy;
        this.notificationService = notificationService;
    }

    public Enrollment enroll(Student student, Course course) {

        double fee = discountStrategy.calculateFee(course.getPrice());

        paymentStrategy.pay(fee);

        student.addAccess(course.getId());

        notificationService.send(student, course);

        return new Enrollment(student, course, fee);
    }
}