package com.eventgo.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Evento {

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("EEE d MMM · HH:mm", Locale.forLanguageTag("es-CL"));

    private int idEvento;
    private String nombre;
    private String artista;
    private String categoria;
    private LocalDateTime fecha;
    private String lugar;
    private int precio;
    private int capacidad;
    private int cuposDisponibles;

    public Evento(String nombre, String artista, String categoria, LocalDateTime fecha,
                  String lugar, int precio, int capacidad, int cuposDisponibles) {
        setNombre(nombre);
        this.artista = artista;
        setCategoria(categoria);
        this.fecha = fecha;
        setLugar(lugar);
        setPrecio(precio);
        setCapacidad(capacidad);
        setCuposDisponibles(cuposDisponibles);
    }

    public int getIdEvento() {
        return idEvento;
    }

    public void setIdEvento(int idEvento) {
        if (idEvento < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.idEvento = idEvento;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del evento no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public String getArtista() {
        return artista;
    }

    public void setArtista(String artista) {
        this.artista = artista;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        if (categoria == null || categoria.isBlank()) {
            throw new IllegalArgumentException("La categoría no puede estar vacía.");
        }
        this.categoria = categoria;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public String getLugar() {
        return lugar;
    }

    public void setLugar(String lugar) {
        if (lugar == null || lugar.isBlank()) {
            throw new IllegalArgumentException("El lugar no puede estar vacío.");
        }
        this.lugar = lugar.trim();
    }

    public int getPrecio() {
        return precio;
    }

    public void setPrecio(int precio) {
        if (precio < 0) {
            throw new IllegalArgumentException("El precio no puede ser negativo.");
        }
        this.precio = precio;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public void setCapacidad(int capacidad) {
        if (capacidad <= 0) {
            throw new IllegalArgumentException("La capacidad debe ser mayor que cero.");
        }
        this.capacidad = capacidad;
    }

    public int getCuposDisponibles() {
        return cuposDisponibles;
    }

    public void setCuposDisponibles(int cuposDisponibles) {
        if (cuposDisponibles < 0 || cuposDisponibles > capacidad) {
            throw new IllegalArgumentException("Los cupos deben estar entre 0 y la capacidad del evento.");
        }
        this.cuposDisponibles = cuposDisponibles;
    }

    public boolean isAgotado() {
        return cuposDisponibles == 0;
    }

    public boolean isRealizado() {
        return fecha != null && fecha.isBefore(LocalDateTime.now());
    }

    public boolean isDisponible() {
        return !isAgotado() && !isRealizado();
    }

    public String getFechaTexto() {
        if (fecha == null) {
            return "";
        }
        return fecha.format(FORMATO_FECHA);
    }

    public String getCuposTexto() {
        if (isRealizado()) {
            return "Finalizado";
        }
        if (isAgotado()) {
            return "Agotado";
        }
        return cuposDisponibles + " cupos";
    }

    @Override
    public String toString() {
        return nombre;
    }
}
