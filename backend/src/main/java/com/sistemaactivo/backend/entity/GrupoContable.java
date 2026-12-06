package com.sistemaactivo.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "grupos_contables")
public class GrupoContable {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "codigo_grupo", unique = true)
    private Integer codigo;
    @Column(nullable = false, unique = true, length = 120)
    private String nombre;
    @Column(name = "vida_util_anios", nullable = false)
    private Integer vidaUtilAnios;
    @Column(length = 500)
    private String observaciones;
    @Column(nullable = false)
    private Boolean depreciar = true;
    @Column(nullable = false)
    private Boolean actualizar = true;
    @Column(nullable = false)
    private Boolean activo = true;
    public GrupoContable() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Integer getCodigo() { return codigo; }
    public void setCodigo(Integer codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Integer getVidaUtilAnios() { return vidaUtilAnios; }
    public void setVidaUtilAnios(Integer vidaUtilAnios) { this.vidaUtilAnios = vidaUtilAnios; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
    public Boolean getDepreciar() { return depreciar; }
    public void setDepreciar(Boolean depreciar) { this.depreciar = depreciar; }
    public Boolean getActualizar() { return actualizar; }
    public void setActualizar(Boolean actualizar) { this.actualizar = actualizar; }
    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }
}
