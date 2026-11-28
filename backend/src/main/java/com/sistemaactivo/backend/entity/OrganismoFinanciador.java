package com.sistemaactivo.backend.entity;
import jakarta.persistence.*;
@Entity @Table(name="organismos_financiadores")
public class OrganismoFinanciador {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,unique=true,length=30) private String codigo;
 @Column(nullable=false,length=180) private String nombre;
 @Column(nullable=false) private Boolean activo=true;
 public OrganismoFinanciador(){} public Long getId(){return id;} public void setId(Long v){id=v;} public String getCodigo(){return codigo;} public void setCodigo(String v){codigo=v;} public String getNombre(){return nombre;} public void setNombre(String v){nombre=v;} public Boolean getActivo(){return activo;} public void setActivo(Boolean v){activo=v;}
}
