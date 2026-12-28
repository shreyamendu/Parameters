package com.example.payment;

/** Simple payment calculator for a DevOps training lab. */
public class PaymentService {

    public int calculateTotal(int amount, int fee) {
        if (amount <= 0 || fee < 0) {
            throw new IllegalArgumentException("Amount must be positive and fee non-negative");
        }
        return Math.addExact(amount, fee);
    }

    public static void main(String[] args) {
        PaymentService service = new PaymentService();
        System.out.println("Payment total: INR " + service.calculateTotal(1000, 20));
    }
}

