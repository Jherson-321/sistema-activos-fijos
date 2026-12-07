package com.sistemaactivo.backend.controller;

import com.sistemaactivo.backend.dto.ActivoFijoDto;
import com.sistemaactivo.backend.dto.ActivoFijoFormulario;
import com.sistemaactivo.backend.entity.*;
import com.sistemaactivo.backend.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/activos-fijos")

@Transactional
public class ActivoFijoController {
    private final ActivoFijoRepository repository;
    private final AuxiliarRepository auxiliares;
    private final OficinaRepository oficinas;
    private final ResponsableRepository responsables;
    private final OrganismoFinanciadorRepository organismos;
    private final TransferenciaRepository transferencias;
    private final RevalorizacionRepository revalorizaciones;
    private final BajaActivoRepository bajas;

    public ActivoFijoController(ActivoFijoRepository repository, AuxiliarRepository auxiliares,
                                OficinaRepository oficinas, ResponsableRepository responsables,
                                OrganismoFinanciadorRepository organismos, TransferenciaRepository transferencias,
                                RevalorizacionRepository revalorizaciones, BajaActivoRepository bajas) {
        this.repository = repository;
        this.auxiliares = auxiliares;
        this.oficinas = oficinas;
        this.responsables = responsables;
        this.organismos = organismos;
        this.transferencias = transferencias;
        this.revalorizaciones = revalorizaciones;
        this.bajas = bajas;
    }

    @GetMapping
    public List<ActivoFijoDto> listar() { return repository.findAll().stream().map(this::dto).toList(); }

    @GetMapping("/totalPrice")
    public BigDecimal totalPrice() { return repository.calcularTotalValorActual(); }

    @GetMapping("/dto")
    public List<ActivoFijoDto> listarDto() { return listar(); }

    @GetMapping("/formularios")
    public List<ActivoFijoFormulario> listarFormularios() {
        return repository.findAll().stream().map(this::formulario).toList();
    }

    @GetMapping("/byName")
    public List<ActivoFijoDto> buscarPorNombre(@RequestParam String name) {
        return repository.findByDescripcionContainingIgnoreCaseOrCodigoContainingIgnoreCase(name, name).stream().map(this::dto).toList();
    }

    @GetMapping("/buscar")
    public List<ActivoFijoDto> buscar(@RequestParam String criterio) {
        return repository.findByDescripcionContainingIgnoreCaseOrCodigoContainingIgnoreCase(criterio, criterio).stream().map(this::dto).toList();
    }

    @GetMapping("/hoy")
    public LocalDate fechaActual() { return LocalDate.now(); }

    @GetMapping("/primero")
    public ActivoFijoDto primero() { return dto(repository.findFirstByOrderByIdAsc().orElseThrow(this::noHayActivos)); }

    @GetMapping("/ultimo")
    public ActivoFijoDto ultimo() { return dto(repository.findFirstByOrderByIdDesc().orElseThrow(this::noHayActivos)); }

