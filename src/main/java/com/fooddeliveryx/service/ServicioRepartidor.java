package com.fooddeliveryx.service;

public interface ServicioRepartidor {
    String asignarRepartidor(String direccion, String pedidoId);
    boolean confirmarDisponibilidad(String direccion);
}