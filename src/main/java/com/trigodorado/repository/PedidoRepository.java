package com.trigodorado.repository;

import com.trigodorado.model.Cliente;
import com.trigodorado.model.Pedido;
import com.trigodorado.service.PedidoService;

import java.sql.SQLException;
import java.util.List;

public class PedidoRepository {

    private final PedidoService servicio;

    public PedidoRepository() {
        this.servicio = new PedidoService();
    }

    public List<Pedido> listarPedidos() throws SQLException {
        return servicio.listarPedidos();
    }

    public List<Cliente> listarClientes() throws SQLException {
        return servicio.listarClientes();
    }

    public Cliente obtenerOCrearCliente(Cliente cliente)
            throws SQLException {
        return servicio.obtenerOCrearCliente(cliente);
    }

    public boolean registrarPedido(Pedido pedido)
            throws SQLException {
        return servicio.registrarPedido(pedido);
    }

    public boolean editarPedido(Pedido pedido)
            throws SQLException {
        return servicio.editarPedido(pedido);
    }

    public boolean eliminarPedido(Pedido pedido)
            throws SQLException {
        return servicio.eliminarPedido(pedido);
    }

    public boolean avanzarEstadoPedido(Pedido pedido)
            throws SQLException {
        return servicio.avanzarEstadoPedido(pedido);
    }
}