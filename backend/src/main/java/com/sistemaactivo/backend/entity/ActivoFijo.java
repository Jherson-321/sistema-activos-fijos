package com.sistemaactivo.backend.entity;
import jakarta.persistence.*; import java.math.BigDecimal; import java.time.LocalDate;
@Entity @Table(name="activos_fijos",uniqueConstraints=@UniqueConstraint(name="uk_activo_codigo",columnNames="codigo"))
public class ActivoFijo {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=40) private String codigo;
 @Column(name="codigo_adicional",length=60) private String codigoAdicional;
 @Column(nullable=false) private LocalDate fechaIncorporacion;
 @Column(precision=19,scale=6) private BigDecimal indiceUfv;
 @Column(nullable=false,length=300) private String descripcion;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="auxiliar_id",nullable=false) private Auxiliar auxiliar;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="oficina_id",nullable=false) private Oficina oficina;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="responsable_id",nullable=false) private Responsable responsable;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="organismo_financiador_id") private OrganismoFinanciador organismoFinanciador;
 @Column(name="id_bien",length=60) private String idBien;
 @Column(name="numero_convenio",length=80) private String numeroConvenio;
 @Column(nullable=false,precision=19,scale=2) private BigDecimal costoInicial;
 @Column(precision=19,scale=2) private BigDecimal depreciacionAcumuladaInicial;
 @Column(precision=19,scale=6) private BigDecimal factorActual;
 @Column(nullable=false,precision=19,scale=2) private BigDecimal valorActual;
 @Column private Integer vidaUtilDias;
 @Column(precision=9,scale=4) private BigDecimal porcentajeDepreciacion;
 @Column(precision=19,scale=2) private BigDecimal depreciacionGestion;
 @Column(nullable=false,precision=19,scale=2) private BigDecimal depreciacionAcumulada=BigDecimal.ZERO;
 @Column(nullable=false,precision=19,scale=2) private BigDecimal valorNeto;
 @Column(length=1000) private String observaciones;
 @Column private LocalDate fechaCalculo;
 @Column(precision=19,scale=6) private BigDecimal ufvCalculado;
 @Column(name="estado_fisico",nullable=false,length=40) private String estadoFisico="Bueno";
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private EstadoActivo estado=EstadoActivo.ELABORADO;
 public ActivoFijo(){}
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public String getCodigo(){return codigo;} public void setCodigo(String v){codigo=v;}
 public String getCodigoAdicional(){return codigoAdicional;} public void setCodigoAdicional(String v){codigoAdicional=v;}
 public LocalDate getFechaIncorporacion(){return fechaIncorporacion;} public void setFechaIncorporacion(LocalDate v){fechaIncorporacion=v;}
 public BigDecimal getIndiceUfv(){return indiceUfv;} public void setIndiceUfv(BigDecimal v){indiceUfv=v;}
 public String getDescripcion(){return descripcion;} public void setDescripcion(String v){descripcion=v;}
 public Auxiliar getAuxiliar(){return auxiliar;} public void setAuxiliar(Auxiliar v){auxiliar=v;}
 public Oficina getOficina(){return oficina;} public void setOficina(Oficina v){oficina=v;}
 public Responsable getResponsable(){return responsable;} public void setResponsable(Responsable v){responsable=v;}
 public OrganismoFinanciador getOrganismoFinanciador(){return organismoFinanciador;} public void setOrganismoFinanciador(OrganismoFinanciador v){organismoFinanciador=v;}
 public String getIdBien(){return idBien;} public void setIdBien(String v){idBien=v;}
 public String getNumeroConvenio(){return numeroConvenio;} public void setNumeroConvenio(String v){numeroConvenio=v;}
 public BigDecimal getCostoInicial(){return costoInicial;} public void setCostoInicial(BigDecimal v){costoInicial=v;}
 public BigDecimal getDepreciacionAcumuladaInicial(){return depreciacionAcumuladaInicial;} public void setDepreciacionAcumuladaInicial(BigDecimal v){depreciacionAcumuladaInicial=v;}
 public BigDecimal getFactorActual(){return factorActual;} public void setFactorActual(BigDecimal v){factorActual=v;}
 public BigDecimal getValorActual(){return valorActual;} public void setValorActual(BigDecimal v){valorActual=v;}
 public Integer getVidaUtilDias(){return vidaUtilDias;} public void setVidaUtilDias(Integer v){vidaUtilDias=v;}
 public BigDecimal getPorcentajeDepreciacion(){return porcentajeDepreciacion;} public void setPorcentajeDepreciacion(BigDecimal v){porcentajeDepreciacion=v;}
 public BigDecimal getDepreciacionGestion(){return depreciacionGestion;} public void setDepreciacionGestion(BigDecimal v){depreciacionGestion=v;}
 public BigDecimal getDepreciacionAcumulada(){return depreciacionAcumulada;} public void setDepreciacionAcumulada(BigDecimal v){depreciacionAcumulada=v;}
 public BigDecimal getValorNeto(){return valorNeto;} public void setValorNeto(BigDecimal v){valorNeto=v;}
 public String getObservaciones(){return observaciones;} public void setObservaciones(String v){observaciones=v;}
 public LocalDate getFechaCalculo(){return fechaCalculo;} public void setFechaCalculo(LocalDate v){fechaCalculo=v;}
 public BigDecimal getUfvCalculado(){return ufvCalculado;} public void setUfvCalculado(BigDecimal v){ufvCalculado=v;}
 public String getEstadoFisico(){return estadoFisico;} public void setEstadoFisico(String v){estadoFisico=v;}
 public EstadoActivo getEstado(){return estado;} public void setEstado(EstadoActivo v){estado=v;}
}
