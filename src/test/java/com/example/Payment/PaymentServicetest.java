package com.example.payment;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PaymentServiceTest {

    private final PaymentService service = new PaymentService();

    @Test
    void addsPaymentAndFee() {
        assertEquals(1020, service.calculateTotal(1000, 20));
    }

    @Test
    void acceptsZeroFee() {
        assertEquals(1000, service.calculateTotal(1000, 0));
    }

    @Test
    void rejectsZeroAmount() {
        assertThrows(IllegalArgumentException.class, () -> service.calculateTotal(0, 20));
    }

    @Test
    void rejectsNegativeFee() {
        assertThrows(IllegalArgumentException.class, () -> service.calculateTotal(1000, -1));
    }
}

