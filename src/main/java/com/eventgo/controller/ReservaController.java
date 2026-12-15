package com.eventgo.controller;

import com.eventgo.Navegacion;
import com.eventgo.dao.EventoDAO;
import com.eventgo.dao.EventoDAOMySQL;
import com.eventgo.dao.PersistenciaException;
import com.eventgo.model.Evento;
import com.eventgo.model.Reserva;
import com.eventgo.service.ReservaService;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;
import javafx.stage.StageStyle;

import java.util.Locale;
import java.util.Optional;

// Controla dos pantallas: reserva.fxml y administrar-reservas.fxml
public class ReservaController {

    private final EventoDAO eventoDAO = new EventoDAOMySQL();
    private final ReservaService service = new ReservaService();

    // Campos de reserva.fxml
    @FXML private Button navNueva;
    @FXML private Button navAdministrar;
    @FXML private Label lblTitulo;
    @FXML private Label lblSubtitulo;

    @FXML private ComboBox<Evento> cbEvento;
    @FXML private Label lblCategoria;
    @FXML private Label lblNombreEvento;
    @FXML private Label lblFecha;
    @FXML private Label lblLugar;
    @FXML private Label lblPrecio;
    @FXML private Label lblCupos;

    @FXML private TextField txtNombre;
    @FXML private TextField txtCorreo;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCantidad;
    @FXML private Button btnMenos;
    @FXML private Button btnMas;
    @FXML private Label lblMaximo;

    @FXML private Label lblPrecioUnitario;
    @FXML private Label lblCantidad;
    @FXML private Label lblTotal;
    @FXML private Button btnConfirmar;

    // Campos de administrar-reservas.fxml
    @FXML private TextField txtBuscar;
    @FXML private TableView<Reserva> tablaReservas;
    @FXML private TableColumn<Reserva, String> colId;
    @FXML private TableColumn<Reserva, String> colCliente;
    @FXML private TableColumn<Reserva, String> colEvento;
    @FXML private TableColumn<Reserva, Integer> colEntradas;
    @FXML private TableColumn<Reserva, String> colTotal;
    @FXML private TableColumn<Reserva, String> colEstado;
    @FXML private Label lblSeleccion;
    @FXML private Label lblSeleccionDetalle;
    @FXML private Button btnVerDetalle;
    @FXML private Button btnModificar;
    @FXML private Button btnCancelar;
    @FXML private Button btnEliminar;

    @FXML private Label lblMensaje;

    private Reserva reserva;

    @FXML
    private void initialize() {
        // Si existe la tabla, se abrió administrar-reservas.fxml; si no, reserva.fxml
        if (tablaReservas != null) {
            iniciarTabla();
        } else {
            iniciarFormulario();
        }
    }

    @FXML
    private void irEventos() {
        Navegacion.irA("eventos.fxml");
    }

    @FXML
    private void irNuevaReserva() {
        Navegacion.reservaSeleccionada = null;
        Navegacion.irA("reserva.fxml");
    }

    @FXML
    private void irAdministrar() {
        Navegacion.irA("administrar-reservas.fxml");
    }

    // Formulario (reserva.fxml)

    private void iniciarFormulario() {
        reserva = Navegacion.reservaSeleccionada;

        cbEvento.valueProperty().addListener((obs, anterior, actual) -> mostrarEvento());
        txtCantidad.textProperty().addListener((obs, anterior, actual) -> actualizarTotal());

        if (reserva == null) {
            prepararNuevaReserva();
        } else {
            prepararReservaExistente();
        }
    }

