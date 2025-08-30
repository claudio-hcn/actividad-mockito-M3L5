package com.fooddeliveryx.service;

import com.fooddeliveryx.model.Pedido;
import com.fooddeliveryx.model.EstadoPedido;
import com.fooddeliveryx.model.PaymentRejectedException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PedidoServiceTest {
    
    @Mock
    private ServicioPago servicioPago;
    
    @Mock  
    private ServicioRepartidor servicioRepartidor;
    
    @InjectMocks
    private PedidoService pedidoService;
    
    private Pedido pedidoTest;
    
    @BeforeEach
    void setUp() {
        pedidoTest = new Pedido("P001", "C001", "Av. Principal 123", 25.50);
    }
    
    @Test
    void testProcesarPedidoExitoso() throws PaymentRejectedException {
        // Configurar comportamiento de mocks
        when(servicioPago.procesarPago("C001", 25.50)).thenReturn(true);
        when(servicioRepartidor.asignarRepartidor("Av. Principal 123", "P001"))
            .thenReturn("R001");
        
        // Ejecutar
        boolean resultado = pedidoService.procesarPedido(pedidoTest);
        
        // Verificar
        assertTrue(resultado);
        assertEquals(EstadoPedido.REPARTIDOR_ASIGNADO, pedidoTest.getEstado());
        
        // Verificar interacciones
        verify(servicioPago).procesarPago("C001", 25.50);
        verify(servicioRepartidor).asignarRepartidor("Av. Principal 123", "P001");
    }
    
    @Test
    void testProcesarPedidoPagoRechazado() throws PaymentRejectedException {
        // Simular pago rechazado
        when(servicioPago.procesarPago(anyString(), anyDouble()))
            .thenThrow(new PaymentRejectedException("Tarjeta rechazada"));
        
        // Ejecutar
        boolean resultado = pedidoService.procesarPedido(pedidoTest);
        
        // Verificar
        assertFalse(resultado);
        assertEquals(EstadoPedido.CANCELADO, pedidoTest.getEstado());
        
        // Verificar que no se llamó al servicio de repartidor
        verify(servicioRepartidor, never()).asignarRepartidor(anyString(), anyString());
    }
    
    @Test
    void testCapturarArgumentosDePago() throws PaymentRejectedException {
        // Crear captores
        ArgumentCaptor<String> clienteCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Double> montoCaptor = ArgumentCaptor.forClass(Double.class);
        
        when(servicioPago.procesarPago(anyString(), anyDouble())).thenReturn(true);
        when(servicioRepartidor.asignarRepartidor(anyString(), anyString())).thenReturn("R001");
        
        // Ejecutar
        pedidoService.procesarPedido(pedidoTest);
        
        // Capturar y verificar argumentos
        verify(servicioPago).procesarPago(clienteCaptor.capture(), montoCaptor.capture());
        
        assertEquals("C001", clienteCaptor.getValue());
        assertEquals(25.50, montoCaptor.getValue());
    }
    
    @Test
    void testVerificarDisponibilidadEntrega() {
        // Configurar mock
        when(servicioRepartidor.confirmarDisponibilidad("Av. Principal 123")).thenReturn(true);
        
        // Ejecutar
        boolean disponible = pedidoService.verificarDisponibilidadEntrega("Av. Principal 123");
        
        // Verificar
        assertTrue(disponible);
        verify(servicioRepartidor).confirmarDisponibilidad("Av. Principal 123");
    }
}