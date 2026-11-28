package com.sistemaactivo.backend.entity;
import jakarta.persistence.*; import java.math.BigDecimal; import java.time.LocalDate;
@Entity @Table(name="revalorizaciones")
public class Revalorizacion {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="activo_id",nullable=false) private ActivoFijo activo;
 @Column(nullable=false) private LocalDate fecha=LocalDate.now();
 @Column(name="valor_anterior",nullable=false,precision=19,scale=2) private BigDecimal valorAnterior;
 @Column(name="valor_nuevo",nullable=false,precision=19,scale=2) private BigDecimal valorNuevo;
 @Column(length=1000) private String motivo;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private EstadoMovimiento estado=EstadoMovimiento.PENDIENTE;
 public Revalorizacion(){} public Long getId(){return id;} public void setId(Long v){id=v;} public ActivoFijo getActivo(){return activo;} public void setActivo(ActivoFijo v){activo=v;} public LocalDate getFecha(){return fecha;} public void setFecha(LocalDate v){fecha=v;} public BigDecimal getValorAnterior(){return valorAnterior;} public void setValorAnterior(BigDecimal v){valorAnterior=v;} public BigDecimal getValorNuevo(){return valorNuevo;} public void setValorNuevo(BigDecimal v){valorNuevo=v;} public String getMotivo(){return motivo;} public void setMotivo(String v){motivo=v;} public EstadoMovimiento getEstado(){return estado;} public void setEstado(EstadoMovimiento v){estado=v;}
}
