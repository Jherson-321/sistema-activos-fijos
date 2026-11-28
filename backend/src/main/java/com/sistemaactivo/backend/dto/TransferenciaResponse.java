package com.sistemaactivo.backend.dto;

import com.sistemaactivo.backend.entity.EstadoMovimiento;
import java.time.LocalDate;

public record TransferenciaResponse(Long id, Long activoId, String activoCodigo, Long oficinaOrigenId,
                                    String oficinaOrigen, Long oficinaDestinoId, String oficinaDestino,
                                    Long responsableOrigenId, String responsableOrigen, Long responsableDestinoId,
                                    String responsableDestino, LocalDate fecha, String observacion,
                                    EstadoMovimiento estado) {}
