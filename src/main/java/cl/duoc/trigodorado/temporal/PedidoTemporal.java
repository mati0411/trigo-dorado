package cl.duoc.trigodorado.temporal;

import java.time.LocalDate;

public class PedidoTemporal {

    private String identificador;
    private String tipo;
    private String cliente;
    private String rut;
    private String estado;
    private int precio;

    private LocalDate fechaEntrega;
    private String horario;
    private String modalidad;
    private String telefono;

    private int porciones;
    private int pisos;
    private String decoracion;

    private int kilos;
    private String variedadPan;

    private int unidades;
    private String tipoCoctel;
    private String sabor;

    public PedidoTemporal(String identificador, String tipo,
            String cliente, String rut, String estado, int precio) {

        this.identificador = identificador;
        this.tipo = tipo;
        this.cliente = cliente;
        this.rut = rut;
        this.estado = estado;
        this.precio = precio;
    }

    public String getIdentificador() {
        return identificador;
    }

    public String getTipo() {
        return tipo;
    }

    public String getCliente() {
        return cliente;
    }

    public String getRut() {
        return rut;
    }

    public String getEstado() {
        return estado;
    }

    public int getPrecio() {
        return precio;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public LocalDate getFechaEntrega() {
        return fechaEntrega;
    }

    public void setFechaEntrega(LocalDate fechaEntrega) {
        this.fechaEntrega = fechaEntrega;
    }

    public String getHorario() {
        return horario;
    }

    public void setHorario(String horario) {
        this.horario = horario;
    }

    public String getModalidad() {
        return modalidad;
    }

    public void setModalidad(String modalidad) {
        this.modalidad = modalidad;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public int getPorciones() {
        return porciones;
    }

    public void setPorciones(int porciones) {
        this.porciones = porciones;
    }

    public int getPisos() {
        return pisos;
    }

    public void setPisos(int pisos) {
        this.pisos = pisos;
    }

    public String getDecoracion() {
        return decoracion;
    }

    public void setDecoracion(String decoracion) {
        this.decoracion = decoracion;
    }

    public int getKilos() {
        return kilos;
    }

    public void setKilos(int kilos) {
        this.kilos = kilos;
    }

    public String getVariedadPan() {
        return variedadPan;
    }

    public void setVariedadPan(String variedadPan) {
        this.variedadPan = variedadPan;
    }

    public int getUnidades() {
        return unidades;
    }

    public void setUnidades(int unidades) {
        this.unidades = unidades;
    }

    public String getTipoCoctel() {
        return tipoCoctel;
    }

    public void setTipoCoctel(String tipoCoctel) {
        this.tipoCoctel = tipoCoctel;
    }

    public String getSabor() {
        return sabor;
    }

    public void setSabor(String sabor) {
        this.sabor = sabor;
    }
}
