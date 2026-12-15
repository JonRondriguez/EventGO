package com.eventgo.controller;

import com.eventgo.Navegacion;
import com.eventgo.dao.EventoDAO;
import com.eventgo.dao.EventoDAOMySQL;
import com.eventgo.dao.PersistenciaException;
import com.eventgo.model.Evento;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.Locale;

public class EventosController {

    private final EventoDAO dao = new EventoDAOMySQL();

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbCategoria;

    @FXML private TableView<Evento> tablaEventos;
    @FXML private TableColumn<Evento, String> colNombre;
    @FXML private TableColumn<Evento, String> colCategoria;
    @FXML private TableColumn<Evento, String> colFecha;
    @FXML private TableColumn<Evento, String> colLugar;
    @FXML private TableColumn<Evento, String> colPrecio;
    @FXML private TableColumn<Evento, String> colCupos;

    @FXML private Label lblEventoNombre;
    @FXML private Label lblEventoDetalle;
    @FXML private Button btnReservar;
    @FXML private Label lblMensaje;

    @FXML
    private void initialize() {
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colCategoria.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCategoria()));
        colFecha.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFechaTexto()));
        colLugar.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getLugar()));
        colPrecio.setCellValueFactory(c -> new SimpleStringProperty(formatearPesos(c.getValue().getPrecio())));
        colCupos.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCuposTexto()));
        mostrarCuposComoChip();
        tablaEventos.setPlaceholder(new Label("No hay eventos para mostrar."));

        tablaEventos.getSelectionModel().selectedItemProperty()
                .addListener((obs, anterior, actual) -> mostrarSeleccion(actual));

        cbCategoria.valueProperty().addListener((obs, anterior, actual) -> cargarTabla());

        cargarCategorias();
        cargarTabla();
        mostrarSeleccion(null);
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

    @FXML
    private void onBuscar() {
        cargarTabla();
    }

    @FXML
    private void onReservar() {
        Evento seleccionado = tablaEventos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un evento de la tabla para reservar.");
            return;
        }
        Navegacion.eventoSeleccionado = seleccionado;
        irNuevaReserva();
    }

    private void cargarCategorias() {
        cbCategoria.getItems().add("Todas");
        try {
            cbCategoria.getItems().addAll(dao.obtenerCategorias());
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
        cbCategoria.setValue("Todas");
    }

    private void cargarTabla() {
        String categoria = cbCategoria.getValue();
        if (categoria == null) {
            categoria = "Todas";
        }
        try {
            tablaEventos.setItems(FXCollections.observableArrayList(
                    dao.buscar(txtBuscar.getText(), categoria)));
        } catch (PersistenciaException e) {
            tablaEventos.getItems().clear();
            mostrarError(e.getMessage());
        }
    }

    private void mostrarSeleccion(Evento evento) {
        if (evento == null) {
            lblEventoNombre.setText("Selecciona un evento de la tabla");
            lblEventoDetalle.setText("Verás aquí su precio por entrada y los cupos disponibles.");
            btnReservar.setText("Reservar");
            btnReservar.setDisable(true);
            return;
        }
        lblEventoNombre.setText(evento.getNombre());
        lblEventoDetalle.setText(evento.getCategoria() + " · " + evento.getFechaTexto() + " · "
                + evento.getLugar() + " · " + formatearPesos(evento.getPrecio()) + " por entrada · "
                + evento.getCuposTexto());

        if (evento.isRealizado()) {
            btnReservar.setText("Finalizado");
            btnReservar.setDisable(true);
        } else if (evento.isAgotado()) {
            btnReservar.setText("Sin cupos");
            btnReservar.setDisable(true);
        } else {
            btnReservar.setText("Reservar");
            btnReservar.setDisable(false);
        }
    }

    private void mostrarCuposComoChip() {
        colCupos.setCellFactory(col -> new TableCell<Evento, String>() {
            @Override
            protected void updateItem(String texto, boolean vacia) {
                super.updateItem(texto, vacia);
                if (vacia || texto == null) {
                    setGraphic(null);
                    return;
                }
                Label chip = new Label(texto);
                chip.getStyleClass().add("chip");
                if (texto.equals("Agotado") || texto.equals("Finalizado")) {
                    chip.setStyle("-fx-background-color: #FEE2E2; -fx-text-fill: #991B1B;");
                } else {
                    chip.setStyle("-fx-background-color: #DCFCE7; -fx-text-fill: #166534;");
                }
                setGraphic(chip);
            }
        });
    }

    private String formatearPesos(int monto) {
        return String.format(Locale.forLanguageTag("es-CL"), "$%,d", monto);
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setStyle("-fx-padding: 8 12 8 12; -fx-background-radius: 8; -fx-border-radius: 8;"
                + " -fx-background-color: #FEE2E2; -fx-border-color: #FCA5A5; -fx-text-fill: #991B1B;");
        lblMensaje.setText(mensaje);
    }
}
