package com.trigodorado.model;

import java.time.LocalDate;

public class Coctel extends Pedido implements Personalizable {
    private int unidades;
    private String tipoCoctel;
    private String personalizacion;

    public Coctel() {
        super();
    }

    public Coctel(String codigoPedido, Cliente cliente, LocalDate fechaEntrega,
                  String horarioEntrega, String modalidad, String estado,
                  int unidades, String tipoCoctel, String personalizacion) {
        super(codigoPedido, cliente, fechaEntrega, horarioEntrega, modalidad, estado);
        this.unidades = unidades;
        this.tipoCoctel = tipoCoctel;
        this.personalizacion = personalizacion;
    }

    @Override
    public double calcularCostoPersonalizacion() {
        return (personalizacion != null && !personalizacion.isBlank()) ? 6000.0 : 0.0;
    }

    @Override
    public double calcularPrecio() {
        double precioUnidad = "MIXTO".equals(tipoCoctel) ? 850.0 : 750.0;
        double recargoDespacho = "DESPACHO".equals(getModalidad()) ? 4500.0 : 0.0;
        double total = (unidades * precioUnidad) + calcularCostoPersonalizacion() + recargoDespacho;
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

    public int getUnidades() { return unidades; }
    public void setUnidades(int unidades) { this.unidades = unidades; }
    public String getTipoCoctel() { return tipoCoctel; }
    public void setTipoCoctel(String tipoCoctel) { this.tipoCoctel = tipoCoctel; }
}