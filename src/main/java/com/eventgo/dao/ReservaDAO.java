package com.eventgo.dao;

import com.eventgo.model.Reserva;

import java.util.List;

public interface ReservaDAO {

    List<Reserva> buscar(String texto) throws PersistenciaException;

    void insertar(Reserva reserva) throws PersistenciaException;

    void actualizar(Reserva reserva, int cantidadAnterior) throws PersistenciaException;

    void cancelar(Reserva reserva) throws PersistenciaException;

    void eliminar(int idReserva) throws PersistenciaException;
}
