package cl.duoc.trigodorado.controller;

import com.trigodorado.model.Cliente;
import com.trigodorado.model.Pedido;
import com.trigodorado.model.Torta;
import com.trigodorado.model.PanPorMayor;
import com.trigodorado.model.Coctel;
import com.trigodorado.repository.PedidoRepository;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Locale;
import java.util.List;
import java.sql.SQLException;

public class FormularioController {

    private final PedidoRepository repository =
            new PedidoRepository();

    private Pedido pedidoGuardado;
    private Pedido pedidoEnEdicion;

    @FXML
    private Label lblTitulo, lblPrecioTotal;

    @FXML
    private TextField txtId, txtRut, txtNombre, txtTelefono,
            txtPorciones, txtPisos, txtKilos, txtUnidades;

    @FXML
    private TextArea txtDecoracion, txtSabor;

    @FXML
    private ComboBox<String> cmbTipoPedido, cmbHorario,
            cmbModalidad, cmbVariedadPan, cmbTipoCoctel;

    @FXML
    private ComboBox<Cliente> cmbCliente;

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

        cmbHorario.getItems().setAll("Mañana", "Tarde");

        cmbModalidad.getItems().setAll("Retiro", "Despacho");

        cmbVariedadPan.getItems().setAll(
                "Marraqueta", "Hallulla", "Integral"
        );

        cmbTipoCoctel.getItems().setAll(
                "Dulce", "Salado", "Mixto"
        );

        cmbCliente.setConverter(new StringConverter<Cliente>() {

            @Override
            public String toString(Cliente cliente) {

                if (cliente == null) {
                    return "";
                }

                return cliente.getNombreRazonSocial()
                        + " - " + cliente.getRut();
            }

            @Override
            public Cliente fromString(String texto) {
                return null;
            }
        });

        txtId.setEditable(false);
        txtId.setText("Automatico al guardar");

        panelNuevoCliente.setDisable(true);

        cambiarTipoPedido();

        lblPrecioTotal.setText("$0");

        cmbTipoPedido.setOnAction(event -> {
            cambiarTipoPedido();
            actualizarPrecio();
        });

