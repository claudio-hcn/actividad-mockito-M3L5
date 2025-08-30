package com.fooddeliveryx.service;

import com.fooddeliveryx.model.PaymentRejectedException;

public interface ServicioPago {
    boolean procesarPago(String clienteId, double monto) throws PaymentRejectedException;
    String obtenerTokenPago(String clienteId);
}