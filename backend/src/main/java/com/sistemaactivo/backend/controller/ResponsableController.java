package com.sistemaactivo.backend.controller;

import com.sistemaactivo.backend.dto.OficinaResponse;
import com.sistemaactivo.backend.dto.ResponsableResponse;
import com.sistemaactivo.backend.entity.Oficina;
import com.sistemaactivo.backend.entity.Responsable;
import com.sistemaactivo.backend.entity.Unidad;
import com.sistemaactivo.backend.repository.OficinaRepository;
import com.sistemaactivo.backend.repository.ResponsableRepository;
import com.sistemaactivo.backend.repository.ActivoFijoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/responsables")

@Transactional
public class ResponsableController {
    private static final Set<String> DEPARTAMENTOS = Set.of("CHQ", "CBB", "LPZ", "ORU", "PAN", "PTS", "SCZ", "TJA", "BEN");
    private final ResponsableRepository repository;
    private final OficinaRepository oficinaRepository;
    private final ActivoFijoRepository activos;

    public ResponsableController(ResponsableRepository repository, OficinaRepository oficinaRepository, ActivoFijoRepository activos) {
        this.repository = repository;
        this.oficinaRepository = oficinaRepository;
        this.activos = activos;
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
        if (activos.existsByResponsable_Id(id))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No se puede inactivar el responsable porque tiene activos fijos asignados.");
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
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Se debe seleccionar un lugar de expedición.");
        if (!DEPARTAMENTOS.contains(dato.getExpedido().trim().toUpperCase()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecciona una de las abreviaturas válidas de departamento: CHQ, CBB, LPZ, ORU, PAN, PTS, SCZ, TJA o BEN.");
        String ci = dato.getCi().trim();
        if (ci.length() < 6)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La cedula debe al menos tener 6 digitos.");
        boolean duplicado = id == null ? repository.existsByCiIgnoreCase(ci) : repository.existsByCiIgnoreCaseAndIdNot(ci, id);
        if (duplicado)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El responsable ya fue registrado.");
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
