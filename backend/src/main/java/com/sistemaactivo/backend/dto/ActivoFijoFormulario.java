package com.sistemaactivo.backend.dto;

import com.sistemaactivo.backend.entity.EstadoActivo;
import java.math.BigDecimal;
import java.time.LocalDate;

public record ActivoFijoFormulario(
        Long id,
        String codigo,
        String codigoAdicional,
        LocalDate fechaIncorporacion,
        BigDecimal indiceUfv,
        String descripcion,
        Long auxiliarId,
        Long grupoId,
        String auxiliarCodigo,
        String auxiliarNombre,
        String grupoNombre,
        Integer vidaUtilAnios,
        Boolean depreciar,
        Boolean actualizar,
        Long oficinaId,
        String oficinaNombre,
        Long responsableId,
        String responsableNombre,
        String cargo,
        String idBien,
        Long organismoFinanciadorId,
        String numeroConvenio,
        BigDecimal costoInicial,
        BigDecimal depreciacionAcumuladaInicial,
        BigDecimal factorActual,
        BigDecimal valorActual,
        Integer vidaUtilDias,
        BigDecimal porcentajeDepreciacion,
        BigDecimal depreciacionGestion,
        BigDecimal depreciacionAcumulada,
        BigDecimal valorNeto,
        LocalDate fechaCalculo,
        BigDecimal ufvCalculado,
        String observaciones,
        String estadoFisico,
        EstadoActivo estado) {}
