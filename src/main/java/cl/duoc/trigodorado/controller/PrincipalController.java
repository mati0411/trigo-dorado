package cl.duoc.trigodorado.controller;

import com.trigodorado.model.Pedido;
import com.trigodorado.model.Torta;
import com.trigodorado.model.PanPorMayor;
import com.trigodorado.model.Coctel;
import com.trigodorado.repository.PedidoRepository;

import java.io.IOException;
import java.sql.SQLException;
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

    private final PedidoRepository repository =
            new PedidoRepository();

    @FXML
    private Label lblTotalPedidos, lblMontoTotal;

    @FXML
    private TextField txtBuscar;

    @FXML
    private TableView<Pedido> tablaPedidos;

    @FXML
    private TableColumn<Pedido, String> colId,
            colTipo, colCliente, colEstado, colPrecio;

    @FXML
    private Button btnLimpiar, btnNuevo, btnEditar,
            btnEliminar, btnAvanzarEstado;

    private final ObservableList<Pedido> pedidos =
            FXCollections.observableArrayList();

    private final NumberFormat formatoMoneda =
            NumberFormat.getCurrencyInstance(
                    Locale.forLanguageTag("es-CL")
            );

    @FXML
    public void initialize() {

        configurarTabla();
        configurarBuscador();

        btnLimpiar.setOnAction(event -> txtBuscar.clear());
        btnNuevo.setOnAction(event -> abrirFormulario());
        btnEditar.setOnAction(event -> editarPedido());
        btnEliminar.setOnAction(event -> eliminarPedido());
        btnAvanzarEstado.setOnAction(event -> avanzarEstado());

        tablaPedidos.getSelectionModel()
                .selectedItemProperty().addListener(
                        (obs, anterior, seleccionado) ->
                                actualizarBotones()
                );

        actualizarBotones();
        cargarPedidos();
    }

    private String obtenerTipo(Pedido pedido) {

        if (pedido instanceof Torta) {
            return "Torta";
        }

        if (pedido instanceof PanPorMayor) {
            return "Pan por mayor";
        }

        if (pedido instanceof Coctel) {
            return "Cóctel";
        }

        return "Desconocido";
    }

    private String mostrarEstado(String estado) {

        return switch (estado) {
            case "RECIBIDO" -> "Recibido";
            case "EN_PREPARACION" -> "En preparación";
            case "LISTO" -> "Listo";
            case "DESPACHADO" -> "Despachado";
            default -> estado;
        };
    }

    private void configurarTabla() {

        colId.setCellValueFactory(dato ->
                new SimpleStringProperty(
                        dato.getValue().getCodigoPedido()
                )
        );

        colTipo.setCellValueFactory(dato ->
                new SimpleStringProperty(
                        obtenerTipo(dato.getValue())
                )
        );

        colCliente.setCellValueFactory(dato ->
                new SimpleStringProperty(
                        dato.getValue().getCliente()
                                .getNombreRazonSocial()
                )
        );

        colEstado.setCellValueFactory(dato ->
                new SimpleStringProperty(
                        mostrarEstado(
                                dato.getValue().getEstado()
                        )
                )
        );

        colPrecio.setCellValueFactory(dato ->
                new SimpleStringProperty(
                        formatoMoneda.format(
                                dato.getValue().getPrecioTotal()
                        )
                )
        );

        tablaPedidos.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );
    }

    private void cargarPedidos() {

        try {

            pedidos.setAll(repository.listarPedidos());

            tablaPedidos.getSelectionModel().clearSelection();
            tablaPedidos.refresh();

            actualizarIndicadores();
            actualizarBotones();

        } catch (SQLException e) {

            pedidos.clear();
            actualizarIndicadores();
            actualizarBotones();

            mostrarError(
                    "No se pudieron cargar los pedidos de Oracle.",
                    e
            );
        }
    }

    private String normalizarBusqueda(String texto) {

        return texto.toLowerCase(Locale.ROOT)
                .replace(".", "")
                .replace("-", "")
                .trim();
    }

    private void configurarBuscador() {

        FilteredList<Pedido> pedidosFiltrados =
                new FilteredList<>(pedidos, pedido -> true);

        txtBuscar.textProperty().addListener(
                (obs, anterior, nuevo) -> {

                    String busqueda = normalizarBusqueda(nuevo);

                    pedidosFiltrados.setPredicate(pedido -> {

                        if (busqueda.isEmpty()) {
                            return true;
                        }

                        return normalizarBusqueda(
                                pedido.getCodigoPedido()
                        ).contains(busqueda)

                        || normalizarBusqueda(
                                pedido.getCliente()
                                        .getNombreRazonSocial()
                        ).contains(busqueda)

                        || normalizarBusqueda(
                                pedido.getCliente().getRut()
                        ).contains(busqueda)

                        || normalizarBusqueda(
                                pedido.getCliente().getTelefono()
                        ).contains(busqueda);
                    });
                }
        );

        tablaPedidos.setItems(pedidosFiltrados);
    }

    private void actualizarIndicadores() {

        double montoTotal = pedidos.stream()
                .mapToDouble(Pedido::getPrecioTotal)
                .sum();

        lblTotalPedidos.setText(
                String.valueOf(pedidos.size())
        );

        lblMontoTotal.setText(
                formatoMoneda.format(montoTotal)
        );
    }

    private void actualizarBotones() {

        Pedido seleccionado = tablaPedidos
                .getSelectionModel().getSelectedItem();

        boolean bloqueado = seleccionado == null
                || !seleccionado.puedeModificarOEliminar();

        btnEditar.setDisable(bloqueado);
        btnEliminar.setDisable(bloqueado);
        btnAvanzarEstado.setDisable(bloqueado);
    }

    private void abrirFormulario() {

        mostrarFormulario(null);
    }

    private void editarPedido() {

        Pedido seleccionado = tablaPedidos
                .getSelectionModel().getSelectedItem();

        if (seleccionado == null
                || !seleccionado.puedeModificarOEliminar()) {
            return;
        }

        mostrarFormulario(seleccionado);
    }

    private void mostrarFormulario(Pedido pedido) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/views/formulario.fxml"
                    )
            );

            Parent root = loader.load();

            FormularioController controlador =
                    loader.getController();

            controlador.cargarClientesExistentes(
                    repository.listarClientes()
            );

            if (pedido != null) {
                controlador.cargarPedido(pedido);
            }

            Stage ventana = new Stage();

            ventana.setTitle(
                    pedido == null
                    ? "Trigo Dorado - Registrar pedido"
                    : "Trigo Dorado - Editar pedido"
            );

            ventana.setScene(new Scene(root));

            ventana.initModality(Modality.WINDOW_MODAL);

            ventana.initOwner(
                    btnNuevo.getScene().getWindow()
            );

            ventana.setMinWidth(650);
            ventana.setMinHeight(600);

            ventana.showAndWait();

            if (controlador.getPedidoGuardado() != null) {

                txtBuscar.clear();

                cargarPedidos();
            }

        } catch (IOException | SQLException e) {

            mostrarError(
                    "No se pudo abrir el formulario.",
                    e
            );
        }
    }

    private void avanzarEstado() {

        Pedido seleccionado = tablaPedidos
                .getSelectionModel().getSelectedItem();

        if (seleccionado == null
                || !seleccionado.puedeModificarOEliminar()) {
            return;
        }

        try {

            if (!repository.avanzarEstadoPedido(seleccionado)) {

                throw new IllegalStateException(
                        "No se pudo actualizar el estado."
                );
            }

            cargarPedidos();

        } catch (SQLException | RuntimeException e) {

            mostrarError(
                    "No se pudo avanzar el estado del pedido.",
                    e
            );
        }
    }

    private void eliminarPedido() {

        Pedido seleccionado = tablaPedidos
                .getSelectionModel().getSelectedItem();

        if (seleccionado == null
                || !seleccionado.puedeModificarOEliminar()) {
            return;
        }

        Alert confirmacion =
                new Alert(Alert.AlertType.CONFIRMATION);

        confirmacion.setTitle("Trigo Dorado");
        confirmacion.setHeaderText("Eliminar pedido");

        confirmacion.setContentText(
                "¿Está seguro de eliminar el pedido "
                + seleccionado.getCodigoPedido() + "?"
        );

        confirmacion.showAndWait().ifPresent(respuesta -> {

            if (respuesta != ButtonType.OK) {
                return;
            }

            try {

                if (!repository.eliminarPedido(seleccionado)) {

                    throw new IllegalStateException(
                            "No se pudo eliminar el pedido."
                    );
                }

                cargarPedidos();

                Alert alerta =
                        new Alert(Alert.AlertType.INFORMATION);

                alerta.setTitle("Trigo Dorado");
                alerta.setHeaderText("Pedido eliminado");

                alerta.setContentText(
                        "El pedido se eliminó correctamente."
                );

                alerta.showAndWait();

            } catch (SQLException | RuntimeException e) {

                mostrarError(
                        "No se pudo eliminar el pedido.",
                        e
                );
            }
        });
    }

    private void mostrarError(String mensaje, Exception e) {

        Alert alerta = new Alert(Alert.AlertType.ERROR);

        alerta.setTitle("Trigo Dorado");
        alerta.setHeaderText(mensaje);
        alerta.setContentText(e.getMessage());

        alerta.showAndWait();
    }
}