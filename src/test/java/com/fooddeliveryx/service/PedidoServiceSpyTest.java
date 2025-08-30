package com.fooddeliveryx.service;

import com.fooddeliveryx.service.impl.ServicioPagoImpl;
import com.fooddeliveryx.model.PaymentRejectedException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PedidoServiceSpyTest {
    
    @Spy
    private ServicioPagoImpl servicioPagoReal = new ServicioPagoImpl();
    
    @Test
    void testUsandoSpy() throws PaymentRejectedException {
        // El spy ejecuta métodos reales por defecto
        // pero podemos sobrescribir comportamientos específicos
        
        // Sobrescribir solo el método de procesamiento
        doReturn(true).when(servicioPagoReal).procesarPago(anyString(), anyDouble());
        
        // El método obtenerTokenPago seguirá ejecutándose normalmente
        String token = servicioPagoReal.obtenerTokenPago("C001");
        boolean resultado = servicioPagoReal.procesarPago("C001", 100.0);
        
        // Verificaciones
        assertTrue(resultado);
        assertNotNull(token);
        
        verify(servicioPagoReal).procesarPago("C001", 100.0);
        verify(servicioPagoReal).obtenerTokenPago("C001");
    }
}