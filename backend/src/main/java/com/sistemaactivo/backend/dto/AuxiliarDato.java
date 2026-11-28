package com.sistemaactivo.backend.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
public record AuxiliarDato(@NotBlank @Size(max=30) String codigo, @NotBlank @Size(max=150) String nombre) {}