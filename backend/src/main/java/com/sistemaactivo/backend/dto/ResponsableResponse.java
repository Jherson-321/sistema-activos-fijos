package com.sistemaactivo.backend.dto;

public record ResponsableResponse(Long id, String nombre, String cargo, String ci, String expedido, OficinaResumen oficina, Boolean activo) {
    public record OficinaResumen(Long id, String codigo, String nombre, OficinaResponse.UnidadResumen unidad) {}
}
