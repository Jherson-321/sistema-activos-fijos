package com.sistemaactivo.backend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;

@Schema(name = "OficinaDbf", description = "Representación de OFICINA.DBF; id es la clave interna de la API.")
public record OficinaResponse(
        @Schema(description = "Identificador interno de la API", example = "1") Long id,
        @JsonProperty("ENTIDAD") @Schema(example = "143") String ENTIDAD,
        @JsonProperty("UNIDAD") @Schema(example = "SIS") String UNIDAD,
        @JsonProperty("CODOFIC") @Schema(description = "Campo numérico DBF N(4), generado automáticamente", example = "1", maximum = "9999") Integer CODOFIC,
        @JsonProperty("NOMOFIC") @Schema(example = "CARRERA DE SISTEMAS", maxLength = 65) String NOMOFIC,
        @JsonProperty("OBSERV") @Schema(description = "Campo memo DBF (M), sin longitud fija", example = "CARRERA DE SISTEMAS CIUDADELA UNIVERSITARIA") String OBSERV,
        @JsonProperty("FEULT") @Schema(description = "Fecha de última modificación", example = "2026-12-03") LocalDate FEULT,
        @JsonProperty("USUAR") @Schema(description = "Usuario que registró la última modificación", example = "admin") String USUAR,
        @JsonProperty("API_ESTADO") @Schema(description = "1 activo; 3 inactivo, según OFICINA.DBF", example = "1", allowableValues = {"1", "3"}) Integer API_ESTADO
) {
    public record UnidadResumen(Long id, String codigo, String descripcion) {}
}
