package com.sistemaactivo.backend.dto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
public record GrupoContableRequest(
 @NotBlank @Size(max=120) String nombre,
 @NotNull @PositiveOrZero Integer vidaUtilAnios,
 @Size(max=500) String observaciones,
 @NotNull Boolean depreciar,
 @NotNull Boolean actualizar,
 @Valid List<AuxiliarDato> auxiliares
) {}
