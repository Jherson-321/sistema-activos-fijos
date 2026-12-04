package com.sistemaactivo.backend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(name = "OficinaRequest", description = "Campos de oficina alineados con OFICINA.DBF. El sistema asigna CODOFIC, FEULT y USUAR; API_ESTADO queda inactivo (3) al crear o modificar.")
public record OficinaRequest(
        @JsonProperty("ENTIDAD") @Schema(example = "143", maxLength = 4) @NotBlank @Size(max = 4) String entidad,
        @JsonProperty("UNIDAD") @Schema(example = "SIS", maxLength = 5) @NotBlank @Size(max = 5) String unidad,
        @JsonProperty("NOMOFIC") @Schema(example = "CARRERA DE SISTEMAS", maxLength = 65) @NotBlank @Size(max = 65) String nombre,
        @JsonProperty("OBSERV") @Schema(description = "Campo memo DBF (M), sin longitud fija.", example = "CARRERA DE SISTEMAS CIUDADELA UNIVERSITARIA") String observacion
) {}
