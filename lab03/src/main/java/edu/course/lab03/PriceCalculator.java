package edu.course.lab03;

public class PriceCalculator {
    private final DiscountPolicy policy;

    public PriceCalculator(DiscountPolicy policy) {
        if (policy == null) {
            throw new IllegalArgumentException("Policy cannot be null");
        }
        this.policy = policy;
    }

    public double calculatePrice(double price) {
        return policy.apply(price);
    }
}
