package com.sistemaactivo.backend.controller;

import com.sistemaactivo.backend.dto.OficinaResponse;
import com.sistemaactivo.backend.dto.ResponsableResponse;
import com.sistemaactivo.backend.entity.Oficina;
import com.sistemaactivo.backend.entity.Responsable;
import com.sistemaactivo.backend.entity.Unidad;
import com.sistemaactivo.backend.repository.OficinaRepository;
import com.sistemaactivo.backend.repository.ResponsableRepository;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController
@RequestMapping("/api/responsables")
@CrossOrigin(origins = "http://localhost:5173")
@Transactional
public class ResponsableController {
    private final ResponsableRepository repository;
    private final OficinaRepository oficinaRepository;

    public ResponsableController(ResponsableRepository repository, OficinaRepository oficinaRepository) {
        this.repository = repository;
        this.oficinaRepository = oficinaRepository;
    }

    @GetMapping
    public List<ResponsableResponse> listar() {
        return repository.findAll().stream().map(this::respuesta).toList();
    }

    @GetMapping("/{id}")
    public ResponsableResponse buscar(@PathVariable Long id) { return respuesta(obtener(id)); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponsableResponse crear(@RequestBody Responsable dato) {
        dato.setId(null);
        Oficina oficina = obtenerOficina(dato);
        validar(dato, null);
        dato.setNombre(dato.getNombre().trim());
        dato.setCargo(dato.getCargo().trim());
        dato.setCi(dato.getCi().trim());
        dato.setExpedido(dato.getExpedido().trim().toUpperCase());
        dato.setOficina(oficina);
        return respuesta(repository.save(dato));
    }

    @PutMapping("/{id}")
    public ResponsableResponse actualizar(@PathVariable Long id, @RequestBody Responsable dato) {
        dato.setId(obtener(id).getId());
        Oficina oficina = obtenerOficina(dato);
        validar(dato, id);
        dato.setNombre(dato.getNombre().trim());
        dato.setCargo(dato.getCargo().trim());
        dato.setCi(dato.getCi().trim());
        dato.setExpedido(dato.getExpedido().trim().toUpperCase());
        dato.setOficina(oficina);
        return respuesta(repository.save(dato));
    }

    @PatchMapping("/{id}/activar")
    public ResponsableResponse activar(@PathVariable Long id) {
        Responsable dato = obtener(id);
        dato.setActivo(true);
        return respuesta(repository.save(dato));
    }

    @PatchMapping("/{id}/inactivar")
    public ResponsableResponse inactivar(@PathVariable Long id) {
        Responsable dato = obtener(id);
        dato.setActivo(false);
        return respuesta(repository.save(dato));
    }

    private Responsable obtener(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Responsable no encontrado: " + id));
    }

    private Oficina obtenerOficina(Responsable dato) {
        if (dato.getOficina() == null || dato.getOficina().getId() == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debes seleccionar una oficina.");
        return oficinaRepository.findById(dato.getOficina().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "La oficina seleccionada no existe."));
    }

    private void validar(Responsable dato, Long id) {
        if (dato.getNombre() == null || dato.getNombre().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Escribe el nombre del responsable.");
        if (dato.getCargo() == null || dato.getCargo().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Escribe el cargo del responsable.");
        if (dato.getCi() == null || dato.getCi().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Escribe el CI del responsable.");
        if (dato.getExpedido() == null || dato.getExpedido().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecciona el lugar de expedición.");
        String ci = dato.getCi().trim();
        boolean duplicado = id == null ? repository.existsByCiIgnoreCase(ci) : repository.existsByCiIgnoreCaseAndIdNot(ci, id);
        if (duplicado)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un responsable con ese CI.");
    }

    private ResponsableResponse respuesta(Responsable responsable) {
        Oficina oficina = responsable.getOficina();
        Unidad unidad = oficina == null ? null : oficina.getUnidad();
        OficinaResponse.UnidadResumen unidadResumen = unidad == null ? null
                : new OficinaResponse.UnidadResumen(unidad.getId(), unidad.getCodigo(), unidad.getDescripcion());
        ResponsableResponse.OficinaResumen oficinaResumen = oficina == null ? null
                : new ResponsableResponse.OficinaResumen(oficina.getId(), oficina.getCodigo(), oficina.getNombre(), unidadResumen);
        return new ResponsableResponse(responsable.getId(), responsable.getNombre(), responsable.getCargo(), responsable.getCi(),
                responsable.getExpedido(), oficinaResumen, responsable.getActivo());
    }
}
