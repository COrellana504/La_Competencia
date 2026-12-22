package com.lacompetencia.trackbit.model;

/** Registro de préstamo. */
public record Prestamo(int id, int idEquipo, int idArrendatario, String usuario,
                       String perfil, String equipo, String modelo, String salida,
                       String limite, String devolucion) {
    public String codigo() { return "PR-" + String.format("%03d", id); }
}
