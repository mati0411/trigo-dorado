package com.trigodorado.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private static final String URL = System.getenv()
            .getOrDefault("TRIGO_DB_URL",
                    "jdbc:oracle:thin:@localhost:1521/FREEPDB1");

    private static final String USUARIO = System.getenv()
            .getOrDefault("TRIGO_DB_USER", "trigo_dorado");

    public static Connection obtenerConexion() throws SQLException {

        String clave = System.getenv("TRIGO_DB_PASSWORD");

        if (clave == null || clave.isBlank()) {
            throw new SQLException(
                    "Debe configurar la variable TRIGO_DB_PASSWORD.");
        }

        return DriverManager.getConnection(URL, USUARIO, clave);
    }
}