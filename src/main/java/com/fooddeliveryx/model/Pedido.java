package com.fooddeliveryx.model;

public class Pedido {
    private String id;
    private String clienteId;
    private String direccionEntrega;
    private double monto;
    private EstadoPedido estado;
    
    public Pedido(String id, String clienteId, String direccionEntrega, double monto) {
        this.id = id;
        this.clienteId = clienteId;
        this.direccionEntrega = direccionEntrega;
        this.monto = monto;
        this.estado = EstadoPedido.PENDIENTE;
    }
    
    // Getters
    public String getId() { return id; }
    public String getClienteId() { return clienteId; }
    public String getDireccionEntrega() { return direccionEntrega; }
    public double getMonto() { return monto; }
    public EstadoPedido getEstado() { return estado; }
    
    // Setter
    public void setEstado(EstadoPedido estado) { this.estado = estado; }
    
    @Override
    public String toString() {
        return "Pedido{" +
                "id='" + id + '\'' +
                ", clienteId='" + clienteId + '\'' +
                ", direccionEntrega='" + direccionEntrega + '\'' +
                ", monto=" + monto +
                ", estado=" + estado +
                '}';
    }
}