package com.sistemaactivo.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "auxiliares", uniqueConstraints = @UniqueConstraint(name = "uk_auxiliar_grupo_codigo", columnNames = {"grupo_id", "codigo"}))
public class Auxiliar {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 30)
    private String codigo;
    @Column(nullable = false, length = 150)
    private String nombre;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "grupo_id", nullable = false)
    private GrupoContable grupo;
    @Column(nullable = false)
    private Boolean activo = true;
    public Auxiliar() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public GrupoContable getGrupo() { return grupo; }
    public void setGrupo(GrupoContable grupo) { this.grupo = grupo; }
    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }
}
