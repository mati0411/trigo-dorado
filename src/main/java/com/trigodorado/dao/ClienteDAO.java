package com.trigodorado.dao;

import com.trigodorado.config.ConexionBD;
import com.trigodorado.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO implements IClienteDAO {

    public boolean insertar(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO CLIENTES (RUT, NOMBRE_RAZON_SOCIAL, TELEFONO) VALUES (?, ?, ?)";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreRazonSocial());
            ps.setString(3, cliente.getTelefono());
            return ps.executeUpdate() > 0;
        }
    }

    public Cliente buscarPorRut(String rut) throws SQLException {
        String sql = "SELECT ID_CLIENTE, RUT, NOMBRE_RAZON_SOCIAL, TELEFONO FROM CLIENTES WHERE RUT = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Cliente(
                            rs.getInt("ID_CLIENTE"),
                            rs.getString("RUT"),
                            rs.getString("NOMBRE_RAZON_SOCIAL"),
                            rs.getString("TELEFONO")
                    );
                }
            }
        }
        return null;
    }

    public List<Cliente> listarTodos() throws SQLException {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT ID_CLIENTE, RUT, NOMBRE_RAZON_SOCIAL, TELEFONO FROM CLIENTES ORDER BY ID_CLIENTE";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clientes.add(new Cliente(
                        rs.getInt("ID_CLIENTE"),
                        rs.getString("RUT"),
                        rs.getString("NOMBRE_RAZON_SOCIAL"),
                        rs.getString("TELEFONO")
                ));
            }
        }
        return clientes;
    }
}