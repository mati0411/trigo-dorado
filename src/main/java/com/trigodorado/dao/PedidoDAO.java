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

public class PedidoDAO implements IPedidoDAO {

public String generarCodigo(String tipo) throws SQLException {

    String prefijo = switch (tipo) {
        case "TORTA" -> "TDT";
        case "PAN" -> "TDP";
        case "COCTEL" -> "TDC";
        default -> throw new IllegalArgumentException(
                "Tipo de pedido no valido.");
    };

    String sql = "SELECT SEQ_PEDIDOS.NEXTVAL FROM DUAL";

    try (Connection conn = ConexionBD.obtenerConexion();
         PreparedStatement ps = conn.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        if (rs.next()) {
            long numero = rs.getLong(1);

            if (numero > 99999) {
                throw new SQLException(
                        "Limite de identificadores alcanzado.");
            }

            return prefijo + String.format(
                    java.util.Locale.ROOT, "%05d", numero);
        }
    }

    throw new SQLException(
            "No se pudo generar el codigo del pedido.");
}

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
    
        public boolean editarPedido(Pedido pedido) throws SQLException {

        String sql = """
            UPDATE PEDIDOS
            SET ID_CLIENTE = ?,
                FECHA_ENTREGA = ?,
                HORARIO_ENTREGA = ?,
                MODALIDAD = ?,
                PRECIO_TOTAL = ?
            WHERE CODIGO_PEDIDO = ?
              AND TIPO_PEDIDO = ?
              AND ESTADO <> 'DESPACHADO'
            """;

        try (Connection conn = ConexionBD.obtenerConexion()) {

            conn.setAutoCommit(false);

            try {

                double total = pedido.calcularPrecio();

                try (PreparedStatement ps =
                        conn.prepareStatement(sql)) {

                    ps.setInt(1, pedido.getCliente().getIdCliente());
                    ps.setDate(2, Date.valueOf(pedido.getFechaEntrega()));
                    ps.setString(3, pedido.getHorarioEntrega());
                    ps.setString(4, pedido.getModalidad());
                    ps.setDouble(5, total);
                    ps.setString(6, pedido.getCodigoPedido());
                    ps.setString(7, obtenerTipoPedido(pedido));

                    if (ps.executeUpdate() == 0) {
                        conn.rollback();
                        return false;
                    }
                }

                String tabla = switch (obtenerTipoPedido(pedido)) {
                    case "TORTA" -> "PEDIDOS_TORTA";
                    case "PAN" -> "PEDIDOS_PAN";
                    case "COCTEL" -> "PEDIDOS_COCTEL";
                    default -> throw new SQLException(
                            "Tipo de pedido no valido.");
                };

                String sqlDetalle = "DELETE FROM " + tabla
                        + " WHERE CODIGO_PEDIDO = ?";

                try (PreparedStatement ps =
                        conn.prepareStatement(sqlDetalle)) {

                    ps.setString(1, pedido.getCodigoPedido());
                    ps.executeUpdate();
                }

                insertarDetalle(conn, pedido);

                conn.commit();
                return true;

            } catch (SQLException | RuntimeException e) {

                conn.rollback();
                throw e;
            }
        }
    }
 
        public boolean actualizarEstado(String codigoPedido,
            String nuevoEstado) throws SQLException {

        String estadoAnterior = switch (nuevoEstado) {
            case "EN_PREPARACION" -> "RECIBIDO";
            case "LISTO" -> "EN_PREPARACION";
            case "DESPACHADO" -> "LISTO";
            default -> throw new IllegalArgumentException(
                    "Transicion de estado no permitida.");
        };

        String sql = """
            UPDATE PEDIDOS
            SET ESTADO = ?
            WHERE CODIGO_PEDIDO = ?
              AND ESTADO = ?
            """;

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nuevoEstado);
            ps.setString(2, codigoPedido);
            ps.setString(3, estadoAnterior);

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
    
        public List<Pedido> listarPedidos() throws SQLException {

        List<Pedido> pedidos = new ArrayList<>();

        String sql = """
            SELECT p.*, c.RUT, c.NOMBRE_RAZON_SOCIAL,
                   c.TELEFONO,
                   t.PORCIONES, t.PISOS,
                   t.PERSONALIZACION AS PERSONALIZACION_TORTA,
                   pan.KILOS, pan.VARIEDAD,
                   co.UNIDADES, co.TIPO_COCTEL,
                   co.PERSONALIZACION AS PERSONALIZACION_COCTEL
            FROM PEDIDOS p
            JOIN CLIENTES c
                ON p.ID_CLIENTE = c.ID_CLIENTE
            LEFT JOIN PEDIDOS_TORTA t
                ON p.CODIGO_PEDIDO = t.CODIGO_PEDIDO
            LEFT JOIN PEDIDOS_PAN pan
                ON p.CODIGO_PEDIDO = pan.CODIGO_PEDIDO
            LEFT JOIN PEDIDOS_COCTEL co
                ON p.CODIGO_PEDIDO = co.CODIGO_PEDIDO
            ORDER BY p.CODIGO_PEDIDO
            """;

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                com.trigodorado.model.Cliente cliente =
                    new com.trigodorado.model.Cliente(
                        rs.getInt("ID_CLIENTE"),
                        rs.getString("RUT"),
                        rs.getString("NOMBRE_RAZON_SOCIAL"),
                        rs.getString("TELEFONO")
                    );

                String codigo = rs.getString("CODIGO_PEDIDO");

                java.time.LocalDate fecha =
                    rs.getDate("FECHA_ENTREGA").toLocalDate();

                String horario = rs.getString("HORARIO_ENTREGA");
                String modalidad = rs.getString("MODALIDAD");
                String estado = rs.getString("ESTADO");

                Pedido pedido = switch (
                        rs.getString("TIPO_PEDIDO")) {

                    case "TORTA" -> new Torta(
                        codigo, cliente, fecha,
                        horario, modalidad, estado,
                        rs.getInt("PORCIONES"),
                        rs.getInt("PISOS"),
                        rs.getString("PERSONALIZACION_TORTA")
                    );

                    case "PAN" -> new PanPorMayor(
                        codigo, cliente, fecha,
                        horario, modalidad, estado,
                        rs.getDouble("KILOS"),
                        rs.getString("VARIEDAD")
                    );

                    case "COCTEL" -> new Coctel(
                        codigo, cliente, fecha,
                        horario, modalidad, estado,
                        rs.getInt("UNIDADES"),
                        rs.getString("TIPO_COCTEL"),
                        rs.getString("PERSONALIZACION_COCTEL")
                    );

                    default -> throw new SQLException(
                        "Tipo de pedido desconocido.");
                };

                pedido.setPrecioTotal(
                    rs.getDouble("PRECIO_TOTAL")
                );

                pedidos.add(pedido);
            }
        }

        return pedidos;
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