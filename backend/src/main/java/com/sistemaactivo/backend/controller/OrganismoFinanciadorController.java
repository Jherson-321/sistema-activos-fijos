package com.sistemaactivo.backend.controller;
import com.sistemaactivo.backend.entity.OrganismoFinanciador;
import com.sistemaactivo.backend.repository.OrganismoFinanciadorRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
@RestController
@RequestMapping("/api/organismos-financiadores")
@CrossOrigin(origins="http://localhost:5173")
public class OrganismoFinanciadorController {
 private final OrganismoFinanciadorRepository repository;
 public OrganismoFinanciadorController(OrganismoFinanciadorRepository repository){this.repository=repository;}
 @GetMapping public List<OrganismoFinanciador> listar(){return repository.findAll();}
 @GetMapping("/{id}") public OrganismoFinanciador buscar(@PathVariable Long id){return repository.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"No encontrado: "+id));}
 @PostMapping public OrganismoFinanciador crear(@RequestBody OrganismoFinanciador dato){dato.setId(null);return repository.save(dato);}
 @PutMapping("/{id}") public OrganismoFinanciador actualizar(@PathVariable Long id,@RequestBody OrganismoFinanciador dato){if(!repository.existsById(id))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"No encontrado: "+id);dato.setId(id);return repository.save(dato);}
}