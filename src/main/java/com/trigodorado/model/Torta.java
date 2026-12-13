package com.trigodorado.model;

import java.time.LocalDate;

public class Torta extends Pedido implements Personalizable {
    private int porciones;
    private int pisos;
    private String personalizacion;

    public Torta() {
        super();
    }

    public Torta(String codigoPedido, Cliente cliente, LocalDate fechaEntrega,
                 String horarioEntrega, String modalidad, String estado,
                 int porciones, int pisos, String personalizacion) {
        super(codigoPedido, cliente, fechaEntrega, horarioEntrega, modalidad, estado);
        this.porciones = porciones;
        this.pisos = pisos;
        this.personalizacion = personalizacion;
    }

    @Override
    public double calcularCostoPersonalizacion() {
        return (personalizacion != null && !personalizacion.isBlank()) ? 5000.0 : 0.0;
    }

    @Override
    public double calcularPrecio() {
        double basePorciones = porciones * 1200.0;
        double recargoPisos = (pisos > 1) ? (pisos - 1) * 4000.0 : 0.0;
        double recargoDespacho = "DESPACHO".equals(getModalidad()) ? 3500.0 : 0.0;
        double total = basePorciones + recargoPisos + calcularCostoPersonalizacion() + recargoDespacho;
        setPrecioTotal(total);
        return total;
    }

    @Override
    public String getPersonalizacion() {
        return personalizacion;
    }

    @Override
    public void setPersonalizacion(String personalizacion) {
        this.personalizacion = personalizacion;
    }

    public int getPorciones() { return porciones; }
    public void setPorciones(int porciones) { this.porciones = porciones; }
    public int getPisos() { return pisos; }
    public void setPisos(int pisos) { this.pisos = pisos; }
}