package com.sistemaactivo.backend.dto;
import com.sistemaactivo.backend.entity.EstadoActivo;
import java.math.BigDecimal;
public record ActivoFijoDto(Long id,String codigo,String descripcion,BigDecimal valorActual,EstadoActivo estado) {}
