package com.sistemaactivo.backend.service;
import com.sistemaactivo.backend.dto.*;
import com.sistemaactivo.backend.entity.*;
import com.sistemaactivo.backend.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
@Service
public class GrupoContableService {
 private final GrupoContableRepository grupos;
 private final AuxiliarRepository auxiliares;
 public GrupoContableService(GrupoContableRepository grupos, AuxiliarRepository auxiliares) { this.grupos=grupos; this.auxiliares=auxiliares; }
 @Transactional(readOnly=true) public List<GrupoContableResponse> listar() { return grupos.findAll().stream().sorted(java.util.Comparator.comparing(GrupoContable::getCodigo, java.util.Comparator.nullsLast(Integer::compareTo))).map(this::respuesta).toList(); }
 @Transactional(readOnly=true) public GrupoContableResponse buscar(Long id) { return respuesta(grupo(id)); }
 @Transactional public GrupoContableResponse crear(GrupoContableRequest r) {
  if (grupos.existsByNombreIgnoreCase(r.nombre())) throw new ResponseStatusException(HttpStatus.CONFLICT,"Ya existe un grupo con ese nombre");
  GrupoContable g=new GrupoContable(); g.setCodigo(siguienteCodigo()); aplicar(g,r); g=grupos.save(g); sincronizarAuxiliares(g,r.auxiliares()); return respuesta(g);
 }
 @Transactional public GrupoContableResponse actualizar(Long id, GrupoContableRequest r) {
  GrupoContable g=grupo(id);
  if (grupos.existsByNombreIgnoreCaseAndIdNot(r.nombre(),id)) throw new ResponseStatusException(HttpStatus.CONFLICT,"Ya existe otro grupo con ese nombre");
  aplicar(g,r); g=grupos.save(g); sincronizarAuxiliares(g,r.auxiliares()); return respuesta(g);
 }
 @Transactional public GrupoContableResponse desactivar(Long id) { GrupoContable g=grupo(id); g.setActivo(false); grupos.save(g); return respuesta(g); }
 private GrupoContable grupo(Long id) { return grupos.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"No existe el grupo contable " + id)); }
 private void aplicar(GrupoContable g, GrupoContableRequest r) { g.setNombre(r.nombre().trim()); g.setVidaUtilAnios(r.vidaUtilAnios()); g.setObservaciones(r.observaciones()); g.setDepreciar(r.depreciar()); g.setActualizar(r.actualizar()); g.setActivo(true); }
 private Integer siguienteCodigo() { return grupos.findAll().stream().map(GrupoContable::getCodigo).filter(java.util.Objects::nonNull).max(Integer::compareTo).orElse(0) + 1; }
 private void sincronizarAuxiliares(GrupoContable g, List<AuxiliarDato> datos) {
  List<AuxiliarDato> lista=datos==null?List.of():datos;
  for (int i=0;i<lista.size();i++) for (int j=i+1;j<lista.size();j++) if (lista.get(i).codigo().equalsIgnoreCase(lista.get(j).codigo())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"No repitas códigos de auxiliar dentro del grupo");
  List<Auxiliar> actuales=auxiliares.findByGrupo_IdOrderByCodigoAsc(g.getId());
  for (Auxiliar a:actuales) a.setActivo(false);
  for (AuxiliarDato d:lista) {
   Auxiliar a=auxiliares.findByGrupo_IdAndCodigo(g.getId(),d.codigo().trim()).orElseGet(Auxiliar::new);
   a.setGrupo(g); a.setCodigo(d.codigo().trim()); a.setNombre(d.nombre().trim()); a.setActivo(true); auxiliares.save(a);
  }
  auxiliares.saveAll(actuales);
 }
 private GrupoContableResponse respuesta(GrupoContable g) {
  List<GrupoContableResponse.AuxiliarRespuesta> lista=auxiliares.findByGrupo_IdOrderByCodigoAsc(g.getId()).stream().map(a->new GrupoContableResponse.AuxiliarRespuesta(a.getId(),a.getCodigo(),a.getNombre(),a.getActivo())).toList();
  return new GrupoContableResponse(g.getId(),g.getCodigo(),g.getNombre(),g.getVidaUtilAnios(),g.getObservaciones(),g.getDepreciar(),g.getActualizar(),g.getActivo(),lista);
 }
}
