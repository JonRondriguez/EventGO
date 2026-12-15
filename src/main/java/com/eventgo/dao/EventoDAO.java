package com.eventgo.dao;

import com.eventgo.model.Evento;

import java.util.List;

public interface EventoDAO {

    List<Evento> obtenerTodos() throws PersistenciaException;

    List<Evento> buscar(String texto, String categoria) throws PersistenciaException;

    List<String> obtenerCategorias() throws PersistenciaException;
}