        chkNuevoCliente.selectedProperty().addListener(
                (obs, anterior, seleccionado) -> {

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

        txtDecoracion.textProperty().addListener(
                (obs, anterior, nuevo) -> actualizarPrecio()
        );

        txtSabor.textProperty().addListener(
                (obs, anterior, nuevo) -> actualizarPrecio()
        );

        cmbVariedadPan.setOnAction(event -> actualizarPrecio());
        cmbTipoCoctel.setOnAction(event -> actualizarPrecio());
        cmbModalidad.setOnAction(event -> actualizarPrecio());

        btnCancelar.setOnAction(event -> cerrarFormulario());
        btnGuardar.setOnAction(event -> guardarPedido());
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

    private double obtenerKilos() {

        try {

            return Double.parseDouble(
                    txtKilos.getText().trim().replace(",", ".")
            );

        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String mayusculas(String texto) {

        return texto == null
                ? ""
                : texto.toUpperCase(Locale.ROOT);
    }

    private String normalizarRut(String rut) {

        String limpio = rut.replace(".", "")
                .replace("-", "")
                .trim()
                .toUpperCase(Locale.ROOT);

        return limpio.substring(0, limpio.length() - 1)
                + "-"
                + limpio.charAt(limpio.length() - 1);
    }

    private boolean validarRut(String rut) {

        rut = rut.replace(".", "")
                .replace("-", "")
                .trim()
                .toUpperCase(Locale.ROOT);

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

        char esperado;

        if (resultado == 11) {
            esperado = '0';
        } else if (resultado == 10) {
            esperado = 'K';
        } else {
            esperado = Character.forDigit(resultado, 10);
        }

        return dv == esperado;
    }

    private Pedido construirPedido(Cliente cliente) {

        String codigo = pedidoEnEdicion == null
                ? null
                : pedidoEnEdicion.getCodigoPedido();

        String estado = pedidoEnEdicion == null
                ? "RECIBIDO"
                : pedidoEnEdicion.getEstado();

        LocalDate fecha = dpFechaEntrega.getValue();

        String horario = "Mañana".equals(cmbHorario.getValue())
                ? "MANANA"
                : "TARDE";

        String modalidad = mayusculas(cmbModalidad.getValue());

        String tipo = cmbTipoPedido.getValue();

        if (tipo == null) {
            throw new IllegalArgumentException(
                    "Debe seleccionar un tipo de pedido."
            );
        }

        switch (tipo) {

            case "Torta":

                int porciones = obtenerNumero(txtPorciones);
                int pisos = obtenerNumero(txtPisos);

                if (porciones < 8 || porciones > 60) {
                    throw new IllegalArgumentException(
                            "La torta debe tener entre 8 y 60 porciones."
                    );
                }

                if (pisos < 1 || pisos > 4) {
                    throw new IllegalArgumentException(
                            "La torta debe tener entre 1 y 4 pisos."
                    );
                }

                if (txtDecoracion.getText().length() > 250) {
                    throw new IllegalArgumentException(
                            "La decoracion admite hasta 250 caracteres."
                    );
                }

                return new Torta(
                        codigo, cliente, fecha, horario,
                        modalidad, estado, porciones, pisos,
                        txtDecoracion.getText().trim()
                );

            case "Pan por mayor":

                double kilos = obtenerKilos();

                if (!Double.isFinite(kilos)
                        || kilos < 5 || kilos > 200) {
                    throw new IllegalArgumentException(
                            "El pan debe tener entre 5 y 200 kilos."
                    );
                }

                if (!txtKilos.getText().trim()
                        .matches("[0-9]+([.,][0-9]{1,2})?")) {
                    throw new IllegalArgumentException(
                            "Ingrese los kilos con hasta dos decimales."
                    );
                }

                if (cmbVariedadPan.getValue() == null) {
                    throw new IllegalArgumentException(
                            "Debe seleccionar una variedad de pan."
                    );
                }

                return new PanPorMayor(
                        codigo, cliente, fecha, horario,
                        modalidad, estado, kilos,
                        mayusculas(cmbVariedadPan.getValue())
                );

            case "Cóctel":

                int unidades = obtenerNumero(txtUnidades);

                if (unidades < 24 || unidades > 500) {
                    throw new IllegalArgumentException(
                            "El coctel debe tener entre 24 y 500 unidades."
                    );
                }

                if (cmbTipoCoctel.getValue() == null) {
                    throw new IllegalArgumentException(
                            "Debe seleccionar un tipo de coctel."
                    );
                }

                if (txtSabor.getText().length() > 250) {
                    throw new IllegalArgumentException(
                            "La personalizacion admite hasta 250 caracteres."
                    );
                }

                return new Coctel(
                        codigo, cliente, fecha, horario,
                        modalidad, estado, unidades,
                        mayusculas(cmbTipoCoctel.getValue()),
                        txtSabor.getText().trim()
                );

            default:

                throw new IllegalArgumentException(
                        "Tipo de pedido no valido."
                );
        }
    }

    private void actualizarPrecio() {

        double precio = 0;

        try {

            Pedido pedido = construirPedido(null);

            precio = pedido.calcularPrecio();

        } catch (IllegalArgumentException e) {
            precio = 0;
        }

        NumberFormat formato = NumberFormat.getNumberInstance(
                Locale.forLanguageTag("es-CL")
        );

        formato.setMaximumFractionDigits(2);

        lblPrecioTotal.setText("$" + formato.format(precio));
    }

    private void guardarPedido() {

        try {

            if (cmbTipoPedido.getValue() == null) {
                throw new IllegalArgumentException(
                        "Debe seleccionar un tipo de pedido."
                );
            }

            if (dpFechaEntrega.getValue() == null) {
                throw new IllegalArgumentException(
                        "Debe seleccionar una fecha de entrega."
                );
            }

            if (dpFechaEntrega.getValue().isBefore(LocalDate.now())) {
                throw new IllegalArgumentException(
                        "La fecha no puede ser anterior a hoy."
                );
            }

            if (cmbHorario.getValue() == null) {
                throw new IllegalArgumentException(
                        "Debe seleccionar un horario."
                );
            }

            if (cmbModalidad.getValue() == null) {
                throw new IllegalArgumentException(
                        "Debe seleccionar una modalidad."
                );
            }

            Cliente cliente;

            if (chkNuevoCliente.isSelected()) {

                if (!validarRut(txtRut.getText())) {
                    throw new IllegalArgumentException(
                            "Debe ingresar un RUT valido."
                    );
                }

                String nombre = txtNombre.getText().trim();

                if (nombre.isEmpty() || nombre.length() > 120) {
                    throw new IllegalArgumentException(
                            "Ingrese un nombre de hasta 120 caracteres."
                    );
                }

                if (!txtTelefono.getText().matches("[0-9]{9}")) {
                    throw new IllegalArgumentException(
                            "El telefono debe contener 9 digitos."
                    );
                }

                cliente = new Cliente(
                        normalizarRut(txtRut.getText()),
                        nombre,
                        txtTelefono.getText()
                );

            } else {

                cliente = cmbCliente.getValue();

                if (cliente == null) {
                    throw new IllegalArgumentException(
                            "Debe seleccionar o registrar un cliente."
                    );
                }
            }

            Pedido pedido = construirPedido(cliente);

            if (chkNuevoCliente.isSelected()) {

                cliente = repository.obtenerOCrearCliente(cliente);

                pedido.setCliente(cliente);
            }

            boolean resultado;

            if (pedidoEnEdicion == null) {

                resultado = repository.registrarPedido(pedido);

            } else {

                resultado = repository.editarPedido(pedido);
            }

            if (!resultado) {
                throw new IllegalStateException(
                        "No se pudo guardar el pedido."
                );
            }

            pedidoGuardado = pedido;

            cerrarFormulario();

        } catch (SQLException e) {

            mostrarError(
                    "Error al guardar en Oracle: " + e.getMessage()
            );

        } catch (IllegalArgumentException | IllegalStateException e) {

            mostrarError(e.getMessage());
        }
    }

    public void cargarClientesExistentes(List<Cliente> clientes) {

        cmbCliente.getItems().setAll(clientes);

        if (clientes.isEmpty()) {
            chkNuevoCliente.setSelected(true);
        }
    }

    private String capitalizar(String texto) {

        if (texto == null || texto.isEmpty()) {
            return "";
        }

        return texto.substring(0, 1).toUpperCase(Locale.ROOT)
                + texto.substring(1).toLowerCase(Locale.ROOT);
    }

    public void cargarPedido(Pedido pedido) {

        pedidoEnEdicion = pedido;

        lblTitulo.setText("EDITAR PEDIDO");
        btnGuardar.setText("Guardar cambios");

        txtId.setText(pedido.getCodigoPedido());

        dpFechaEntrega.setValue(pedido.getFechaEntrega());

        cmbHorario.setValue(
                "MANANA".equals(pedido.getHorarioEntrega())
                        ? "Mañana" : "Tarde"
        );

        cmbModalidad.setValue(
                capitalizar(pedido.getModalidad())
        );

        chkNuevoCliente.setSelected(false);

        for (Cliente cliente : cmbCliente.getItems()) {

            if (cliente.getIdCliente()
                    == pedido.getCliente().getIdCliente()) {

                cmbCliente.setValue(cliente);
                break;
            }
        }

        if (pedido instanceof Torta torta) {

            cmbTipoPedido.setValue("Torta");

            txtPorciones.setText(
                    String.valueOf(torta.getPorciones())
            );

            txtPisos.setText(
                    String.valueOf(torta.getPisos())
            );

            txtDecoracion.setText(torta.getPersonalizacion());

        } else if (pedido instanceof PanPorMayor pan) {

            cmbTipoPedido.setValue("Pan por mayor");

            txtKilos.setText(String.valueOf(pan.getKilos()));

            cmbVariedadPan.setValue(
                    capitalizar(pan.getVariedad())
            );

        } else if (pedido instanceof Coctel coctel) {

            cmbTipoPedido.setValue("Cóctel");

            txtUnidades.setText(
                    String.valueOf(coctel.getUnidades())
            );

            cmbTipoCoctel.setValue(
                    capitalizar(coctel.getTipoCoctel())
            );

            txtSabor.setText(coctel.getPersonalizacion());
        }

        cmbTipoPedido.setDisable(true);

        cambiarTipoPedido();
        actualizarPrecio();
    }

    public Pedido getPedidoGuardado() {

        return pedidoGuardado;
    }

    private void mostrarError(String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.ERROR);

        alerta.setTitle("Trigo Dorado");
        alerta.setHeaderText("No se pudo guardar el pedido");
        alerta.setContentText(mensaje);

        alerta.showAndWait();
    }

    private void cerrarFormulario() {

        Stage ventana = (Stage) btnCancelar
                .getScene().getWindow();

        ventana.close();
    }
}