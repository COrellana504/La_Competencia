package com.lacompetencia.trackbit.model;

/** Avería registrada en el centro. */
public record Incidencia(int id, int idEquipo, int idArrendatario, String descripcion,
                         String estado, String fechaApertura, String fechaCierre,
                         String solucion, String equipo, String modelo, String ubicacion) {
    public String codigo() { return "IN-" + String.format("%03d", id); }
}
