package com.sistemaactivo.backend.controller;
import com.sistemaactivo.backend.entity.Auxiliar;
import com.sistemaactivo.backend.repository.AuxiliarRepository;
import com.sistemaactivo.backend.repository.ActivoFijoRepository;
import com.sistemaactivo.backend.repository.GrupoContableRepository;
import com.sistemaactivo.backend.entity.GrupoContable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
@RestController @RequestMapping("/api/auxiliares") @CrossOrigin(origins="http://localhost:5173")
public class AuxiliarController {
 private final AuxiliarRepository auxiliares; private final ActivoFijoRepository activos; private final GrupoContableRepository grupos;
 public AuxiliarController(AuxiliarRepository auxiliares,ActivoFijoRepository activos,GrupoContableRepository grupos){this.auxiliares=auxiliares;this.activos=activos;this.grupos=grupos;}
 @GetMapping public List<Auxiliar> listar(@RequestParam(required=false) Long grupoId){return grupoId==null?auxiliares.findAll():auxiliares.findByGrupo_IdOrderByCodigoAsc(grupoId);}
 @GetMapping("/{id}") public Auxiliar buscar(@PathVariable Long id){return auxiliares.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Auxiliar no encontrado: "+id));}
 @PostMapping public Auxiliar crear(@RequestParam Long grupoId,@RequestBody Auxiliar dato){dato.setId(null);dato.setGrupo(obtenerGrupo(grupoId));return auxiliares.save(dato);}
 @PutMapping("/{id}") public Auxiliar actualizar(@PathVariable Long id,@RequestParam Long grupoId,@RequestBody Auxiliar dato){if(!auxiliares.existsById(id))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Auxiliar no encontrado: "+id);dato.setId(id);dato.setGrupo(obtenerGrupo(grupoId));return auxiliares.save(dato);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void eliminar(@PathVariable Long id){
  if(!auxiliares.existsById(id))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Auxiliar no encontrado: "+id);
  if(activos.existsByAuxiliar_Id(id))throw new ResponseStatusException(HttpStatus.CONFLICT,"El auxiliar está asociado a activos; reasígnalos antes de eliminar.");
  auxiliares.deleteById(id);
 }
 private GrupoContable obtenerGrupo(Long id){return grupos.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Grupo no encontrado: "+id));}
}
