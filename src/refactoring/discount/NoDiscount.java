public class NoDiscount implements DiscountStrategy {

    @Override
    public double calculateFee(double originalFee) {
        return originalFee;
    }
}