    private void prepararNuevaReserva() {
        try {
            for (Evento evento : eventoDAO.obtenerTodos()) {
                if (evento.isDisponible()) {
                    cbEvento.getItems().add(evento);
                }
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
        txtCantidad.setText("1");

        if (Navegacion.eventoSeleccionado != null) {
            for (Evento evento : cbEvento.getItems()) {
                if (evento.getIdEvento() == Navegacion.eventoSeleccionado.getIdEvento()) {
                    cbEvento.setValue(evento);
                }
            }
        }
        mostrarEvento();
    }

    private void prepararReservaExistente() {
        navNueva.getStyleClass().remove("nav-activo");
        navAdministrar.getStyleClass().add("nav-activo");

        boolean editable = !Navegacion.soloLectura && reserva.isConfirmada() && !reserva.getEvento().isRealizado();
        btnConfirmar.setVisible(editable);
        btnConfirmar.setManaged(editable);

        if (editable) {
            lblTitulo.setText("Modificar reserva " + reserva.getCodigo());
            lblSubtitulo.setText("Cambia los datos del cliente o la cantidad. El evento no se puede cambiar.");
            btnConfirmar.setText("Guardar cambios");
        } else {
            lblTitulo.setText("Detalle de reserva " + reserva.getCodigo());
            lblSubtitulo.setText("Solo lectura · Estado: " + reserva.getEstado());
            if (reserva.getEvento().isRealizado()) {
                lblSubtitulo.setText(lblSubtitulo.getText() + " · El evento ya se realizó");
            }
        }

        txtNombre.setText(reserva.getUsuario().getNombre());
        txtCorreo.setText(reserva.getUsuario().getCorreo());
        txtTelefono.setText(reserva.getUsuario().getTelefono());
        txtCantidad.setText(String.valueOf(reserva.getCantidadEntradas()));
        cbEvento.getItems().add(reserva.getEvento());
        cbEvento.setValue(reserva.getEvento());

        cbEvento.setDisable(true);
        txtNombre.setDisable(!editable);
        txtCorreo.setDisable(!editable);
        txtTelefono.setDisable(!editable);
        txtCantidad.setDisable(!editable);
        btnMenos.setDisable(!editable);
        btnMas.setDisable(!editable);
    }

    @FXML
    private void onMenos() {
        int cantidad = leerCantidadOCero();
        if (cantidad > 1) {
            txtCantidad.setText(String.valueOf(cantidad - 1));
        } else {
            txtCantidad.setText("1");
        }
    }

    @FXML
    private void onMas() {
        txtCantidad.setText(String.valueOf(leerCantidadOCero() + 1));
    }

    @FXML
    private void onVolver() {
        if (reserva == null) {
            irEventos();
        } else {
            irAdministrar();
        }
    }

    @FXML
    private void onConfirmar() {
        try {
            int cantidad = leerCantidad();
            if (reserva == null) {
                Reserva nueva = service.crearReserva(cbEvento.getValue(), txtNombre.getText(),
                        txtCorreo.getText(), txtTelefono.getText(), cantidad);
                Navegacion.eventoSeleccionado = null;
                Navegacion.mensajePendiente = "Reserva " + nueva.getCodigo() + " registrada correctamente. Total: "
                        + formatearPesos(nueva.getTotal()) + ".";
            } else {
                service.modificarReserva(reserva, txtNombre.getText(), txtCorreo.getText(),
                        txtTelefono.getText(), cantidad);
                Navegacion.mensajePendiente = "Reserva " + reserva.getCodigo() + " actualizada correctamente. Nuevo total: "
                        + formatearPesos(reserva.getTotal()) + ".";
            }
            irAdministrar();
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void mostrarEvento() {
        Evento evento = cbEvento.getValue();
        if (evento == null) {
            lblCategoria.setText("Sin evento");
            lblNombreEvento.setText("Elige un evento");
            lblFecha.setText("-");
            lblLugar.setText("-");
            lblPrecio.setText("-");
            lblCupos.setText("-");
            btnConfirmar.setDisable(true);
        } else {
            lblCategoria.setText(evento.getCategoria());
            lblNombreEvento.setText(evento.getNombre());
            lblFecha.setText(evento.getFechaTexto());
            lblLugar.setText(evento.getLugar());
            lblPrecio.setText(formatearPesos(evento.getPrecio()));
            lblCupos.setText(evento.getCuposTexto());
            pintarChip(lblCupos, evento.isDisponible());
            btnConfirmar.setDisable(false);
        }
        actualizarTotal();
    }

    private void actualizarTotal() {
        Evento evento = cbEvento.getValue();
        int cantidad = leerCantidadOCero();
        int precio = 0;
        if (evento != null) {
            precio = evento.getPrecio();
        }
        lblPrecioUnitario.setText(formatearPesos(precio));
        lblCantidad.setText("× " + cantidad);
        lblTotal.setText(formatearPesos(precio * cantidad));

        if (evento == null) {
            lblMaximo.setText("Primero elige un evento.");
        } else if (reserva == null) {
            lblMaximo.setText("Máximo " + evento.getCuposDisponibles() + " (cupos disponibles)");
        } else if (btnConfirmar.isVisible()) {
            int diferencia = cantidad - reserva.getCantidadEntradas();
            lblMaximo.setText("Antes: " + reserva.getCantidadEntradas() + " entradas ("
                    + formatearPesos(reserva.getTotal()) + ") · Máximo " + service.calcularMaximo(reserva)
                    + " · Cupos del evento: " + evento.getCuposDisponibles()
                    + " → " + (evento.getCuposDisponibles() - diferencia));
        } else {
            lblMaximo.setText("Fecha de la reserva: " + reserva.getFechaReserva().toLocalDate());
        }
    }

    private int leerCantidad() {
        try {
            return Integer.parseInt(txtCantidad.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("La cantidad de entradas debe ser un número entero.");
        }
    }

    private int leerCantidadOCero() {
        try {
            return leerCantidad();
        } catch (IllegalArgumentException e) {
            return 0;
        }
    }

    // Tabla (administrar-reservas.fxml)

    private void iniciarTabla() {
        colId.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUsuario().getNombre()));
        colEvento.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEvento().getNombre()));
        colEntradas.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getCantidadEntradas()));
        colTotal.setCellValueFactory(c -> new SimpleStringProperty(formatearPesos(c.getValue().getTotal())));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        mostrarEstadoComoChip();
        tablaReservas.setPlaceholder(new Label("No hay reservas para mostrar."));

