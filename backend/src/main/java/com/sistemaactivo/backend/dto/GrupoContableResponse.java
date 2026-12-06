package com.sistemaactivo.backend.dto;
import java.util.List;
public record GrupoContableResponse(Long id, Integer codigo, String nombre, Integer vidaUtilAnios, String observaciones, Boolean depreciar, Boolean actualizar, Boolean activo, List<AuxiliarRespuesta> auxiliares) {
 public record AuxiliarRespuesta(Long id, String codigo, String nombre, Boolean activo) {}
}
