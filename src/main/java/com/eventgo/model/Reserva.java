package com.eventgo.model;

import java.time.LocalDateTime;

public class Reserva {

    public static final String CONFIRMADA = "Confirmada";
    public static final String CANCELADA = "Cancelada";

    private int idReserva;
    private Usuario usuario;
    private Evento evento;
    private int cantidadEntradas;
    private int total;
    private LocalDateTime fechaReserva;
    private String estado;

    public Reserva(Usuario usuario, Evento evento, int cantidadEntradas) {
        setUsuario(usuario);
        setEvento(evento);
        setCantidadEntradas(cantidadEntradas);
        this.fechaReserva = LocalDateTime.now();
        this.estado = CONFIRMADA;
    }

    public int getIdReserva() {
        return idReserva;
    }

    public void setIdReserva(int idReserva) {
        if (idReserva < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.idReserva = idReserva;
    }

    public String getCodigo() {
        return String.format("R-%03d", idReserva);
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("La reserva debe tener un cliente.");
        }
        this.usuario = usuario;
    }

    public Evento getEvento() {
        return evento;
    }

    public void setEvento(Evento evento) {
        if (evento == null) {
            throw new IllegalArgumentException("Debe seleccionar un evento.");
        }
        this.evento = evento;
    }

    public int getCantidadEntradas() {
        return cantidadEntradas;
    }

    public void setCantidadEntradas(int cantidadEntradas) {
        if (cantidadEntradas <= 0) {
            throw new IllegalArgumentException("La cantidad de entradas debe ser mayor que cero.");
        }
        this.cantidadEntradas = cantidadEntradas;
        this.total = calcularTotal();
    }

    public int calcularTotal() {
        return evento.getPrecio() * cantidadEntradas;
    }

    public int getTotal() {
        return total;
    }

    public LocalDateTime getFechaReserva() {
        return fechaReserva;
    }

    public void setFechaReserva(LocalDateTime fechaReserva) {
        this.fechaReserva = fechaReserva;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (!CONFIRMADA.equals(estado) && !CANCELADA.equals(estado)) {
            throw new IllegalArgumentException("Estado inválido: " + estado);
        }
        this.estado = estado;
    }

    public boolean isConfirmada() {
        return CONFIRMADA.equals(estado);
    }
}