        tablaReservas.getSelectionModel().selectedItemProperty()
                .addListener((obs, anterior, actual) -> mostrarSeleccion(actual));

        txtBuscar.textProperty().addListener((obs, anterior, actual) -> cargarTabla());

        cargarTabla();
        mostrarSeleccion(null);

        if (Navegacion.mensajePendiente != null) {
            mostrarExito(Navegacion.mensajePendiente);
            Navegacion.mensajePendiente = null;
        }
    }

    @FXML
    private void onVerDetalle() {
        abrirReserva(true);
    }

    @FXML
    private void onModificar() {
        abrirReserva(false);
    }

    private void abrirReserva(boolean soloLectura) {
        Reserva seleccionada = tablaReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una reserva de la tabla.");
            return;
        }
        Navegacion.reservaSeleccionada = seleccionada;
        Navegacion.soloLectura = soloLectura;
        Navegacion.irA("reserva.fxml");
    }

    @FXML
    private void onCancelar() {
        Reserva seleccionada = tablaReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una reserva de la tabla para cancelar.");
            return;
        }
        boolean confirmado = confirmar(
                "¿Cancelar la reserva " + seleccionada.getCodigo() + "?",
                "Se cancelará la reserva de " + seleccionada.getUsuario().getNombre()
                        + " y se devolverán " + seleccionada.getCantidadEntradas()
                        + " cupos al evento " + seleccionada.getEvento().getNombre() + ".",
                "Sí, cancelar");
        if (!confirmado) {
            return;
        }
        try {
            service.cancelarReserva(seleccionada);
            cargarTabla();
            mostrarExito("Reserva " + seleccionada.getCodigo() + " cancelada. Se devolvieron "
                    + seleccionada.getCantidadEntradas() + " cupos al evento.");
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        Reserva seleccionada = tablaReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una reserva de la tabla para eliminar.");
            return;
        }
        boolean confirmado = confirmar(
                "¿Eliminar la reserva " + seleccionada.getCodigo() + "?",
                "La reserva cancelada de " + seleccionada.getUsuario().getNombre()
                        + " se borrará definitivamente. Esta acción no se puede deshacer.",
                "Sí, eliminar");
        if (!confirmado) {
            return;
        }
        try {
            service.eliminarReserva(seleccionada);
            cargarTabla();
            mostrarExito("Reserva " + seleccionada.getCodigo() + " eliminada correctamente.");
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void cargarTabla() {
        try {
            tablaReservas.setItems(FXCollections.observableArrayList(service.buscar(txtBuscar.getText())));
        } catch (PersistenciaException e) {
            tablaReservas.getItems().clear();
            mostrarError(e.getMessage());
        }
    }

    private void mostrarSeleccion(Reserva seleccionada) {
        if (seleccionada == null) {
            lblSeleccion.setText("Ninguna reserva seleccionada");
            lblSeleccionDetalle.setText("Haz clic en una fila de la tabla.");
            btnVerDetalle.setDisable(true);
            btnModificar.setDisable(true);
            btnCancelar.setDisable(true);
            btnEliminar.setDisable(true);
            return;
        }
        lblSeleccion.setText(seleccionada.getCodigo() + " · " + seleccionada.getUsuario().getNombre());
        lblSeleccionDetalle.setText(seleccionada.getEvento().getNombre() + " · "
                + seleccionada.getCantidadEntradas() + " entradas · " + formatearPesos(seleccionada.getTotal())
                + " · " + seleccionada.getEstado());

        btnVerDetalle.setDisable(false);
        btnModificar.setDisable(!seleccionada.isConfirmada());
        btnCancelar.setDisable(!seleccionada.isConfirmada());
        btnEliminar.setDisable(seleccionada.isConfirmada());
    }

    private void mostrarEstadoComoChip() {
        colEstado.setCellFactory(col -> new TableCell<Reserva, String>() {
            @Override
            protected void updateItem(String texto, boolean vacia) {
                super.updateItem(texto, vacia);
                if (vacia || texto == null) {
                    setGraphic(null);
                    return;
                }
                Label chip = new Label(texto);
                chip.getStyleClass().add("chip");
                pintarChip(chip, texto.equals(Reserva.CONFIRMADA));
                setGraphic(chip);
            }
        });
    }

    private boolean confirmar(String pregunta, String detalle, String textoBotonSi) {
        ButtonType botonVolver = new ButtonType("Volver", ButtonBar.ButtonData.CANCEL_CLOSE);
        ButtonType botonSi = new ButtonType(textoBotonSi, ButtonBar.ButtonData.OK_DONE);

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, detalle, botonVolver, botonSi);
        alerta.setHeaderText(pregunta);
        alerta.initOwner(Navegacion.ventana);

        alerta.initStyle(StageStyle.TRANSPARENT);
        alerta.setGraphic(null);
        DialogPane panel = alerta.getDialogPane();
        panel.getStylesheets().add(Navegacion.class.getResource("css/estilos.css").toExternalForm());
        panel.getStyleClass().add("dialogo");
        panel.getScene().setFill(Color.TRANSPARENT);
        panel.lookupButton(botonVolver).getStyleClass().addAll("btn", "btn-sec");
        panel.lookupButton(botonSi).getStyleClass().addAll("btn", "btn-del");
        ButtonBar barra = (ButtonBar) panel.lookup(".button-bar");
        barra.setButtonOrder(ButtonBar.BUTTON_ORDER_NONE);
        ButtonBar.setButtonUniformSize(panel.lookupButton(botonVolver), false);
        ButtonBar.setButtonUniformSize(panel.lookupButton(botonSi), false);

        Optional<ButtonType> respuesta = alerta.showAndWait();
        return respuesta.isPresent() && respuesta.get() == botonSi;
    }

    private String formatearPesos(int monto) {
        return String.format(Locale.forLanguageTag("es-CL"), "$%,d", monto);
    }

    private void pintarChip(Label chip, boolean positivo) {
        if (positivo) {
            chip.setStyle("-fx-background-color: #DCFCE7; -fx-text-fill: #166534;");
        } else {
            chip.setStyle("-fx-background-color: #FEE2E2; -fx-text-fill: #991B1B;");
        }
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#DCFCE7", "#86EFAC", "#166534");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#FEE2E2", "#FCA5A5", "#991B1B");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 12 8 12; -fx-background-radius: 8; -fx-border-radius: 8;"
                + " -fx-background-color: " + fondo + "; -fx-border-color: " + borde
                + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}
