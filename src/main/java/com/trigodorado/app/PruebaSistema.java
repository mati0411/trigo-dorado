package com.trigodorado.app;

import com.trigodorado.model.Cliente;
import com.trigodorado.model.Coctel;
import com.trigodorado.model.PanPorMayor;
import com.trigodorado.model.Torta;
import com.trigodorado.service.PedidoService;

import java.time.LocalDate;

public class PruebaSistema {
    public static void main(String[] args) {
        PedidoService service = new PedidoService();
        try {
            Cliente cliente = service.obtenerOCrearCliente(
                    new Cliente("18.456.789-2", "Daniel Rios", "988776655")
            );

            Torta torta = new Torta(
                    "TDT00001", cliente, LocalDate.now().plusDays(2),
                    "TARDE", "DESPACHO", "RECIBIDO",
                    20, 2, "Feliz cumpleanos"
            );

            PanPorMayor pan = new PanPorMayor(
                    "TDP00001", cliente, LocalDate.now().plusDays(1),
                    "MANANA", "RETIRO", "RECIBIDO",
                    15.0, "INTEGRAL"
            );

            Coctel coctel = new Coctel(
                    "TDC00001", cliente, LocalDate.now().plusDays(3),
                    "TARDE", "DESPACHO", "RECIBIDO",
                    50, "MIXTO", "Evento empresa"
            );

            service.registrarPedido(torta);
            service.registrarPedido(pan);
            service.registrarPedido(coctel);

            System.out.println("=== PEDIDOS EN ORACLE ===");
            for (String linea : service.listarResumenPedidos()) {
                System.out.println(linea);
            }
        } catch (Exception e) {
            System.out.println("ERROR: " + e.getMessage());
            e.printStackTrace();
        }
    }
}