package cl.duoc.trigodorado.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.text.NumberFormat;
import java.util.Locale;
import java.time.LocalDate;

public class FormularioController {

    @FXML
    private Label lblTitulo, lblPrecioTotal;

    @FXML
    private TextField txtId, txtRut, txtNombre, txtTelefono,
            txtPorciones, txtPisos, txtKilos, txtUnidades;

    @FXML
    private TextArea txtDecoracion, txtSabor;

    @FXML
    private ComboBox<String> cmbTipoPedido, cmbHorario,
            cmbModalidad, cmbCliente, cmbVariedadPan,
            cmbTipoCoctel;

    @FXML
    private DatePicker dpFechaEntrega;

    @FXML
    private CheckBox chkNuevoCliente;

    @FXML
    private VBox panelNuevoCliente;

    @FXML
    private TitledPane panelTorta, panelPan, panelCoctel;

    @FXML
    private Button btnGuardar, btnCancelar;

    @FXML
    public void initialize() {

        cmbTipoPedido.getItems().setAll(
                "Torta", "Pan por mayor", "Cóctel"
        );

        cmbHorario.getItems().setAll(
                "Mañana", "Tarde"
        );

        cmbModalidad.getItems().setAll(
                "Retiro", "Despacho"
        );

        cmbVariedadPan.getItems().setAll(
                "Marraqueta", "Hallulla", "Integral"
        );

        cmbTipoCoctel.getItems().setAll(
                "Dulce", "Salado", "Mixto"
        );

        txtId.setEditable(false);

        panelNuevoCliente.setDisable(true);

        panelTorta.setDisable(true);
        panelPan.setDisable(true);
        panelCoctel.setDisable(true);

        panelTorta.setExpanded(false);
        panelPan.setExpanded(false);
        panelCoctel.setExpanded(false);

        lblPrecioTotal.setText("$0");

        cmbTipoPedido.setOnAction(event -> {
            cambiarTipoPedido();
            actualizarPrecio();
        });

        chkNuevoCliente.selectedProperty().addListener(
                (observable, anterior, seleccionado) -> {
                    panelNuevoCliente.setDisable(!seleccionado);
                    cmbCliente.setDisable(seleccionado);
                }
        );

        txtPorciones.textProperty().addListener(
                (obs, anterior, nuevo) -> actualizarPrecio()
        );

        txtPisos.textProperty().addListener(
                (obs, anterior, nuevo) -> actualizarPrecio()
        );

        txtKilos.textProperty().addListener(
                (obs, anterior, nuevo) -> actualizarPrecio()
        );

        txtUnidades.textProperty().addListener(
                (obs, anterior, nuevo) -> actualizarPrecio()
        );

        cmbVariedadPan.setOnAction(event -> actualizarPrecio());
        cmbTipoCoctel.setOnAction(event -> actualizarPrecio());
        cmbModalidad.setOnAction(event -> actualizarPrecio());

        btnCancelar.setOnAction(event -> cerrarFormulario());

        btnGuardar.setOnAction(event -> validarPedido());
    }

    private void cambiarTipoPedido() {

        String tipo = cmbTipoPedido.getValue();

        boolean esTorta = "Torta".equals(tipo);
        boolean esPan = "Pan por mayor".equals(tipo);
        boolean esCoctel = "Cóctel".equals(tipo);

        panelTorta.setDisable(!esTorta);
        panelPan.setDisable(!esPan);
        panelCoctel.setDisable(!esCoctel);

        panelTorta.setExpanded(esTorta);
        panelPan.setExpanded(esPan);
        panelCoctel.setExpanded(esCoctel);
    }

