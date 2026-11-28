package com.sistemaactivo.backend.service;
import com.sistemaactivo.backend.entity.GrupoContable;
import com.sistemaactivo.backend.repository.GrupoContableRepository;
import com.sistemaactivo.backend.repository.AuxiliarRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
@Service
public class GrupoContableDeleteService {
 private final GrupoContableRepository grupos;
 private final AuxiliarRepository auxiliares;
 public GrupoContableDeleteService(GrupoContableRepository grupos,AuxiliarRepository auxiliares){this.grupos=grupos;this.auxiliares=auxiliares;}
 @Transactional public void eliminar(Long id){
  if(!grupos.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Grupo no encontrado: "+id);
  if(auxiliares.existsByGrupo_Id(id)) throw new ResponseStatusException(HttpStatus.CONFLICT,"El grupo tiene auxiliares. Elimínalos primero.");
  grupos.deleteById(id);
 }
}
