package com.eventgo;

import com.eventgo.conexion.ConexionBD;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Verifica que la conexión a la base de datos eventgo funcione (XAMPP/MySQL encendido).
 */
public class PruebaConexion {

    public static void main(String[] args) {

        try (Connection conexion = ConexionBD.getConnection()) {
            System.out.println("Conexión Exitosa a MySQL");
        } catch (SQLException e) {
            System.out.println("Error de Conexión: " + e.getMessage());
        }
    }
}
