public class EmailNotification implements NotificationService {

    @Override
    public void send(Student student, Course course) {

        System.out.println("Sending welcome email...");

    }

}