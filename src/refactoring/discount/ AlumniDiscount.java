public class AlumniDiscount implements DiscountStrategy {

    @Override
    public double calculateFee(double originalFee) {
        return originalFee - 500000;
    }
}