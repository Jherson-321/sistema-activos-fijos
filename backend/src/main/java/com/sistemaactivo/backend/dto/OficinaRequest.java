package com.sistemaactivo.backend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(name = "OficinaRequest", description = "Campos de oficina alineados con OFICINA.DBF. El sistema asigna CODORIC, FEULT, USUAR y API_ESTADO.")
public record OficinaRequest(
        @JsonProperty("ENTIDAD") @Schema(example = "143") @NotBlank @Size(max = 20) String entidad,
        @JsonProperty("UNIDAD") @Schema(example = "SIS") @NotBlank @Size(max = 20) String unidad,
        @JsonProperty("NOMOFIC") @Schema(example = "CARRERA DE SISTEMAS") @NotBlank @Size(max = 150) String nombre,
        @JsonProperty("OBSERV") @Schema(example = "CARRERA DE SISTEMAS CIUDADELA UNIVERSITARIA") @Size(max = 500) String observacion
) {}
