package com.sistemaactivo.backend.entity;

import jakarta.persistence.*;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;

@Entity
@Schema(name = "OficinaReferencia", description = "Referencia interna de oficina usada dentro de activos fijos.")
@Table(name = "oficinas", uniqueConstraints = @UniqueConstraint(name = "uk_oficina_unidad_codigo", columnNames = {"unidad_id", "codigo"}))
public class Oficina {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 4)
    private String codigo;
    @Column(nullable = false, length = 65)
    private String nombre;
    @Column(columnDefinition = "text")
    private String observacion;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "unidad_id", nullable = false)
    private Unidad unidad;
    @Column(nullable = false)
    private Boolean activa = true;
    @Column(name = "dbf_entidad", nullable = false, length = 4)
    @Schema(hidden = true)
    private String entidad = "143";
    @Column(name = "dbf_fecha_ultima_modificacion")
    @Schema(hidden = true)
    private LocalDate fechaUltimaModificacion;
    @Column(name = "dbf_usuario", length = 8)
    @Schema(hidden = true)
    private String usuario = "admin";
    public Oficina() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }
    public Unidad getUnidad() { return unidad; }
    public void setUnidad(Unidad unidad) { this.unidad = unidad; }
    public Boolean getActiva() { return activa; }
    public void setActiva(Boolean activa) { this.activa = activa; }
    public String getEntidad() { return entidad; }
    public void setEntidad(String entidad) { this.entidad = entidad; }
    public LocalDate getFechaUltimaModificacion() { return fechaUltimaModificacion; }
    public void setFechaUltimaModificacion(LocalDate fechaUltimaModificacion) { this.fechaUltimaModificacion = fechaUltimaModificacion; }
    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }
}
