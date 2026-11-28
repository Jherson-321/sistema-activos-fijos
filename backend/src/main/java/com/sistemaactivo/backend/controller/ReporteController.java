package com.sistemaactivo.backend.controller;

import com.sistemaactivo.backend.dto.ActivoFijoDto;
import com.sistemaactivo.backend.entity.ActivoFijo;
import com.sistemaactivo.backend.repository.ActivoFijoRepository;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;

@RestController
@RequestMapping("/api/reportes")
@CrossOrigin(origins="http://localhost:5173")
public class ReporteController {
    private final ActivoFijoRepository activos;
    public ReporteController(ActivoFijoRepository activos){this.activos=activos;}

    @GetMapping("/activos-fijos")
    @Transactional(readOnly=true)
    public List<ActivoFijoDto> activosFijos(
            @RequestParam(required=false) Long grupoId,
            @RequestParam(required=false) Long auxiliarId,
            @RequestParam(required=false) Long activoId,
            @RequestParam(required=false) Long oficinaId,
            @RequestParam(required=false) Long responsableId,
            @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate hasta) {
        Stream<ActivoFijo> resultado=activos.findAll().stream();
        if(grupoId!=null) resultado=resultado.filter(a->a.getAuxiliar().getGrupo().getId().equals(grupoId));
        if(auxiliarId!=null) resultado=resultado.filter(a->a.getAuxiliar().getId().equals(auxiliarId));
        if(activoId!=null) resultado=resultado.filter(a->a.getId().equals(activoId));
        if(oficinaId!=null) resultado=resultado.filter(a->a.getOficina().getId().equals(oficinaId));
        if(responsableId!=null) resultado=resultado.filter(a->a.getResponsable().getId().equals(responsableId));
        if(desde!=null) resultado=resultado.filter(a->!a.getFechaIncorporacion().isBefore(desde));
        if(hasta!=null) resultado=resultado.filter(a->!a.getFechaIncorporacion().isAfter(hasta));
        return resultado.map(a->new ActivoFijoDto(a.getId(),a.getCodigo(),a.getDescripcion(),a.getValorActual(),a.getEstado())).toList();
    }
}
