package com.sistemaactivo.backend.entity;
import jakarta.persistence.*;
import io.swagger.v3.oas.annotations.media.Schema;
@Entity @Table(name="responsables", uniqueConstraints=@UniqueConstraint(name="uk_responsable_ci", columnNames="ci"))
public class Responsable {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=160) private String nombre;
 @Column(nullable=false,length=100) private String cargo;
 @Schema(description="Carnet de identidad de al menos 6 caracteres", minLength=6, example="123456") @Column(nullable=false,length=30) private String ci;
 @Schema(description="Abreviatura de departamento boliviano donde fue expedida la CI", allowableValues={"BEN","CHQ","CBB","LPZ","ORU","PAN","PTS","SCZ","TJA"}, example="PTS") @Column(nullable=false,length=10) private String expedido;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="oficina_id",nullable=false) private Oficina oficina;
 @Column(nullable=false) private Boolean activo=true;
 public Responsable(){} public Long getId(){return id;} public void setId(Long v){id=v;} public String getNombre(){return nombre;} public void setNombre(String v){nombre=v;} public String getCargo(){return cargo;} public void setCargo(String v){cargo=v;} public String getCi(){return ci;} public void setCi(String v){ci=v;} public String getExpedido(){return expedido;} public void setExpedido(String v){expedido=v;} public Oficina getOficina(){return oficina;} public void setOficina(Oficina v){oficina=v;} public Boolean getActivo(){return activo;} public void setActivo(Boolean v){activo=v;}
}
