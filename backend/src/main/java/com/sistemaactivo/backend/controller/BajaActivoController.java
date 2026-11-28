package com.sistemaactivo.backend.controller;
import com.sistemaactivo.backend.entity.BajaActivo;
import com.sistemaactivo.backend.repository.BajaActivoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
@RestController
@RequestMapping("/api/bajas")
@CrossOrigin(origins="http://localhost:5173")
public class BajaActivoController {
 private final BajaActivoRepository repository;
 public BajaActivoController(BajaActivoRepository repository){this.repository=repository;}
 @GetMapping public List<BajaActivo> listar(){return repository.findAll();}
 @GetMapping("/{id}") public BajaActivo buscar(@PathVariable Long id){return repository.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"No encontrado: "+id));}
 @PostMapping public BajaActivo crear(@RequestBody BajaActivo dato){dato.setId(null);return repository.save(dato);}
 @PutMapping("/{id}") public BajaActivo actualizar(@PathVariable Long id,@RequestBody BajaActivo dato){if(!repository.existsById(id))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"No encontrado: "+id);dato.setId(id);return repository.save(dato);}
}