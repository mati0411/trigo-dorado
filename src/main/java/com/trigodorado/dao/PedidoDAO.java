package com.trigodorado.dao;

import com.trigodorado.config.ConexionBD;
import com.trigodorado.model.Coctel;
import com.trigodorado.model.PanPorMayor;
import com.trigodorado.model.Pedido;
import com.trigodorado.model.Torta;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAO {

    public boolean registrarPedido(Pedido pedido) throws SQLException {
        String sqlPedido = "INSERT INTO PEDIDOS (CODIGO_PEDIDO, ID_CLIENTE, FECHA_ENTREGA, HORARIO_ENTREGA, MODALIDAD, ESTADO, TIPO_PEDIDO, PRECIO_TOTAL) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.obtenerConexion()) {
            conn.setAutoCommit(false);
            try {
                String tipoPedido = obtenerTipoPedido(pedido);
                double total = pedido.calcularPrecio();

                try (PreparedStatement ps = conn.prepareStatement(sqlPedido)) {
                    ps.setString(1, pedido.getCodigoPedido());
                    ps.setInt(2, pedido.getCliente().getIdCliente());
                    ps.setDate(3, Date.valueOf(pedido.getFechaEntrega()));
                    ps.setString(4, pedido.getHorarioEntrega());
                    ps.setString(5, pedido.getModalidad());
                    ps.setString(6, pedido.getEstado());
                    ps.setString(7, tipoPedido);
                    ps.setDouble(8, total);
                    ps.executeUpdate();
                }

                insertarDetalle(conn, pedido);
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private String obtenerTipoPedido(Pedido pedido) {
        if (pedido instanceof Torta) return "TORTA";
        if (pedido instanceof PanPorMayor) return "PAN";
        if (pedido instanceof Coctel) return "COCTEL";
        throw new IllegalArgumentException("Tipo de pedido no soportado");
    }

    private void insertarDetalle(Connection conn, Pedido pedido) throws SQLException {
        if (pedido instanceof Torta torta) {
            String sql = "INSERT INTO PEDIDOS_TORTA (CODIGO_PEDIDO, PORCIONES, PISOS, PERSONALIZACION) VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, torta.getCodigoPedido());
                ps.setInt(2, torta.getPorciones());
                ps.setInt(3, torta.getPisos());
                ps.setString(4, torta.getPersonalizacion());
                ps.executeUpdate();
            }
        } else if (pedido instanceof PanPorMayor pan) {
            String sql = "INSERT INTO PEDIDOS_PAN (CODIGO_PEDIDO, KILOS, VARIEDAD) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, pan.getCodigoPedido());
                ps.setDouble(2, pan.getKilos());
                ps.setString(3, pan.getVariedad());
                ps.executeUpdate();
            }
        } else if (pedido instanceof Coctel coctel) {
            String sql = "INSERT INTO PEDIDOS_COCTEL (CODIGO_PEDIDO, UNIDADES, TIPO_COCTEL, PERSONALIZACION) VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, coctel.getCodigoPedido());
                ps.setInt(2, coctel.getUnidades());
                ps.setString(3, coctel.getTipoCoctel());
                ps.setString(4, coctel.getPersonalizacion());
                ps.executeUpdate();
            }
        }
    }

    public boolean actualizarEstado(String codigoPedido, String nuevoEstado) throws SQLException {
        String sql = "UPDATE PEDIDOS SET ESTADO = ? WHERE CODIGO_PEDIDO = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado);
            ps.setString(2, codigoPedido);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminarPedido(String codigoPedido) throws SQLException {
        String sql = "DELETE FROM PEDIDOS WHERE CODIGO_PEDIDO = ? AND ESTADO <> 'DESPACHADO'";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigoPedido);
            return ps.executeUpdate() > 0;
        }
    }

    public List<String> listarResumenPedidos() throws SQLException {
        List<String> lista = new ArrayList<>();
        String sql = "SELECT p.CODIGO_PEDIDO, c.NOMBRE_RAZON_SOCIAL, p.TIPO_PEDIDO, p.FECHA_ENTREGA, p.HORARIO_ENTREGA, p.MODALIDAD, p.ESTADO, p.PRECIO_TOTAL " +
                "FROM PEDIDOS p JOIN CLIENTES c ON p.ID_CLIENTE = c.ID_CLIENTE " +
                "ORDER BY p.FECHA_ENTREGA, p.HORARIO_ENTREGA";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String fila = String.format("%s | Cliente: %s | Tipo: %s | Entrega: %s (%s) | %s | Estado: %s | Total: $%.0f",
                        rs.getString("CODIGO_PEDIDO"),
                        rs.getString("NOMBRE_RAZON_SOCIAL"),
                        rs.getString("TIPO_PEDIDO"),
                        rs.getDate("FECHA_ENTREGA"),
                        rs.getString("HORARIO_ENTREGA"),
                        rs.getString("MODALIDAD"),
                        rs.getString("ESTADO"),
                        rs.getDouble("PRECIO_TOTAL"));
                lista.add(fila);
            }
        }
        return lista;
    }
}