    private int obtenerNumero(TextField campo) {

        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private int calcularPrecio() {

        String tipo = cmbTipoPedido.getValue();

        if (tipo == null) {
            return 0;
        }

        int precio = 0;

        switch (tipo) {

            case "Torta":

                int porciones = obtenerNumero(txtPorciones);
                int pisos = obtenerNumero(txtPisos);

                if (porciones < 8 || porciones > 60
                        || pisos < 1 || pisos > 4) {
                    return 0;
                }

                precio = porciones * 1300
                        + (pisos - 1) * 6000;

                break;

            case "Pan por mayor":

                int kilos = obtenerNumero(txtKilos);
                String variedad = cmbVariedadPan.getValue();

                if (kilos < 5 || kilos > 200
                        || variedad == null) {
                    return 0;
                }

                if ("Integral".equals(variedad)) {
                    precio = kilos * 2600;
                } else {
                    precio = kilos * 1900;
                }

                break;

            case "Cóctel":

                int unidades = obtenerNumero(txtUnidades);
                String tipoCoctel = cmbTipoCoctel.getValue();

                if (unidades < 24 || unidades > 500
                        || tipoCoctel == null) {
                    return 0;
                }

                switch (tipoCoctel) {

                    case "Dulce":
                        precio = unidades * 450;
                        break;

                    case "Salado":
                        precio = unidades * 550;
                        break;

                    case "Mixto":
                        precio = unidades * 500;
                        break;
                }

                break;
        }

        if ("Despacho".equals(cmbModalidad.getValue())) {
            precio += 4000;
        }

        return precio;
    }

    private void actualizarPrecio() {

        NumberFormat formato = NumberFormat.getIntegerInstance(
                Locale.forLanguageTag("es-CL")
        );

        lblPrecioTotal.setText(
                "$" + formato.format(calcularPrecio())
        );
    }

    private boolean validarRut(String rut) {

        rut = rut.replace(".", "")
                .replace("-", "")
                .trim()
                .toUpperCase();

        if (!rut.matches("[0-9]{7,8}[0-9K]")) {
            return false;
        }

        String numero = rut.substring(0, rut.length() - 1);
        char dv = rut.charAt(rut.length() - 1);

        int suma = 0;
        int multiplicador = 2;

        for (int i = numero.length() - 1; i >= 0; i--) {

            suma += Character.getNumericValue(numero.charAt(i))
                    * multiplicador;

            multiplicador++;

            if (multiplicador > 7) {
                multiplicador = 2;
            }
        }

        int resultado = 11 - (suma % 11);

        char dvEsperado;

        if (resultado == 11) {
            dvEsperado = '0';
        } else if (resultado == 10) {
            dvEsperado = 'K';
        } else {
            dvEsperado = Character.forDigit(resultado, 10);
        }

        return dv == dvEsperado;
    }

    private void validarPedido() {

        if (cmbTipoPedido.getValue() == null) {
            mostrarError("Debe seleccionar un tipo de pedido.");
            return;
        }

        if (dpFechaEntrega.getValue() == null) {
            mostrarError("Debe seleccionar una fecha de entrega.");
            return;
        }

        if (dpFechaEntrega.getValue().isBefore(LocalDate.now())) {
            mostrarError("La fecha de entrega no puede ser anterior a la fecha actual.");
            return;
        }

        if (cmbHorario.getValue() == null) {
            mostrarError("Debe seleccionar un horario de entrega.");
            return;
        }

        if (cmbModalidad.getValue() == null) {
            mostrarError("Debe seleccionar una modalidad de entrega.");
            return;
        }

        if (chkNuevoCliente.isSelected()) {

            if (!validarRut(txtRut.getText())) {
                mostrarError("Debe ingresar un RUT válido.");
                return;
            }

            if (txtNombre.getText().trim().isEmpty()) {
                mostrarError("Debe ingresar el nombre del cliente.");
                return;
            }

            if (!txtTelefono.getText().matches("[0-9]{9}")) {
                mostrarError("El teléfono debe contener 9 dígitos.");
                return;
            }

        } else if (cmbCliente.getValue() == null) {

            mostrarError("Debe seleccionar o registrar un cliente.");
            return;
        }

        switch (cmbTipoPedido.getValue()) {

            case "Torta":

                int porciones = obtenerNumero(txtPorciones);
                int pisos = obtenerNumero(txtPisos);

                if (porciones < 8 || porciones > 60) {
                    mostrarError(
                            "La torta debe tener entre 8 y 60 porciones."
                    );
                    return;
                }

                if (pisos < 1 || pisos > 4) {
                    mostrarError(
                            "La torta debe tener entre 1 y 4 pisos."
                    );
                    return;
                }

                break;

            case "Pan por mayor":

                int kilos = obtenerNumero(txtKilos);

                if (kilos < 5 || kilos > 200) {
                    mostrarError(
                            "La cantidad debe estar entre 5 y 200 kilos."
                    );
                    return;
                }

                if (cmbVariedadPan.getValue() == null) {
                    mostrarError("Debe seleccionar una variedad de pan.");
                    return;
                }

                break;

            case "Cóctel":

                int unidades = obtenerNumero(txtUnidades);

                if (unidades < 24 || unidades > 500) {
                    mostrarError(
                            "El cóctel debe tener entre 24 y 500 unidades."
                    );
                    return;
                }

                if (cmbTipoCoctel.getValue() == null) {
                    mostrarError("Debe seleccionar un tipo de cóctel.");
                    return;
                }

                break;
        }

        actualizarPrecio();

        Alert alerta = new Alert(Alert.AlertType.INFORMATION);

        alerta.setTitle("Trigo Dorado");
        alerta.setHeaderText("Validación correcta");
        alerta.setContentText(
                "Los datos ingresados son válidos.\n"
                + "Precio total: " + lblPrecioTotal.getText()
                + "\nEl almacenamiento se habilitará al integrar la base de datos."
        );

        alerta.showAndWait();
    }

    private void mostrarError(String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.ERROR);

        alerta.setTitle("Trigo Dorado");
        alerta.setHeaderText("Datos incorrectos");
        alerta.setContentText(mensaje);

        alerta.showAndWait();
    }

    private void cerrarFormulario() {

        Stage ventana = (Stage) btnCancelar
                .getScene().getWindow();

        ventana.close();
    }
}
