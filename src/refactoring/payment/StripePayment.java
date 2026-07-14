public class StripePayment implements PaymentStrategy {

    @Override
    public void pay(double amount) {
        System.out.println("Processing international card...");
    }

}