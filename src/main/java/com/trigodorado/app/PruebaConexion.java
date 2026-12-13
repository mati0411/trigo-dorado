package com.trigodorado.app;

import com.trigodorado.config.ConexionBD;
import java.sql.Connection;

public class PruebaConexion {
    public static void main(String[] args) {
        try (Connection conn = ConexionBD.obtenerConexion()) {
            System.out.println("CONEXION EXITOSA A ORACLE TRIGO DORADO");
        } catch (Exception e) {
            System.out.println("ERROR DE CONEXION: " + e.getMessage());
            e.printStackTrace();
        }
    }
}