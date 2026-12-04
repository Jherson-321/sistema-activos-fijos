package com.sistemaactivo.backend.controller;

import com.sistemaactivo.backend.dto.OficinaRequest;
import com.sistemaactivo.backend.dto.OficinaResponse;
import com.sistemaactivo.backend.entity.Oficina;
import com.sistemaactivo.backend.entity.Unidad;
import com.sistemaactivo.backend.repository.ActivoFijoRepository;
import com.sistemaactivo.backend.repository.OficinaRepository;
import com.sistemaactivo.backend.repository.UnidadRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/oficinas")

@Transactional
public class OficinaController {
    private final OficinaRepository repository;
    private final UnidadRepository unidadRepository;
    private final ActivoFijoRepository activos;

    public OficinaController(OficinaRepository repository, UnidadRepository unidadRepository, ActivoFijoRepository activos) {
        this.repository = repository;
        this.unidadRepository = unidadRepository;
        this.activos = activos;
    }

    @GetMapping
    public List<OficinaResponse> listar() { return repository.findAll().stream().map(this::respuesta).toList(); }

    @GetMapping("/{id}")
    public OficinaResponse buscar(@PathVariable Long id) { return respuesta(obtener(id)); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OficinaResponse crear(@Valid @RequestBody OficinaRequest dato) {
        Unidad unidad = obtenerUnidad(dato.unidad());
        validarNombreYEntidad(dato, unidad, null);
        Oficina oficina = new Oficina();
        oficina.setEntidad(dato.entidad().trim());
        oficina.setUnidad(unidad);
        oficina.setCodigo(Integer.toString(siguienteCodigo(unidad.getId())));
        oficina.setNombre(dato.nombre().trim());
        oficina.setObservacion(normalizarObservacion(dato.observacion()));
        oficina.setActiva(false);
        actualizarAuditoria(oficina);
        return respuesta(repository.save(oficina));
    }

    @PutMapping("/{id}")
    public OficinaResponse actualizar(@PathVariable Long id, @Valid @RequestBody OficinaRequest dato) {
        Oficina oficina = obtener(id);
        Unidad unidad = obtenerUnidad(dato.unidad());
        validarNombreYEntidad(dato, unidad, id);
        if (Boolean.TRUE.equals(oficina.getActiva()) && activos.existsByOficina_Id(id))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No se puede modificar la oficina porque tiene activos fijos asignados y debe quedar inactiva.");
        boolean cambioUnidad = !oficina.getUnidad().getId().equals(unidad.getId());
        if (cambioUnidad) oficina.setCodigo(Integer.toString(siguienteCodigo(unidad.getId())));
        oficina.setEntidad(dato.entidad().trim());
        oficina.setUnidad(unidad);
        oficina.setNombre(dato.nombre().trim());
        oficina.setObservacion(normalizarObservacion(dato.observacion()));
        oficina.setActiva(false);
        actualizarAuditoria(oficina);
        return respuesta(repository.save(oficina));
    }

    @PatchMapping("/{id}/activar")
    public OficinaResponse activar(@PathVariable Long id) {
        Oficina oficina = obtener(id);
        oficina.setActiva(true);
        actualizarAuditoria(oficina);
        return respuesta(repository.save(oficina));
    }

    @PatchMapping("/{id}/inactivar")
    public OficinaResponse inactivar(@PathVariable Long id) {
        Oficina oficina = obtener(id);
        if (activos.existsByOficina_Id(id))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No se puede inactivar la oficina porque tiene activos fijos asignados.");
        oficina.setActiva(false);
        actualizarAuditoria(oficina);
        return respuesta(repository.save(oficina));
    }

    private int siguienteCodigo(Long unidadId) {
        int siguiente = repository.findAllByUnidad_Id(unidadId).stream()
                .map(Oficina::getCodigo).filter(c -> c != null && c.matches("\\d+"))
                .mapToInt(Integer::parseInt).max().orElse(0) + 1;
        if (siguiente > 9999)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La unidad alcanzó el límite de códigos CODOFIC (N(4)).");
        return siguiente;
    }

    private Oficina obtener(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Oficina no encontrada: " + id));
    }

    private Unidad obtenerUnidad(String codigo) {
        if (codigo == null || codigo.isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debes seleccionar una unidad administrativa.");
        return unidadRepository.findAll().stream().filter(u -> u.getCodigo().equalsIgnoreCase(codigo.trim())).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "La unidad seleccionada no existe."));
    }

    private void validarNombreYEntidad(OficinaRequest dato, Unidad unidad, Long excluirId) {
        if (dato.entidad() == null || dato.entidad().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Escribe el código de entidad.");
        if (dato.nombre() == null || dato.nombre().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Escribe el nombre de la oficina.");
        if (dato.entidad().trim().length() > 4 || dato.unidad().trim().length() > 5 || dato.nombre().trim().length() > 65)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ENTIDAD admite 4, UNIDAD 5 y NOMOFIC 65 caracteres según OFICINA.DBF.");
        String nombreNormalizado = dato.nombre().trim();
        boolean duplicado = repository.findAllByUnidad_Id(unidad.getId()).stream()
                .filter(otra -> excluirId == null || !excluirId.equals(otra.getId()))
                .anyMatch(otra -> otra.getNombre() != null && otra.getNombre().trim().equalsIgnoreCase(nombreNormalizado));
        if (duplicado)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El nombre de la oficina ya fue registrado.");
    }

    private String normalizarObservacion(String observacion) {
        return observacion == null || observacion.isBlank() ? null : observacion.trim();
    }

    private void actualizarAuditoria(Oficina oficina) {
        oficina.setFechaUltimaModificacion(LocalDate.now());
        oficina.setUsuario("admin");
    }

    private OficinaResponse respuesta(Oficina oficina) {
        Unidad unidad = oficina.getUnidad();
        Integer codigo = oficina.getCodigo() != null && oficina.getCodigo().matches("\\d+")
                ? Integer.valueOf(oficina.getCodigo()) : null;
        return new OficinaResponse(oficina.getId(), oficina.getEntidad(), unidad == null ? null : unidad.getCodigo(), codigo,
                oficina.getNombre(), oficina.getObservacion(), oficina.getFechaUltimaModificacion(), oficina.getUsuario(),
                Boolean.TRUE.equals(oficina.getActiva()) ? 1 : 3);
    }
}
