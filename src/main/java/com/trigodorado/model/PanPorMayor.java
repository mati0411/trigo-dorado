package com.trigodorado.model;

import java.time.LocalDate;

public class PanPorMayor extends Pedido {
    private double kilos;
    private String variedad;

    public PanPorMayor() {
        super();
    }

    public PanPorMayor(String codigoPedido, Cliente cliente, LocalDate fechaEntrega,
                       String horarioEntrega, String modalidad, String estado,
                       double kilos, String variedad) {
        super(codigoPedido, cliente, fechaEntrega, horarioEntrega, modalidad, estado);
        this.kilos = kilos;
        this.variedad = variedad;
    }

    @Override
    public double calcularPrecio() {
        double precioKilo = "INTEGRAL".equals(variedad) ? 1600.0 : 1400.0;
        double recargoDespacho = "DESPACHO".equals(getModalidad()) ? 4000.0 : 0.0;
        double total = (kilos * precioKilo) + recargoDespacho;
        setPrecioTotal(total);
        return total;
    }

    public double getKilos() { return kilos; }
    public void setKilos(double kilos) { this.kilos = kilos; }
    public String getVariedad() { return variedad; }
    public void setVariedad(String variedad) { this.variedad = variedad; }
}