public class EarlyBirdDiscount implements DiscountStrategy {

    @Override
    public double calculateFee(double originalFee) {
        return originalFee * 0.7;
    }
}