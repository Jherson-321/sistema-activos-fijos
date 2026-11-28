package com.sistemaactivo.backend.entity;
import jakarta.persistence.*; import java.time.LocalDate;
@Entity @Table(name="transferencias")
public class Transferencia {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="activo_id",nullable=false) private ActivoFijo activo;
 @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="oficina_origen_id",nullable=false) private Oficina oficinaOrigen;
 @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="oficina_destino_id",nullable=false) private Oficina oficinaDestino;
 @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="responsable_origen_id",nullable=false) private Responsable responsableOrigen;
 @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="responsable_destino_id",nullable=false) private Responsable responsableDestino;
 @Column(nullable=false) private LocalDate fecha=LocalDate.now();
 @Column(length=1000) private String observacion;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private EstadoMovimiento estado=EstadoMovimiento.PENDIENTE;
 public Transferencia(){} public Long getId(){return id;} public void setId(Long v){id=v;} public ActivoFijo getActivo(){return activo;} public void setActivo(ActivoFijo v){activo=v;} public Oficina getOficinaOrigen(){return oficinaOrigen;} public void setOficinaOrigen(Oficina v){oficinaOrigen=v;} public Oficina getOficinaDestino(){return oficinaDestino;} public void setOficinaDestino(Oficina v){oficinaDestino=v;} public Responsable getResponsableOrigen(){return responsableOrigen;} public void setResponsableOrigen(Responsable v){responsableOrigen=v;} public Responsable getResponsableDestino(){return responsableDestino;} public void setResponsableDestino(Responsable v){responsableDestino=v;} public LocalDate getFecha(){return fecha;} public void setFecha(LocalDate v){fecha=v;} public String getObservacion(){return observacion;} public void setObservacion(String v){observacion=v;} public EstadoMovimiento getEstado(){return estado;} public void setEstado(EstadoMovimiento v){estado=v;}
}
