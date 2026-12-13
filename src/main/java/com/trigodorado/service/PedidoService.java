package com.trigodorado.service;

import com.trigodorado.dao.ClienteDAO;
import com.trigodorado.dao.PedidoDAO;
import com.trigodorado.dao.IClienteDAO;
import com.trigodorado.dao.IPedidoDAO;
import com.trigodorado.model.Cliente;
import com.trigodorado.model.Pedido;
import com.trigodorado.model.Torta;
import com.trigodorado.model.PanPorMayor;
import com.trigodorado.model.Coctel;

import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.time.LocalDate;

public class PedidoService {

    private final IClienteDAO clienteDAO;
    private final IPedidoDAO pedidoDAO;

    public PedidoService() {
        this.clienteDAO = new ClienteDAO();
        this.pedidoDAO = new PedidoDAO();
    }

    public Cliente obtenerOCrearCliente(Cliente cliente)
            throws SQLException {

        if (cliente == null || cliente.getRut() == null
                || cliente.getRut().isBlank()) {
            throw new IllegalArgumentException(
                    "El RUT del cliente es obligatorio.");
        }

        String rut = cliente.getRut().trim()
                .replace(".", "")
                .toUpperCase(Locale.ROOT);

        cliente.setRut(rut);

        Cliente existente = clienteDAO.buscarPorRut(rut);

        if (existente != null) {
            return existente;
        }

        if (cliente.getNombreRazonSocial() == null
                || cliente.getNombreRazonSocial().isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre del cliente es obligatorio.");
        }

        if (cliente.getTelefono() == null
                || !cliente.getTelefono().matches("[0-9]{9}")) {
            throw new IllegalArgumentException(
                    "El telefono debe tener 9 digitos.");
        }

        clienteDAO.insertar(cliente);

        Cliente creado = clienteDAO.buscarPorRut(rut);

        if (creado == null) {
            throw new SQLException(
                    "No se pudo recuperar el cliente registrado.");
        }

        return creado;
    }

    public List<Cliente> listarClientes() throws SQLException {
        return clienteDAO.listarTodos();
    }

    public List<Pedido> listarPedidos() throws SQLException {
        return pedidoDAO.listarPedidos();
    }

    private String obtenerTipo(Pedido pedido) {

        if (pedido instanceof Torta) {
            return "TORTA";
        }

        if (pedido instanceof PanPorMayor) {
            return "PAN";
        }

        if (pedido instanceof Coctel) {
            return "COCTEL";
        }

        throw new IllegalArgumentException(
                "Tipo de pedido no valido.");
    }

    private void validarPedido(Pedido pedido) {

        if (pedido == null) {
            throw new IllegalArgumentException(
                    "El pedido no puede ser nulo.");
        }

        if (pedido.getCliente() == null
                || pedido.getCliente().getIdCliente() <= 0) {
            throw new IllegalArgumentException(
                    "Debe seleccionar un cliente registrado.");
        }

        if (pedido.getFechaEntrega() == null
                || pedido.getFechaEntrega().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "La fecha de entrega no puede ser anterior a hoy.");
        }

        if (!"RETIRO".equals(pedido.getModalidad())
                && !"DESPACHO".equals(pedido.getModalidad())) {
            throw new IllegalArgumentException(
                    "Modalidad de entrega no valida.");
        }

        if (pedido.getHorarioEntrega() == null
                || pedido.getHorarioEntrega().isBlank()) {
            throw new IllegalArgumentException(
                    "Debe seleccionar un horario.");
        }

        if (pedido instanceof Torta torta) {

            if (torta.getPorciones() < 8
                    || torta.getPorciones() > 60
                    || torta.getPisos() < 1
                    || torta.getPisos() > 4) {
                throw new IllegalArgumentException(
                        "Porciones o pisos fuera del rango permitido.");
            }

        } else if (pedido instanceof PanPorMayor pan) {

            if (!Double.isFinite(pan.getKilos())
                    || pan.getKilos() < 5
                    || pan.getKilos() > 200) {
                throw new IllegalArgumentException(
                        "El pan debe tener entre 5 y 200 kilos.");
            }

            String variedad = pan.getVariedad();

            if (!"MARRAQUETA".equals(variedad)
                    && !"HALLULLA".equals(variedad)
                    && !"INTEGRAL".equals(variedad)) {
                throw new IllegalArgumentException(
                        "Variedad de pan no valida.");
            }

        } else if (pedido instanceof Coctel coctel) {

            if (coctel.getUnidades() < 24
                    || coctel.getUnidades() > 500) {
                throw new IllegalArgumentException(
                        "El coctel debe tener entre 24 y 500 unidades.");
            }

            String tipo = coctel.getTipoCoctel();

            if (!"DULCE".equals(tipo)
                    && !"SALADO".equals(tipo)
                    && !"MIXTO".equals(tipo)) {
                throw new IllegalArgumentException(
                        "Tipo de coctel no valido.");
            }

        } else {
            throw new IllegalArgumentException(
                    "Tipo de pedido no valido.");
        }
    }

    public boolean registrarPedido(Pedido pedido)
            throws SQLException {

        validarPedido(pedido);

        pedido.setCodigoPedido(
                pedidoDAO.generarCodigo(obtenerTipo(pedido))
        );

        pedido.setEstado("RECIBIDO");

        return pedidoDAO.registrarPedido(pedido);
    }

    public boolean editarPedido(Pedido pedido)
            throws SQLException {

        validarPedido(pedido);

        if (!pedido.puedeModificarOEliminar()) {
            throw new IllegalStateException(
                    "No se puede editar un pedido despachado.");
        }

        return pedidoDAO.editarPedido(pedido);
    }

    public boolean avanzarEstadoPedido(Pedido pedido)
            throws SQLException {

        if (pedido == null) {
            throw new IllegalArgumentException(
                    "El pedido no puede ser nulo.");
        }

        String estadoAnterior = pedido.getEstado();

        pedido.avanzarEstado();

        try {

            boolean actualizado = pedidoDAO.actualizarEstado(
                    pedido.getCodigoPedido(),
                    pedido.getEstado()
            );

            if (!actualizado) {
                pedido.setEstado(estadoAnterior);
            }

            return actualizado;

        } catch (SQLException | RuntimeException e) {

            pedido.setEstado(estadoAnterior);
            throw e;
        }
    }

    public boolean eliminarPedido(Pedido pedido)
            throws SQLException {

        if (pedido == null) {
            throw new IllegalArgumentException(
                    "El pedido no puede ser nulo.");
        }

        if (!pedido.puedeModificarOEliminar()) {
            throw new IllegalStateException(
                    "No se puede eliminar un pedido despachado.");
        }

        return pedidoDAO.eliminarPedido(
                pedido.getCodigoPedido()
        );
    }

    public List<String> listarResumenPedidos()
            throws SQLException {

        return pedidoDAO.listarResumenPedidos();
    }
}