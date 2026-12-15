package com.eventgo.dao;

import com.eventgo.conexion.ConexionBD;
import com.eventgo.model.Evento;
import com.eventgo.model.Reserva;
import com.eventgo.model.Usuario;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// Usa transacciones: se guardan todos los cambios (commit) o ninguno (rollback)
public class ReservaDAOMySQL implements ReservaDAO {

    @Override
    public List<Reserva> buscar(String texto) throws PersistenciaException {
        String sql = "SELECT r.id_reserva, r.cantidad_entradas, r.fecha_reserva, r.estado, " +
                     "u.id_usuario, u.nombre AS nombre_usuario, u.correo, u.telefono, " +
                     "e.id_evento, e.nombre, e.artista, c.nombre AS categoria, e.fecha, " +
                     "e.lugar, e.precio, e.capacidad, e.cupos_disponibles " +
                     "FROM reserva r " +
                     "INNER JOIN usuario u ON r.id_usuario = u.id_usuario " +
                     "INNER JOIN evento e ON r.id_evento = e.id_evento " +
                     "INNER JOIN categoria c ON e.id_categoria = c.id_categoria " +
                     "WHERE CONCAT('R-', LPAD(r.id_reserva, 3, '0')) LIKE ? " +
                     "OR u.nombre LIKE ? " +
                     "ORDER BY r.id_reserva";

        List<Reserva> reservas = new ArrayList<>();

        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, "%" + texto.trim() + "%");
            ps.setString(2, "%" + texto.trim() + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Usuario usuario = new Usuario(
                            rs.getString("nombre_usuario"),
                            rs.getString("correo"),
                            rs.getString("telefono"));
                    usuario.setIdUsuario(rs.getInt("id_usuario"));

                    Evento evento = EventoDAOMySQL.crearEvento(rs);

                    Reserva reserva = new Reserva(usuario, evento, rs.getInt("cantidad_entradas"));
                    reserva.setIdReserva(rs.getInt("id_reserva"));
                    reserva.setFechaReserva(rs.getTimestamp("fecha_reserva").toLocalDateTime());
                    reserva.setEstado(rs.getString("estado"));

                    reservas.add(reserva);
                }
            }
            return reservas;

        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No fue posible consultar las reservas: " + e.getMessage(), e);
        }
    }

    @Override
    public void insertar(Reserva reserva) throws PersistenciaException {
        String sql = "INSERT INTO reserva " +
                     "(id_usuario, id_evento, cantidad_entradas, total, estado) " +
                     "VALUES (?,?,?,?,?)";

        try (Connection cn = ConexionBD.getConnection()) {
            cn.setAutoCommit(false);
            try {
                int idUsuario = guardarUsuario(cn, reserva.getUsuario());

                descontarCupos(cn, reserva.getEvento().getIdEvento(), reserva.getCantidadEntradas());

                try (PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, idUsuario);
                    ps.setInt(2, reserva.getEvento().getIdEvento());
                    ps.setInt(3, reserva.getCantidadEntradas());
                    ps.setInt(4, reserva.getTotal());
                    ps.setString(5, reserva.getEstado());
                    ps.executeUpdate();

                    try (ResultSet claves = ps.getGeneratedKeys()) {
                        if (claves.next()) {
                            reserva.setIdReserva(claves.getInt(1));
                        }
                    }
                }
                cn.commit();
            } catch (SQLException e) {
                cn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar la reserva: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Reserva reserva, int cantidadAnterior) throws PersistenciaException {
        if (reserva.getIdReserva() <= 0) {
            throw new PersistenciaException("Identificador inválido para actualizar.");
        }
        String sql = "UPDATE reserva SET id_usuario=?, cantidad_entradas=?, total=? " +
                     "WHERE id_reserva=? AND estado='Confirmada'";

        try (Connection cn = ConexionBD.getConnection()) {
            cn.setAutoCommit(false);
            try {
                int idUsuario = guardarUsuario(cn, reserva.getUsuario());

                int diferencia = reserva.getCantidadEntradas() - cantidadAnterior;
                if (diferencia > 0) {
                    descontarCupos(cn, reserva.getEvento().getIdEvento(), diferencia);
                } else if (diferencia < 0) {
                    devolverCupos(cn, reserva.getEvento().getIdEvento(), -diferencia);
                }

                try (PreparedStatement ps = cn.prepareStatement(sql)) {
                    ps.setInt(1, idUsuario);
                    ps.setInt(2, reserva.getCantidadEntradas());
                    ps.setInt(3, reserva.getTotal());
                    ps.setInt(4, reserva.getIdReserva());
                    int filas = ps.executeUpdate();
                    if (filas == 0) {
                        throw new SQLException("La reserva no existe o ya está cancelada.");
                    }
                }
                cn.commit();
            } catch (SQLException e) {
                cn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible modificar la reserva: " + e.getMessage(), e);
        }
    }

    @Override
    public void cancelar(Reserva reserva) throws PersistenciaException {
        String sql = "UPDATE reserva SET estado='Cancelada' " +
                     "WHERE id_reserva=? AND estado='Confirmada'";

        try (Connection cn = ConexionBD.getConnection()) {
            cn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = cn.prepareStatement(sql)) {
                    ps.setInt(1, reserva.getIdReserva());
                    int filas = ps.executeUpdate();
                    if (filas == 0) {
                        throw new SQLException("La reserva no existe o ya estaba cancelada.");
                    }
                }
                devolverCupos(cn, reserva.getEvento().getIdEvento(), reserva.getCantidadEntradas());
                cn.commit();
            } catch (SQLException e) {
                cn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible cancelar la reserva: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(int idReserva) throws PersistenciaException {
        if (idReserva <= 0) {
            throw new PersistenciaException("Identificador inválido para eliminar.");
        }
        String sql = "DELETE FROM reserva WHERE id_reserva=? AND estado='Cancelada'";

        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idReserva);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("Solo se pueden eliminar reservas canceladas.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar la reserva: " + e.getMessage(), e);
        }
    }

    private int guardarUsuario(Connection cn, Usuario usuario) throws SQLException {
        String buscar = "SELECT id_usuario FROM usuario WHERE correo=?";
        try (PreparedStatement ps = cn.prepareStatement(buscar)) {
            ps.setString(1, usuario.getCorreo());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int id = rs.getInt("id_usuario");
                    String actualizar = "UPDATE usuario SET nombre=?, telefono=? WHERE id_usuario=?";
                    try (PreparedStatement ps2 = cn.prepareStatement(actualizar)) {
                        ps2.setString(1, usuario.getNombre());
                        ps2.setString(2, usuario.getTelefono());
                        ps2.setInt(3, id);
                        ps2.executeUpdate();
                    }
                    usuario.setIdUsuario(id);
                    return id;
                }
            }
        }

        String insertar = "INSERT INTO usuario (nombre, correo, telefono) VALUES (?,?,?)";
        try (PreparedStatement ps = cn.prepareStatement(insertar, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, usuario.getNombre());
            ps.setString(2, usuario.getCorreo());
            ps.setString(3, usuario.getTelefono());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                claves.next();
                usuario.setIdUsuario(claves.getInt(1));
                return usuario.getIdUsuario();
            }
        }
    }

    // Si los cupos no alcanzan, el UPDATE no modifica filas y se lanza un error
    private void descontarCupos(Connection cn, int idEvento, int cantidad) throws SQLException {
        String sql = "UPDATE evento SET cupos_disponibles = cupos_disponibles - ? " +
                     "WHERE id_evento=? AND cupos_disponibles >= ?";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, cantidad);
            ps.setInt(2, idEvento);
            ps.setInt(3, cantidad);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No hay cupos suficientes para este evento.");
            }
        }
    }

    private void devolverCupos(Connection cn, int idEvento, int cantidad) throws SQLException {
        String sql = "UPDATE evento SET cupos_disponibles = cupos_disponibles + ? WHERE id_evento=?";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, cantidad);
            ps.setInt(2, idEvento);
            ps.executeUpdate();
        }
    }
}
