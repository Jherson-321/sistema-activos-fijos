package com.sistemaactivo.backend.controller;
import com.sistemaactivo.backend.entity.MotivoBaja;
import com.sistemaactivo.backend.repository.MotivoBajaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
@RestController
@RequestMapping("/api/motivos-baja")
@CrossOrigin(origins="http://localhost:5173")
public class MotivoBajaController {
 private final MotivoBajaRepository repository;
 public MotivoBajaController(MotivoBajaRepository repository){this.repository=repository;}
 @GetMapping public List<MotivoBaja> listar(){return repository.findAll();}
 @GetMapping("/{id}") public MotivoBaja buscar(@PathVariable Long id){return repository.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"No encontrado: "+id));}
 @PostMapping public MotivoBaja crear(@RequestBody MotivoBaja dato){dato.setId(null);return repository.save(dato);}
 @PutMapping("/{id}") public MotivoBaja actualizar(@PathVariable Long id,@RequestBody MotivoBaja dato){if(!repository.existsById(id))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"No encontrado: "+id);dato.setId(id);return repository.save(dato);}
}