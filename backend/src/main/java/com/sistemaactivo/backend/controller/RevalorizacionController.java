package com.sistemaactivo.backend.controller;
import com.sistemaactivo.backend.entity.Revalorizacion;
import com.sistemaactivo.backend.repository.RevalorizacionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
@RestController
@RequestMapping("/api/revalorizaciones")
@CrossOrigin(origins="http://localhost:5173")
public class RevalorizacionController {
 private final RevalorizacionRepository repository;
 public RevalorizacionController(RevalorizacionRepository repository){this.repository=repository;}
 @GetMapping public List<Revalorizacion> listar(){return repository.findAll();}
 @GetMapping("/{id}") public Revalorizacion buscar(@PathVariable Long id){return repository.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"No encontrado: "+id));}
 @PostMapping public Revalorizacion crear(@RequestBody Revalorizacion dato){dato.setId(null);return repository.save(dato);}
 @PutMapping("/{id}") public Revalorizacion actualizar(@PathVariable Long id,@RequestBody Revalorizacion dato){if(!repository.existsById(id))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"No encontrado: "+id);dato.setId(id);return repository.save(dato);}
}