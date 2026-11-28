package com.sistemaactivo.backend.controller;

import com.sistemaactivo.backend.dto.OficinaResponse;
import com.sistemaactivo.backend.entity.Oficina;
import com.sistemaactivo.backend.entity.Unidad;
import com.sistemaactivo.backend.repository.OficinaRepository;
import com.sistemaactivo.backend.repository.UnidadRepository;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController
@RequestMapping("/api/oficinas")
@CrossOrigin(origins = "http://localhost:5173")
@Transactional
public class OficinaController {
    private final OficinaRepository repository;
    private final UnidadRepository unidadRepository;

    public OficinaController(OficinaRepository repository, UnidadRepository unidadRepository) {
        this.repository = repository;
        this.unidadRepository = unidadRepository;
    }

    @GetMapping
    public List<OficinaResponse> listar() {
        return repository.findAll().stream().map(this::respuesta).toList();
    }

    @GetMapping("/{id}")
    public OficinaResponse buscar(@PathVariable Long id) { return respuesta(obtener(id)); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OficinaResponse crear(@RequestBody Oficina dato) {
        dato.setId(null);
        Unidad unidad = obtenerUnidad(dato);
        validar(dato, unidad, null);
        dato.setCodigo(dato.getCodigo().trim());
        dato.setNombre(dato.getNombre().trim());
        dato.setUnidad(unidad);
        return respuesta(repository.save(dato));
    }

    @PutMapping("/{id}")
    public OficinaResponse actualizar(@PathVariable Long id, @RequestBody Oficina dato) {
        dato.setId(obtener(id).getId());
        Unidad unidad = obtenerUnidad(dato);
        validar(dato, unidad, id);
        dato.setCodigo(dato.getCodigo().trim());
        dato.setNombre(dato.getNombre().trim());
        dato.setUnidad(unidad);
        return respuesta(repository.save(dato));
    }

    @PatchMapping("/{id}/activar")
    public OficinaResponse activar(@PathVariable Long id) {
        Oficina oficina = obtener(id);
        oficina.setActiva(true);
        return respuesta(repository.save(oficina));
    }

    @PatchMapping("/{id}/inactivar")
    public OficinaResponse inactivar(@PathVariable Long id) {
        Oficina oficina = obtener(id);
        oficina.setActiva(false);
        return respuesta(repository.save(oficina));
    }

    private Oficina obtener(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Oficina no encontrada: " + id));
    }

    private Unidad obtenerUnidad(Oficina dato) {
        if (dato.getUnidad() == null || dato.getUnidad().getId() == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debes seleccionar una unidad administrativa.");
        return unidadRepository.findById(dato.getUnidad().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "La unidad seleccionada no existe."));
    }

    private void validar(Oficina dato, Unidad unidad, Long id) {
        if (dato.getCodigo() == null || dato.getCodigo().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Escribe el código de la oficina.");
        if (dato.getNombre() == null || dato.getNombre().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Escribe el nombre de la oficina.");
        if (dato.getCodigo().trim().length() > 20 || dato.getNombre().trim().length() > 150)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El código admite 20 caracteres y el nombre 150.");
        boolean duplicada = id == null
                ? repository.existsByUnidad_IdAndCodigoIgnoreCase(unidad.getId(), dato.getCodigo().trim())
                : repository.existsByUnidad_IdAndCodigoIgnoreCaseAndIdNot(unidad.getId(), dato.getCodigo().trim(), id);
        if (duplicada)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una oficina con ese código para esta unidad.");
    }

    private OficinaResponse respuesta(Oficina oficina) {
        Unidad unidad = oficina.getUnidad();
        OficinaResponse.UnidadResumen resumen = unidad == null ? null
                : new OficinaResponse.UnidadResumen(unidad.getId(), unidad.getCodigo(), unidad.getDescripcion());
        return new OficinaResponse(oficina.getId(), oficina.getCodigo(), oficina.getNombre(), oficina.getObservacion(), resumen, oficina.getActiva());
    }
}
