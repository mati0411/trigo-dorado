package com.trigodorado.model;

public class Cliente {
    private int idCliente;
    private String rut;
    private String nombreRazonSocial;
    private String telefono;

    public Cliente() {
    }

    public Cliente(int idCliente, String rut, String nombreRazonSocial, String telefono) {

        this.idCliente = idCliente;
        this.rut = rut;
        this.nombreRazonSocial = nombreRazonSocial;
        this.telefono = telefono;
    }
    public Cliente(String rut, String nombreRazonSocial, String telefono) {
        this.rut = rut;
        this.nombreRazonSocial = nombreRazonSocial;
        this.telefono = telefono;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        this.rut = rut;
    }

    public String getNombreRazonSocial() {
        return nombreRazonSocial;
    }

    public void setNombreRazonSocial(String nombreRazonSocial) {
        this.nombreRazonSocial = nombreRazonSocial;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }
}