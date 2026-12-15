package com.eventgo.dao;

import com.eventgo.conexion.ConexionBD;
import com.eventgo.model.Evento;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EventoDAOMySQL implements EventoDAO {

    private static final String SELECT_EVENTOS =
            "SELECT e.id_evento, e.nombre, e.artista, c.nombre AS categoria, " +
            "e.fecha, e.lugar, e.precio, e.capacidad, e.cupos_disponibles " +
            "FROM evento e " +
            "INNER JOIN categoria c " +
            "ON e.id_categoria = c.id_categoria ";

    @Override
    public List<Evento> obtenerTodos() throws PersistenciaException {
        return buscar("", "Todas");
    }

    @Override
    public List<Evento> buscar(String texto, String categoria) throws PersistenciaException {
        String sql = SELECT_EVENTOS +
                     "WHERE (e.nombre LIKE ? OR e.artista LIKE ?) " +
                     "AND (? = 'Todas' OR c.nombre = ?) " +
                     "ORDER BY e.fecha";

        List<Evento> eventos = new ArrayList<>();

        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, "%" + texto.trim() + "%");
            ps.setString(2, "%" + texto.trim() + "%");
            ps.setString(3, categoria);
            ps.setString(4, categoria);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    eventos.add(crearEvento(rs));
                }
            }
            return eventos;

        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No fue posible consultar los eventos: " + e.getMessage(), e);
        }
    }

    @Override
    public List<String> obtenerCategorias() throws PersistenciaException {
        String sql = "SELECT nombre FROM categoria ORDER BY id_categoria";
        List<String> categorias = new ArrayList<>();

        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                categorias.add(rs.getString("nombre"));
            }
            return categorias;

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible consultar las categorías: " + e.getMessage(), e);
        }
    }

    static Evento crearEvento(ResultSet rs) throws SQLException {
        Evento evento = new Evento(
                rs.getString("nombre"),
                rs.getString("artista"),
                rs.getString("categoria"),
                rs.getTimestamp("fecha").toLocalDateTime(),
                rs.getString("lugar"),
                rs.getInt("precio"),
                rs.getInt("capacidad"),
                rs.getInt("cupos_disponibles")
        );
        evento.setIdEvento(rs.getInt("id_evento"));
        return evento;
    }
}
