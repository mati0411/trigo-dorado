package com.trigodorado.dao;

import com.trigodorado.model.Pedido;
import java.sql.SQLException;
import java.util.List;

public interface IPedidoDAO {

    String generarCodigo(String tipo) throws SQLException;

    boolean registrarPedido(Pedido pedido) throws SQLException;

    List<Pedido> listarPedidos() throws SQLException;

    boolean editarPedido(Pedido pedido) throws SQLException;

    boolean actualizarEstado(String codigoPedido,
            String nuevoEstado) throws SQLException;

    boolean eliminarPedido(String codigoPedido) throws SQLException;

    List<String> listarResumenPedidos() throws SQLException;
}