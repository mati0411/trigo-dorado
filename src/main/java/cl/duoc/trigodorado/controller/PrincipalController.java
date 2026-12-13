package cl.duoc.trigodorado.controller;

import cl.duoc.trigodorado.temporal.PedidoTemporal;
import java.io.IOException;
import java.text.NumberFormat;
import java.util.Locale;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class PrincipalController {

    @FXML
    private Label lblTotalPedidos, lblMontoTotal;

    @FXML
    private TextField txtBuscar;

    @FXML
    private TableView<PedidoTemporal> tablaPedidos;

    @FXML
    private TableColumn<PedidoTemporal, String> colId,
            colTipo, colCliente, colEstado, colPrecio;

    @FXML
    private Button btnLimpiar, btnNuevo, btnEditar,
            btnEliminar, btnAvanzarEstado;

    private final ObservableList<PedidoTemporal> pedidos
            = FXCollections.observableArrayList();

    private final NumberFormat formatoMoneda
            = NumberFormat.getCurrencyInstance(
                    Locale.forLanguageTag("es-CL"));

    @FXML
    public void initialize() {

        configurarTabla();
        cargarPedidosPrueba();
        configurarBuscador();
        actualizarIndicadores();

        btnLimpiar.setOnAction(event -> txtBuscar.clear());
        btnNuevo.setOnAction(event -> abrirFormulario());

        actualizarBotones();

        tablaPedidos.getSelectionModel()
                .selectedItemProperty().addListener(
                        (observable, anterior, seleccionado) -> {
                            actualizarBotones();
                        }
                );

        btnAvanzarEstado.setOnAction(event -> avanzarEstado());
        btnEliminar.setOnAction(event -> eliminarPedido());
        btnEditar.setOnAction(event -> editarPedido());
    }

    private void configurarTabla() {

        colId.setCellValueFactory(dato
                -> new SimpleStringProperty(
                        dato.getValue().getIdentificador()));

        colTipo.setCellValueFactory(dato
                -> new SimpleStringProperty(
                        dato.getValue().getTipo()));

        colCliente.setCellValueFactory(dato
                -> new SimpleStringProperty(
                        dato.getValue().getCliente()));

        colEstado.setCellValueFactory(dato
                -> new SimpleStringProperty(
                        dato.getValue().getEstado()));

        colPrecio.setCellValueFactory(dato
                -> new SimpleStringProperty(
                        formatoMoneda.format(
                                dato.getValue().getPrecio())));

        tablaPedidos.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    private void cargarPedidosPrueba() {

        PedidoTemporal torta = new PedidoTemporal(
                "TDT00001", "Torta",
                "Cliente de prueba 1", "11.111.111-1",
                "Recibido", 36000
        );

        torta.setFechaEntrega(java.time.LocalDate.now().plusDays(2));
        torta.setHorario("Mañana");
        torta.setModalidad("Despacho");
        torta.setTelefono("911111111");
        torta.setPorciones(20);
        torta.setPisos(2);
        torta.setDecoracion("Chocolate y frutillas");

        PedidoTemporal pan = new PedidoTemporal(
                "TDP00002", "Pan por mayor",
                "Cliente de prueba 2", "22.222.222-2",
                "En preparación", 69000
        );

        pan.setFechaEntrega(java.time.LocalDate.now().plusDays(3));
        pan.setHorario("Tarde");
        pan.setModalidad("Despacho");
        pan.setTelefono("922222222");
        pan.setKilos(25);
        pan.setVariedadPan("Integral");

        PedidoTemporal coctel = new PedidoTemporal(
                "TDC00003", "Cóctel",
                "Cliente de prueba 3", "33.333.333-3",
                "Listo", 29000
        );

        coctel.setFechaEntrega(java.time.LocalDate.now().plusDays(4));
        coctel.setHorario("Mañana");
        coctel.setModalidad("Despacho");
        coctel.setTelefono("933333333");
        coctel.setUnidades(50);
        coctel.setTipoCoctel("Mixto");
        coctel.setSabor("Variado");

        pedidos.addAll(torta, pan, coctel);
    }

    private void configurarBuscador() {

        FilteredList<PedidoTemporal> pedidosFiltrados
                = new FilteredList<>(pedidos, pedido -> true);

        txtBuscar.textProperty().addListener(
                (observable, anterior, nuevo) -> {

                    String busqueda = nuevo.trim().toLowerCase();

                    pedidosFiltrados.setPredicate(pedido -> {

                        if (busqueda.isEmpty()) {
                            return true;
                        }

                        return pedido.getIdentificador()
                                .toLowerCase().contains(busqueda)
                                || pedido.getCliente()
                                        .toLowerCase().contains(busqueda)
                                || pedido.getRut()
                                        .toLowerCase().contains(busqueda);
                    });
                }
        );

        tablaPedidos.setItems(pedidosFiltrados);
    }

    private void actualizarIndicadores() {

        long montoTotal = 0;

        for (PedidoTemporal pedido : pedidos) {
            montoTotal += pedido.getPrecio();
        }

        lblTotalPedidos.setText(
                String.valueOf(pedidos.size()));

        lblMontoTotal.setText(
                formatoMoneda.format(montoTotal));
    }

    private void abrirFormulario() {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/formulario.fxml")
            );

            Parent root = loader.load();
            FormularioController controlador = loader.getController();
            controlador.cargarClientesExistentes(pedidos);

            Stage ventana = new Stage();
            ventana.setTitle("Trigo Dorado - Registrar pedido");
            ventana.setScene(new Scene(root));
            ventana.initModality(Modality.WINDOW_MODAL);
            ventana.initOwner(btnNuevo.getScene().getWindow());
            ventana.setMinWidth(650);
            ventana.setMinHeight(600);
            ventana.showAndWait();

            PedidoTemporal nuevoPedido = controlador.getPedidoGuardado();

            if (nuevoPedido != null) {
                pedidos.add(nuevoPedido);
                txtBuscar.clear();
                actualizarIndicadores();
                actualizarBotones();
            }

        } catch (IOException e) {

            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Error");
            alerta.setHeaderText("No se pudo abrir el formulario");
            alerta.setContentText(e.getMessage());
            alerta.showAndWait();
        }
    }

    private void actualizarBotones() {

        PedidoTemporal seleccionado = tablaPedidos
                .getSelectionModel().getSelectedItem();

        boolean sinSeleccion = seleccionado == null;

        boolean despachado = !sinSeleccion
                && "Despachado".equals(seleccionado.getEstado());

        btnEditar.setDisable(sinSeleccion || despachado);
        btnEliminar.setDisable(sinSeleccion || despachado);
        btnAvanzarEstado.setDisable(sinSeleccion || despachado);
    }

    private void avanzarEstado() {

        PedidoTemporal seleccionado = tablaPedidos
                .getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            return;
        }

        switch (seleccionado.getEstado()) {

            case "Recibido":
                seleccionado.setEstado("En preparación");
                break;

            case "En preparación":
                seleccionado.setEstado("Listo");
                break;

            case "Listo":
                seleccionado.setEstado("Despachado");
                break;

            default:
                return;
        }

        tablaPedidos.refresh();
        actualizarBotones();
    }

    private void eliminarPedido() {

        PedidoTemporal seleccionado = tablaPedidos
                .getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            return;
        }

        if ("Despachado".equals(seleccionado.getEstado())) {
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);

        confirmacion.setTitle("Trigo Dorado");
        confirmacion.setHeaderText("Eliminar pedido");
        confirmacion.setContentText(
                "¿Está seguro de eliminar el pedido "
                + seleccionado.getIdentificador() + "?"
        );

        confirmacion.showAndWait().ifPresent(respuesta -> {

            if (respuesta == ButtonType.OK) {

                pedidos.remove(seleccionado);

                tablaPedidos.getSelectionModel().clearSelection();

                actualizarIndicadores();
                actualizarBotones();

                Alert alerta = new Alert(Alert.AlertType.INFORMATION);

                alerta.setTitle("Trigo Dorado");
                alerta.setHeaderText("Pedido eliminado");
                alerta.setContentText(
                        "El pedido se eliminó correctamente."
                );

                alerta.showAndWait();
            }
        });
    }

    private void editarPedido() {

        PedidoTemporal seleccionado = tablaPedidos
                .getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            return;
        }

        if ("Despachado".equals(seleccionado.getEstado())) {
            return;
        }

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/formulario.fxml")
            );

            Parent root = loader.load();

            FormularioController controlador = loader.getController();
            controlador.cargarClientesExistentes(pedidos);
            controlador.cargarPedido(seleccionado);

            Stage ventana = new Stage();

            ventana.setTitle("Trigo Dorado - Editar pedido");
            ventana.setScene(new Scene(root));
            ventana.initModality(Modality.WINDOW_MODAL);
            ventana.initOwner(btnEditar.getScene().getWindow());
            ventana.setMinWidth(650);
            ventana.setMinHeight(600);

            ventana.showAndWait();

            PedidoTemporal pedidoEditado = controlador.getPedidoGuardado();

            if (pedidoEditado != null) {

                int indice = pedidos.indexOf(seleccionado);

                if (indice >= 0) {
                    pedidos.set(indice, pedidoEditado);
                }

                tablaPedidos.refresh();
                actualizarIndicadores();
                actualizarBotones();
            }

        } catch (IOException e) {

            Alert alerta = new Alert(Alert.AlertType.ERROR);

            alerta.setTitle("Error");
            alerta.setHeaderText("No se pudo editar el pedido");
            alerta.setContentText(e.getMessage());

            alerta.showAndWait();
        }
    }
}
