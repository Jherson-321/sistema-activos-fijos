package com.sistemaactivo.backend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;

@Schema(name = "OficinaDbf", description = "Representación de OFICINA.DBF; id es la clave interna de la API.")
public record OficinaResponse(
        @Schema(description = "Identificador interno de la API", example = "1") Long id,
        @JsonProperty("ENTIDAD") @Schema(example = "143") String ENTIDAD,
        @JsonProperty("UNIDAD") @Schema(example = "SIS") String UNIDAD,
        @JsonProperty("CODORIC") @Schema(description = "Código numérico generado automáticamente", example = "1") Integer CODORIC,
        @JsonProperty("NOMOFIC") @Schema(example = "CARRERA DE SISTEMAS") String NOMOFIC,
        @JsonProperty("OBSERV") @Schema(example = "CARRERA DE SISTEMAS CIUDADELA UNIVERSITARIA") String OBSERV,
        @JsonProperty("FEULT") @Schema(description = "Fecha de última modificación", example = "2026-12-03") LocalDate FEULT,
        @JsonProperty("USUAR") @Schema(description = "Usuario que registró la última modificación", example = "admin") String USUAR,
        @JsonProperty("API_ESTADO") @Schema(description = "1 activo; 0 inactivo", example = "1") Integer API_ESTADO
) {
    public record UnidadResumen(Long id, String codigo, String descripcion) {}
}
