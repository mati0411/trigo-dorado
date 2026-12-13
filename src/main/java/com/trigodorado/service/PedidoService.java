package com.trigodorado.service;

import com.trigodorado.dao.ClienteDAO;
import com.trigodorado.dao.PedidoDAO;
import com.trigodorado.model.Cliente;
import com.trigodorado.model.Pedido;

import java.sql.SQLException;
import java.util.List;

public class PedidoService {
    private final ClienteDAO clienteDAO;
    private final PedidoDAO pedidoDAO;

    public PedidoService() {
        this.clienteDAO = new ClienteDAO();
        this.pedidoDAO = new PedidoDAO();
    }

    public Cliente obtenerOCrearCliente(Cliente cliente) throws SQLException {
        if (cliente == null || cliente.getRut() == null || cliente.getRut().isBlank()) {
            throw new IllegalArgumentException("El RUT del cliente es obligatorio.");
        }
        Cliente existente = clienteDAO.buscarPorRut(cliente.getRut().trim());
        if (existente != null) {
            return existente;
        }
        clienteDAO.insertar(cliente);
        Cliente creado = clienteDAO.buscarPorRut(cliente.getRut().trim());
        if (creado == null) {
            throw new SQLException("No se pudo recuperar el cliente recién registrado.");
        }
        return creado;
    }

    public boolean registrarPedido(Pedido pedido) throws SQLException {
        if (pedido == null) {
            throw new IllegalArgumentException("El pedido no puede ser nulo.");
        }
        if (pedido.getCodigoPedido() == null || pedido.getCodigoPedido().isBlank()) {
            throw new IllegalArgumentException("El código de pedido es obligatorio.");
        }
        if (pedido.getCliente() == null || pedido.getCliente().getIdCliente() <= 0) {
            throw new IllegalArgumentException("El pedido debe tener un cliente válido registrado en BD.");
        }
        if (pedido.getFechaEntrega() == null) {
            throw new IllegalArgumentException("La fecha de entrega es obligatoria.");
        }
        pedido.calcularPrecio();
        return pedidoDAO.registrarPedido(pedido);
    }

    public boolean avanzarEstadoPedido(Pedido pedido) throws SQLException {
        if (pedido == null) {
            throw new IllegalArgumentException("El pedido no puede ser nulo.");
        }
        pedido.avanzarEstado();
        return pedidoDAO.actualizarEstado(pedido.getCodigoPedido(), pedido.getEstado());
    }

    public boolean eliminarPedido(Pedido pedido) throws SQLException {
        if (pedido == null) {
            throw new IllegalArgumentException("El pedido no puede ser nulo.");
        }
        if (!pedido.puedeModificarOEliminar()) {
            throw new IllegalStateException("No se puede eliminar un pedido en estado DESPACHADO.");
        }
        return pedidoDAO.eliminarPedido(pedido.getCodigoPedido());
    }

    public List<String> listarResumenPedidos() throws SQLException {
        return pedidoDAO.listarResumenPedidos();
    }
}