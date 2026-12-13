package com.trigodorado.model;

import java.time.LocalDate;

public abstract class Pedido {
    private String codigoPedido;
    private Cliente cliente;
    private LocalDate fechaEntrega;
    private String horarioEntrega;
    private String modalidad;
    private String estado;
    private double precioTotal;

    protected Pedido() {
        this.estado = "RECIBIDO";
    }

    protected Pedido(String codigoPedido, Cliente cliente, LocalDate fechaEntrega,
                     String horarioEntrega, String modalidad, String estado) {
        this.codigoPedido = codigoPedido;
        this.cliente = cliente;
        this.fechaEntrega = fechaEntrega;
        this.horarioEntrega = horarioEntrega;
        this.modalidad = modalidad;
        this.estado = (estado == null || estado.isBlank()) ? "RECIBIDO" : estado;
    }

    public abstract double calcularPrecio();

    public void avanzarEstado() {
        switch (this.estado) {
            case "RECIBIDO":
                this.estado = "EN_PREPARACION";
                break;
            case "EN_PREPARACION":
                this.estado = "LISTO";
                break;
            case "LISTO":
                this.estado = "DESPACHADO";
                break;
            case "DESPACHADO":
                throw new IllegalStateException("El pedido DESPACHADO no puede avanzar más.");
            default:
                throw new IllegalStateException("Estado no válido: " + this.estado);
        }
    }

    public boolean puedeModificarOEliminar() {
        return !"DESPACHADO".equals(this.estado);
    }

    public String getCodigoPedido() { return codigoPedido; }
    public void setCodigoPedido(String codigoPedido) { this.codigoPedido = codigoPedido; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
    public LocalDate getFechaEntrega() { return fechaEntrega; }
    public void setFechaEntrega(LocalDate fechaEntrega) { this.fechaEntrega = fechaEntrega; }
    public String getHorarioEntrega() { return horarioEntrega; }
    public void setHorarioEntrega(String horarioEntrega) { this.horarioEntrega = horarioEntrega; }
    public String getModalidad() { return modalidad; }
    public void setModalidad(String modalidad) { this.modalidad = modalidad; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public double getPrecioTotal() { return precioTotal; }
    public void setPrecioTotal(double precioTotal) { this.precioTotal = precioTotal; }
}