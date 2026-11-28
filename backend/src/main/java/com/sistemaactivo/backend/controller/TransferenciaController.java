package com.sistemaactivo.backend.controller;

import com.sistemaactivo.backend.dto.TransferenciaResponse;
import com.sistemaactivo.backend.entity.*;
import com.sistemaactivo.backend.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/transferencias")
@CrossOrigin(origins = "http://localhost:5173")
@Transactional
public class TransferenciaController {
    private final TransferenciaRepository repository;
    private final ActivoFijoRepository activos;
    private final OficinaRepository oficinas;
    private final ResponsableRepository responsables;

    public TransferenciaController(TransferenciaRepository repository, ActivoFijoRepository activos,
                                   OficinaRepository oficinas, ResponsableRepository responsables) {
        this.repository = repository; this.activos = activos; this.oficinas = oficinas; this.responsables = responsables;
    }

    @GetMapping
    public List<TransferenciaResponse> listar() { return repository.findAll().stream().map(this::respuesta).toList(); }

    @GetMapping("/{id}")
    public TransferenciaResponse buscar(@PathVariable Long id) { return respuesta(obtener(id)); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransferenciaResponse crear(@RequestBody Transferencia dato) {
        dato.setId(null);
        aplicarRelaciones(dato);
        dato.setEstado(EstadoMovimiento.PENDIENTE);
        if (dato.getFecha() == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecciona la fecha de transferencia.");
        return respuesta(repository.save(dato));
    }

    @PutMapping("/{id}")
    public TransferenciaResponse actualizar(@PathVariable Long id, @RequestBody Transferencia dato) {
        dato.setId(obtener(id).getId());
        aplicarRelaciones(dato);
        if (dato.getFecha() == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecciona la fecha de transferencia.");
        return respuesta(repository.save(dato));
    }

    private void aplicarRelaciones(Transferencia dato) {
        dato.setActivo(activos.findById(id(dato.getActivo(), "activo")).orElseThrow(() -> bad("El activo seleccionado no existe.")));
        dato.setOficinaOrigen(oficinas.findById(id(dato.getOficinaOrigen(), "oficina de origen")).orElseThrow(() -> bad("La oficina de origen no existe.")));
        dato.setOficinaDestino(oficinas.findById(id(dato.getOficinaDestino(), "oficina de destino")).orElseThrow(() -> bad("La oficina de destino no existe.")));
        dato.setResponsableOrigen(responsables.findById(id(dato.getResponsableOrigen(), "responsable de origen")).orElseThrow(() -> bad("El responsable de origen no existe.")));
        dato.setResponsableDestino(responsables.findById(id(dato.getResponsableDestino(), "responsable de destino")).orElseThrow(() -> bad("El responsable de destino no existe.")));
        if (!dato.getResponsableOrigen().getOficina().getId().equals(dato.getOficinaOrigen().getId())
                || !dato.getResponsableDestino().getOficina().getId().equals(dato.getOficinaDestino().getId()))
            throw bad("Cada responsable debe pertenecer a su oficina correspondiente.");
        if (dato.getOficinaOrigen().getId().equals(dato.getOficinaDestino().getId()))
            throw bad("La oficina de destino debe ser distinta a la de origen.");
    }

    private Long id(Object relation, String name) {
        if (relation == null) throw bad("Selecciona " + name + ".");
        Long value = switch (relation) {
            case ActivoFijo a -> a.getId(); case Oficina o -> o.getId(); case Responsable r -> r.getId(); default -> null;
        };
        if (value == null) throw bad("Selecciona " + name + ".");
        return value;
    }

    private Transferencia obtener(Long id) { return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transferencia no encontrada.")); }
    private ResponseStatusException bad(String message) { return new ResponseStatusException(HttpStatus.BAD_REQUEST, message); }

    private TransferenciaResponse respuesta(Transferencia t) {
        return new TransferenciaResponse(t.getId(), t.getActivo().getId(), t.getActivo().getCodigo(),
                t.getOficinaOrigen().getId(), t.getOficinaOrigen().getNombre(), t.getOficinaDestino().getId(), t.getOficinaDestino().getNombre(),
                t.getResponsableOrigen().getId(), t.getResponsableOrigen().getNombre(), t.getResponsableDestino().getId(),
                t.getResponsableDestino().getNombre(), t.getFecha(), t.getObservacion(), t.getEstado());
    }
}
