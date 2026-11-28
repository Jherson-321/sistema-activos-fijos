package com.sistemaactivo.backend.entity;
import jakarta.persistence.*; import java.time.LocalDate;
@Entity @Table(name="bajas_activos")
public class BajaActivo {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @OneToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="activo_id",nullable=false,unique=true) private ActivoFijo activo;
 @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="motivo_baja_id",nullable=false) private MotivoBaja motivoBaja;
 @Column(nullable=false) private LocalDate fecha=LocalDate.now();
 @Column(length=1000) private String observacion;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private EstadoMovimiento estado=EstadoMovimiento.PENDIENTE;
 public BajaActivo(){} public Long getId(){return id;} public void setId(Long v){id=v;} public ActivoFijo getActivo(){return activo;} public void setActivo(ActivoFijo v){activo=v;} public MotivoBaja getMotivoBaja(){return motivoBaja;} public void setMotivoBaja(MotivoBaja v){motivoBaja=v;} public LocalDate getFecha(){return fecha;} public void setFecha(LocalDate v){fecha=v;} public String getObservacion(){return observacion;} public void setObservacion(String v){observacion=v;} public EstadoMovimiento getEstado(){return estado;} public void setEstado(EstadoMovimiento v){estado=v;}
}
