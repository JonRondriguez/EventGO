package com.eventgo;

import com.eventgo.model.Evento;
import com.eventgo.model.Reserva;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Cambia de pantalla y guarda los datos que se comparten entre pantallas.
 * La ventana principal la asigna la clase App al iniciar.
 */
public class Navegacion {

    public static Stage ventana;

    public static Evento eventoSeleccionado;

    // null = el formulario crea una reserva nueva
    public static Reserva reservaSeleccionada;

    public static boolean soloLectura;

    public static String mensajePendiente;

    private Navegacion() {
    }

    public static void irA(String vista) {
        try {
            FXMLLoader loader = new FXMLLoader(Navegacion.class.getResource("view/" + vista));
            Scene scene = new Scene(loader.load());
            ventana.setScene(scene);
        } catch (IOException e) {
            System.out.println("No se pudo abrir la pantalla " + vista + ": " + e.getMessage());
            e.printStackTrace();
        }
    }
}
