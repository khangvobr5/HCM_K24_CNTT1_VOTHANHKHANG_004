public class StudentDiscount implements DiscountStrategy {

    @Override
    public double calculateFee(double originalFee) {
        return originalFee * 0.8;
    }
}