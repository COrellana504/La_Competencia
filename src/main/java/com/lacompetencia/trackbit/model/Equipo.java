package com.lacompetencia.trackbit.model;

/** Representa un equipo del inventario. */
public record Equipo(int id, String numeroSerie, String tipo, String marca, String modelo,
                     String ubicacion, String estado, String fechaAlta, String fechaBaja,
                     String procesador, String memoriaRam, String almacenamiento) {
    public String codigo() { return "EQ-" + String.format("%03d", id); }
}
