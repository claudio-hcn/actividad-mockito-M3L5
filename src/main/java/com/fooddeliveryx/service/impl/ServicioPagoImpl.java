package com.fooddeliveryx.service.impl;

import com.fooddeliveryx.service.ServicioPago;
import com.fooddeliveryx.model.PaymentRejectedException;

public class ServicioPagoImpl implements ServicioPago {
    
    @Override
    public boolean procesarPago(String clienteId, double monto) throws PaymentRejectedException {
        // Simulación de procesamiento real
        if (monto <= 0) {
            throw new PaymentRejectedException("Monto inválido: " + monto);
        }
        
        if ("CLIENTE_RECHAZADO".equals(clienteId)) {
            throw new PaymentRejectedException("Cliente en lista negra");
        }
        
        // Simulación: pagos mayores a 1000 fallan
        if (monto > 1000) {
            return false;
        }
        
        return true; // Pago exitoso
    }
    
    @Override
    public String obtenerTokenPago(String clienteId) {
        return "TOKEN_" + clienteId + "_" + System.currentTimeMillis();
    }
}