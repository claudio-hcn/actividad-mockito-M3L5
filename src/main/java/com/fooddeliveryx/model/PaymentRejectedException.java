package com.fooddeliveryx.model;
public class PaymentRejectedException extends Exception {
    public PaymentRejectedException(String message) {
        super(message);
    }
}