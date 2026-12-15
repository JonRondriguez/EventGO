package com.eventgo;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Abre la ventana principal y carga la primera pantalla (eventos.fxml).
 */
public class App extends Application {

    @Override
    public void start(Stage stage) {
        Navegacion.ventana = stage;
        stage.setTitle("EventGo — Reservas de eventos");
        Navegacion.irA("eventos.fxml");
        stage.show();
    }
}
