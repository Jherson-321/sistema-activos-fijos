package com.sistemaactivo.backend.controller;
import com.sistemaactivo.backend.entity.Unidad;
import com.sistemaactivo.backend.repository.UnidadRepository;
import com.sistemaactivo.backend.repository.OficinaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
@RestController
@RequestMapping("/api/unidades")
@CrossOrigin(origins="http://localhost:5173")
public class UnidadController {
 private final UnidadRepository repository;
 private final OficinaRepository oficinas;
 public UnidadController(UnidadRepository repository, OficinaRepository oficinas){this.repository=repository;this.oficinas=oficinas;}
 @GetMapping public List<Unidad> listar(){return repository.findAll();}
 @GetMapping("/{id}") public Unidad buscar(@PathVariable Long id){return repository.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"No encontrado: "+id));}
 @PostMapping public Unidad crear(@RequestBody Unidad dato){dato.setId(null);return repository.save(dato);}
 @PutMapping("/{id}") public Unidad actualizar(@PathVariable Long id,@RequestBody Unidad dato){if(!repository.existsById(id))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"No encontrado: "+id);dato.setId(id);return repository.save(dato);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void eliminar(@PathVariable Long id){if(!repository.existsById(id))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Unidad no encontrada: "+id);if(oficinas.existsByUnidad_Id(id))throw new ResponseStatusException(HttpStatus.CONFLICT,"La unidad tiene oficinas asociadas y no se puede eliminar.");repository.deleteById(id);}
}
