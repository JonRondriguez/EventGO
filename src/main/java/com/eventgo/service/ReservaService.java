package com.eventgo.service;

import com.eventgo.dao.PersistenciaException;
import com.eventgo.dao.ReservaDAO;
import com.eventgo.dao.ReservaDAOMySQL;
import com.eventgo.model.Evento;
import com.eventgo.model.Reserva;
import com.eventgo.model.Usuario;

import java.util.List;

public class ReservaService {

    private final ReservaDAO dao = new ReservaDAOMySQL();

    public List<Reserva> buscar(String texto) throws PersistenciaException {
        return dao.buscar(texto);
    }

    public Reserva crearReserva(Evento evento, String nombre, String correo,
                                String telefono, int cantidad) throws PersistenciaException {
        if (evento == null) {
            throw new IllegalArgumentException("Debe seleccionar un evento.");
        }
        if (evento.isRealizado()) {
            throw new IllegalArgumentException("El evento ya se realizó; no se pueden hacer reservas.");
        }
        if (evento.isAgotado()) {
            throw new IllegalArgumentException("El evento está agotado.");
        }
        Usuario usuario = new Usuario(nombre, correo, telefono);
        validarCantidad(cantidad, evento.getCuposDisponibles());
        Reserva reserva = new Reserva(usuario, evento, cantidad);
        dao.insertar(reserva);
        return reserva;
    }

    public void modificarReserva(Reserva reserva, String nombre, String correo,
                                 String telefono, int nuevaCantidad) throws PersistenciaException {
        if (!reserva.isConfirmada()) {
            throw new IllegalArgumentException("Solo se pueden modificar reservas confirmadas.");
        }
        if (reserva.getEvento().isRealizado()) {
            throw new IllegalArgumentException("El evento ya se realizó; la reserva no se puede modificar.");
        }
        // Máximo = cupos libres + las entradas que esta reserva ya tiene
        validarCantidad(nuevaCantidad, calcularMaximo(reserva));

        Usuario usuario = new Usuario(nombre, correo, telefono);

        Usuario usuarioAnterior = reserva.getUsuario();
        int cantidadAnterior = reserva.getCantidadEntradas();

        reserva.setUsuario(usuario);
        reserva.setCantidadEntradas(nuevaCantidad);
        try {
            dao.actualizar(reserva, cantidadAnterior);
        } catch (PersistenciaException e) {
            // Si falla la base de datos, el objeto vuelve a sus valores anteriores
            reserva.setUsuario(usuarioAnterior);
            reserva.setCantidadEntradas(cantidadAnterior);
            throw e;
        }
    }

    public void cancelarReserva(Reserva reserva) throws PersistenciaException {
        if (!reserva.isConfirmada()) {
            throw new IllegalArgumentException("La reserva ya está cancelada.");
        }
        dao.cancelar(reserva);
    }

    public void eliminarReserva(Reserva reserva) throws PersistenciaException {
        if (reserva.isConfirmada()) {
            throw new IllegalArgumentException("Primero cancela la reserva para poder eliminarla.");
        }
        dao.eliminar(reserva.getIdReserva());
    }

    public int calcularMaximo(Reserva reserva) {
        return reserva.getEvento().getCuposDisponibles() + reserva.getCantidadEntradas();
    }

    private void validarCantidad(int cantidad, int maximo) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad de entradas debe ser mayor que cero.");
        }
        if (cantidad > maximo) {
            throw new IllegalArgumentException("No hay cupos suficientes. Máximo permitido: " + maximo + ".");
        }
    }
}
