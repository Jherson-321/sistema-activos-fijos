package com.sistemaactivo.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "unidades", uniqueConstraints = @UniqueConstraint(name = "uk_unidad_codigo", columnNames = "codigo"))
public class Unidad {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 20)
    private String codigo;
    @Column(nullable = false, length = 180)
    private String descripcion;
    @Column(nullable = false, length = 100)
    private String ciudad;
    @Column(nullable = false)
    private Boolean activa = true;
    public Unidad() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getCiudad() { return ciudad; }
    public void setCiudad(String ciudad) { this.ciudad = ciudad; }
    public Boolean getActiva() { return activa; }
    public void setActiva(Boolean activa) { this.activa = activa; }
}