    @GetMapping("/{id}/siguiente")
    public ActivoFijoDto siguiente(@PathVariable Long id) {
        return dto(repository.findFirstByIdGreaterThanOrderByIdAsc(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No hay siguiente activo.")));
    }

    @GetMapping("/{id}/anterior")
    public ActivoFijoDto anterior(@PathVariable Long id) {
        return dto(repository.findFirstByIdLessThanOrderByIdDesc(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No hay activo anterior.")));
    }

    @GetMapping("/{id}/formulario")
    public ActivoFijoFormulario formulario(@PathVariable Long id) { return formulario(obtener(id)); }

    @GetMapping("/{id}/ficha")
    public ActivoFijoDto ficha(@PathVariable Long id) { return dto(obtener(id)); }

    @GetMapping("/{id}")
    public ActivoFijoDto buscarPorId(@PathVariable Long id) { return dto(obtener(id)); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ActivoFijoFormulario crear(@RequestBody ActivoFijo dato) {
        dato.setId(null);
        if (dato.getCodigo() == null || dato.getCodigo().isBlank()) dato.setCodigo(siguienteCodigo());
        return formulario(repository.save(preparar(dato, null)));
    }

    @PutMapping("/{id}")
    public ActivoFijoFormulario actualizar(@PathVariable Long id, @RequestBody ActivoFijo dato) {
        ActivoFijo actual = obtener(id);
        dato.setId(actual.getId());
        return formulario(repository.save(preparar(dato, id)));
    }

    @PatchMapping("/{id}/aprobar")
    public ActivoFijoDto aprobar(@PathVariable Long id) {
        ActivoFijo activo = obtener(id);
        activo.setEstado(EstadoActivo.APROBADO);
        return dto(repository.save(activo));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        ActivoFijo activo = obtener(id);
        if (activo.getEstado() != EstadoActivo.ELABORADO)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Solo se pueden eliminar activos en estado ELABORADO.");
        if (transferencias.existsByActivo_Id(id) || revalorizaciones.existsByActivo_Id(id) || bajas.existsByActivo_Id(id))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El activo tiene movimientos asociados y no se puede eliminar.");
        repository.delete(activo);
    }

    private ActivoFijo preparar(ActivoFijo dato, Long id) {
        if (dato.getCodigo() == null || dato.getCodigo().isBlank()) error("Escribe el código del activo.");
        if (dato.getDescripcion() == null || dato.getDescripcion().isBlank()) error("Escribe la descripción del activo.");
        if (dato.getFechaIncorporacion() == null) error("Selecciona la fecha de incorporación.");
        if (dato.getEstadoFisico() == null || dato.getEstadoFisico().isBlank()) error("Selecciona el estado del activo.");
        if (dato.getCodigo().trim().length() > 40 || dato.getDescripcion().trim().length() > 300) error("Revisa la longitud del código o de la descripción.");
        boolean repetido = id == null ? repository.existsByCodigoIgnoreCase(dato.getCodigo().trim()) : repository.existsByCodigoIgnoreCaseAndIdNot(dato.getCodigo().trim(), id);
        if (repetido) throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un activo con ese código.");

        dato.setCodigo(dato.getCodigo().trim());
        dato.setDescripcion(dato.getDescripcion().trim());
        dato.setAuxiliar(obtenerAuxiliar(dato.getAuxiliar()));
        dato.setOficina(obtenerOficina(dato.getOficina()));
        dato.setResponsable(obtenerResponsable(dato.getResponsable()));
        if (!dato.getResponsable().getOficina().getId().equals(dato.getOficina().getId()))
            error("El responsable seleccionado no pertenece a la oficina elegida.");
        if (dato.getOrganismoFinanciador() != null && dato.getOrganismoFinanciador().getId() != null)
            dato.setOrganismoFinanciador(organismos.findById(dato.getOrganismoFinanciador().getId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "El organismo financiador no existe.")));
        else throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecciona el organismo financiador.");

        if (dato.getCostoInicial() == null || dato.getCostoInicial().signum() < 0) error("Escribe un costo inicial válido.");
        if (dato.getValorActual() == null) dato.setValorActual(dato.getCostoInicial());
        if (dato.getDepreciacionAcumulada() == null) dato.setDepreciacionAcumulada(BigDecimal.ZERO);
        if (dato.getValorNeto() == null) dato.setValorNeto(dato.getValorActual().subtract(dato.getDepreciacionAcumulada()));
        if (dato.getEstado() == null) dato.setEstado(EstadoActivo.ELABORADO);
        return dato;
    }

    private String siguienteCodigo() {
        int maximo = repository.findAll().stream().map(ActivoFijo::getCodigo)
                .filter(codigo -> codigo != null && codigo.matches("\\d+"))
                .mapToInt(Integer::parseInt).max().orElse(0);
        return String.format("%04d", maximo + 1);
    }

    private Auxiliar obtenerAuxiliar(Auxiliar referencia) {
        if (referencia == null || referencia.getId() == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecciona un auxiliar.");
        return auxiliares.findById(referencia.getId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "El auxiliar seleccionado no existe."));
    }

    private Oficina obtenerOficina(Oficina referencia) {
        if (referencia == null || referencia.getId() == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecciona una oficina.");
        return oficinas.findById(referencia.getId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "La oficina seleccionada no existe."));
    }

    private Responsable obtenerResponsable(Responsable referencia) {
        if (referencia == null || referencia.getId() == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecciona un responsable.");
        return responsables.findById(referencia.getId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "El responsable seleccionado no existe."));
    }

    private ActivoFijo obtener(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró el activo: " + id));
    }

    private ActivoFijoDto dto(ActivoFijo a) {
        return new ActivoFijoDto(a.getId(), a.getCodigo(), a.getDescripcion(), a.getValorActual(), a.getEstado());
    }

    private ActivoFijoFormulario formulario(ActivoFijo a) {
        Auxiliar aux = a.getAuxiliar();
        GrupoContable grupo = aux == null ? null : aux.getGrupo();
        return new ActivoFijoFormulario(a.getId(), a.getCodigo(), a.getCodigoAdicional(), a.getFechaIncorporacion(), a.getIndiceUfv(),
                a.getDescripcion(), aux == null ? null : aux.getId(), grupo == null ? null : grupo.getId(),
                aux == null ? null : aux.getCodigo(), aux == null ? null : aux.getNombre(), grupo == null ? null : grupo.getNombre(),
                grupo == null ? null : grupo.getVidaUtilAnios(), grupo == null ? null : grupo.getDepreciar(), grupo == null ? null : grupo.getActualizar(),
                a.getOficina() == null ? null : a.getOficina().getId(), a.getOficina() == null ? null : a.getOficina().getNombre(),
                a.getResponsable() == null ? null : a.getResponsable().getId(), a.getResponsable() == null ? null : a.getResponsable().getNombre(),
                a.getResponsable() == null ? null : a.getResponsable().getCargo(), a.getIdBien(),
                a.getOrganismoFinanciador() == null ? null : a.getOrganismoFinanciador().getId(), a.getNumeroConvenio(), a.getCostoInicial(),
                a.getDepreciacionAcumuladaInicial(), a.getFactorActual(), a.getValorActual(), a.getVidaUtilDias(), a.getPorcentajeDepreciacion(),
                a.getDepreciacionGestion(), a.getDepreciacionAcumulada(), a.getValorNeto(), a.getFechaCalculo(), a.getUfvCalculado(),
                a.getObservaciones(), a.getEstadoFisico(), a.getEstado());
    }

    private void error(String mensaje) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, mensaje); }
    private ResponseStatusException noHayActivos() { return new ResponseStatusException(HttpStatus.NOT_FOUND, "No hay activos registrados."); }
}
