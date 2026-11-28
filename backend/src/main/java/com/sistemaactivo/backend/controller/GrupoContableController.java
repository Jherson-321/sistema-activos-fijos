package com.sistemaactivo.backend.controller;
import com.sistemaactivo.backend.dto.GrupoContableRequest;
import com.sistemaactivo.backend.dto.GrupoContableResponse;
import com.sistemaactivo.backend.service.GrupoContableService;
import com.sistemaactivo.backend.service.GrupoContableDeleteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/grupos-contables")
@CrossOrigin(origins="http://localhost:5173")
public class GrupoContableController {
 private final GrupoContableService service;
 private final GrupoContableDeleteService deleteService;
 public GrupoContableController(GrupoContableService service,GrupoContableDeleteService deleteService){this.service=service;this.deleteService=deleteService;}
 @GetMapping public List<GrupoContableResponse> listar(){return service.listar();}
 @GetMapping("/{id}") public GrupoContableResponse buscar(@PathVariable Long id){return service.buscar(id);}
 @PostMapping public GrupoContableResponse crear(@Valid @RequestBody GrupoContableRequest request){return service.crear(request);}
 @PutMapping("/{id}") public GrupoContableResponse actualizar(@PathVariable Long id,@Valid @RequestBody GrupoContableRequest request){return service.actualizar(id,request);}
 @PatchMapping("/{id}/desactivar") public GrupoContableResponse desactivar(@PathVariable Long id){return service.desactivar(id);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void eliminar(@PathVariable Long id){deleteService.eliminar(id);}
}
