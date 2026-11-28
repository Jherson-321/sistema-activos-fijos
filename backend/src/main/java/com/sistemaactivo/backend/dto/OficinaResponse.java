package com.sistemaactivo.backend.dto;

public record OficinaResponse(Long id, String codigo, String nombre, String observacion, UnidadResumen unidad, Boolean activa) {
    public record UnidadResumen(Long id, String codigo, String descripcion) {}
}
