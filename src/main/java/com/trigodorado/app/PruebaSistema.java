package com.trigodorado.app;

import com.trigodorado.model.Cliente;
import com.trigodorado.model.Pedido;
import com.trigodorado.model.Torta;
import com.trigodorado.model.PanPorMayor;
import com.trigodorado.model.Coctel;
import com.trigodorado.repository.PedidoRepository;

import java.time.LocalDate;

public class PruebaSistema {

    private static void comprobar(boolean resultado, String mensaje) {

        if (!resultado) {
            throw new IllegalStateException(mensaje);
        }

        System.out.println("[OK] " + mensaje);
    }

    public static void main(String[] args) throws Exception {

        PedidoRepository repository = new PedidoRepository();

        System.out.println("=== PRUEBAS TRIGO DORADO ===");

        Cliente cliente = repository.obtenerOCrearCliente(
                new Cliente(
                        "12.345.678-5",
                        "Cliente de prueba",
                        "912345678"
                )
        );

        comprobar(cliente.getIdCliente() > 0,
                "Cliente registrado o recuperado");

        Torta torta = new Torta(
                null, cliente,
                LocalDate.now().plusDays(2),
                "TARDE", "DESPACHO", "RECIBIDO",
                20, 2, "Feliz cumpleanos"
        );

        PanPorMayor pan = new PanPorMayor(
                null, cliente,
                LocalDate.now().plusDays(1),
                "MANANA", "RETIRO", "RECIBIDO",
                15.0, "INTEGRAL"
        );

        Coctel coctel = new Coctel(
                null, cliente,
                LocalDate.now().plusDays(3),
                "TARDE", "DESPACHO", "RECIBIDO",
                50, "MIXTO", "Evento empresa"
        );

        comprobar(repository.registrarPedido(torta),
                "Registro torta: " + torta.getCodigoPedido());

        comprobar(repository.registrarPedido(pan),
                "Registro pan: " + pan.getCodigoPedido());

        comprobar(repository.registrarPedido(coctel),
                "Registro coctel: " + coctel.getCodigoPedido());

        comprobar(torta.getPrecioTotal() == 41000,
                "Precio torta: $41000");

        comprobar(pan.getPrecioTotal() == 39000,
                "Precio pan: $39000");

        comprobar(coctel.getPrecioTotal() == 35000,
                "Precio coctel: $35000");

        System.out.println("\n=== PRUEBA DE EDICION ===");

        pan.setKilos(20.0);

        comprobar(repository.editarPedido(pan),
                "Pedido de pan actualizado");

        comprobar(pan.getPrecioTotal() == 52000,
                "Nuevo precio pan: $52000");

        System.out.println("\n=== PRUEBA DE ESTADOS ===");

        comprobar(repository.avanzarEstadoPedido(torta),
                "Torta en preparacion");

        comprobar(repository.avanzarEstadoPedido(torta),
                "Torta lista");

        comprobar(repository.avanzarEstadoPedido(torta),
                "Torta despachada");

        boolean bloqueado = false;

        try {
            repository.eliminarPedido(torta);
        } catch (IllegalStateException e) {
            bloqueado = true;
        }

        comprobar(bloqueado,
                "Eliminacion de pedido despachado bloqueada");

        bloqueado = false;

        try {
            repository.editarPedido(torta);
        } catch (IllegalStateException e) {
            bloqueado = true;
        }

        comprobar(bloqueado,
                "Edicion de pedido despachado bloqueada");

        System.out.println("\n=== PRUEBA DE ELIMINACION ===");

        comprobar(repository.eliminarPedido(coctel),
                "Pedido de coctel eliminado");

        System.out.println("\n=== VERIFICACION EN ORACLE ===");

        var pedidos = repository.listarPedidos();

        comprobar(pedidos.stream().anyMatch(p ->
                p.getCodigoPedido().equals(torta.getCodigoPedido())
                && "DESPACHADO".equals(p.getEstado())
                && p.getPrecioTotal() == 41000),
                "Estado y precio de torta persistidos");

        comprobar(pedidos.stream().anyMatch(p ->
                p.getCodigoPedido().equals(pan.getCodigoPedido())
                && p instanceof PanPorMayor
                && ((PanPorMayor) p).getKilos() == 20.0
                && p.getPrecioTotal() == 52000),
                "Edicion de pan persistida");

        comprobar(pedidos.stream().noneMatch(p ->
                p.getCodigoPedido().equals(coctel.getCodigoPedido())),
                "Eliminacion de coctel confirmada");

        double total = 0;

        for (Pedido pedido : pedidos) {

            System.out.println(
                    pedido.getCodigoPedido()
                    + " | "
                    + pedido.getCliente().getNombreRazonSocial()
                    + " | "
                    + pedido.getEstado()
                    + " | $"
                    + pedido.getPrecioTotal()
            );

            total += pedido.getPrecioTotal();
        }

        System.out.println("\nTotal pedidos: " + pedidos.size());
        System.out.println("Monto total: $" + total);

        System.out.println("\n=== TODAS LAS PRUEBAS EXITOSAS ===");
    }
}