package com.fooddeliveryx.service;

import com.fooddeliveryx.model.Pedido;
import com.fooddeliveryx.model.EstadoPedido;
import com.fooddeliveryx.model.PaymentRejectedException;

public class PedidoService {
    private ServicioPago servicioPago;
    private ServicioRepartidor servicioRepartidor;
    
    public PedidoService(ServicioPago servicioPago, ServicioRepartidor servicioRepartidor) {
        this.servicioPago = servicioPago;
        this.servicioRepartidor = servicioRepartidor;
    }
    
    public boolean procesarPedido(Pedido pedido) {
        try {
            // Procesar pago
            boolean pagoExitoso = servicioPago.procesarPago(pedido.getClienteId(), pedido.getMonto());
            
            if (!pagoExitoso) {
                pedido.setEstado(EstadoPedido.CANCELADO);
                return false;
            }
            
            pedido.setEstado(EstadoPedido.PAGO_CONFIRMADO);
            
            // Asignar repartidor
            String repartidorId = servicioRepartidor.asignarRepartidor(
                pedido.getDireccionEntrega(), 
                pedido.getId()
            );
            
            if (repartidorId != null) {
                pedido.setEstado(EstadoPedido.REPARTIDOR_ASIGNADO);
                return true;
            }
            
            return false;
            
        } catch (PaymentRejectedException e) {
            pedido.setEstado(EstadoPedido.CANCELADO);
            return false;
        }
    }
    
    public boolean verificarDisponibilidadEntrega(String direccion) {
        return servicioRepartidor.confirmarDisponibilidad(direccion);
    }
}