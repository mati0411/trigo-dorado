package cl.duoc.trigodorado.controller;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class PrincipalController {

    @FXML
    private Label lblTotalPedidos;

    @FXML
    private Label lblMontoTotal;

    @FXML
    private TextField txtBuscar;

    @FXML
    private TableView<?> tablaPedidos;

    @FXML
    private TableColumn<?, ?> colId, colTipo, colCliente,
            colEstado, colPrecio;

    @FXML
    private Button btnLimpiar, btnNuevo, btnEditar,
            btnEliminar, btnAvanzarEstado;

    @FXML
    public void initialize() {

        lblTotalPedidos.setText("0");
        lblMontoTotal.setText("$0");

        btnLimpiar.setOnAction(event -> txtBuscar.clear());
        btnNuevo.setOnAction(event -> abrirFormulario());

        btnEditar.setDisable(true);
        btnEliminar.setDisable(true);
        btnAvanzarEstado.setDisable(true);
    }

    private void abrirFormulario() {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/formulario.fxml")
            );

            Parent root = loader.load();

            Stage ventana = new Stage();
            ventana.setTitle("Trigo Dorado - Registrar pedido");
            ventana.setScene(new Scene(root));
            ventana.initModality(Modality.WINDOW_MODAL);
            ventana.initOwner(btnNuevo.getScene().getWindow());
            ventana.setMinWidth(650);
            ventana.setMinHeight(600);
            ventana.showAndWait();

        } catch (IOException e) {

            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Error");
            alerta.setHeaderText("No se pudo abrir el formulario");
            alerta.setContentText(e.getMessage());
            alerta.showAndWait();
        }
    }
}