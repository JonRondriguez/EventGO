package com.eventgo.model;

public class Usuario {

    private int idUsuario;
    private String nombre;
    private String correo;
    private String telefono;

    public Usuario(String nombre, String correo, String telefono) {
        setNombre(nombre);
        setCorreo(correo);
        setTelefono(telefono);
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        if (idUsuario < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.idUsuario = idUsuario;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("Debe ingresar el nombre completo del cliente.");
        }
        this.nombre = nombre.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || correo.isBlank()) {
            throw new IllegalArgumentException("Debe ingresar el correo del cliente.");
        }
        String texto = correo.trim();
        int posArroba = texto.indexOf("@");
        int posPunto = texto.lastIndexOf(".");
        if (posArroba < 1 || posPunto < posArroba + 2 || posPunto == texto.length() - 1) {
            throw new IllegalArgumentException("El correo debe tener formato nombre@dominio.cl");
        }
        this.correo = texto;
    }

    public String getTelefono() {
        return telefono;
    }

    // Opcional; si se escribe, debe tener de 8 a 12 dígitos. Ejemplo: "+56 9 1234 5678"
    public void setTelefono(String telefono) {
        if (telefono == null || telefono.isBlank()) {
            this.telefono = "";
            return;
        }
        String texto = telefono.trim();
        int digitos = 0;
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (Character.isDigit(c)) {
                digitos++;
            } else if (c == ' ' || (c == '+' && i == 0)) {
                // espacio, o + en la primera posición: permitido
            } else {
                throw new IllegalArgumentException("El teléfono solo puede tener números, espacios y + al inicio.");
            }
        }
        if (digitos < 8 || digitos > 12) {
            throw new IllegalArgumentException("El teléfono debe tener entre 8 y 12 dígitos.");
        }
        this.telefono = texto;
    }
}
