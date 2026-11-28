package com.sistemaactivo.backend.controller;
import com.sistemaactivo.backend.dto.ActivoFijoDto;
import com.sistemaactivo.backend.entity.ActivoFijo;
import com.sistemaactivo.backend.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.util.List;
@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins="http://localhost:5173")
public class ProductController {
 private final ActivoFijoRepository activos;
 private final TransferenciaRepository transferencias;
 private final RevalorizacionRepository revalorizaciones;
 private final BajaActivoRepository bajas;
 public ProductController(ActivoFijoRepository activos,TransferenciaRepository transferencias,RevalorizacionRepository revalorizaciones,BajaActivoRepository bajas){this.activos=activos;this.transferencias=transferencias;this.revalorizaciones=revalorizaciones;this.bajas=bajas;}
 @GetMapping public List<ActivoFijoDto> listar(){return activos.findAll().stream().map(this::dto).toList();}
 @GetMapping("/{id}") public ActivoFijoDto buscar(@PathVariable Long id){return dto(activos.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,id.toString())));}
 @GetMapping("/totalPrice") public BigDecimal totalPrice(){return activos.calcularTotalValorActual();}
 @GetMapping("/dto") public List<ActivoFijoDto> listarDto(){return listar();}
 @GetMapping("/byName") public List<ActivoFijoDto> buscarPorNombre(@RequestParam String name){return activos.findByDescripcionContainingIgnoreCaseOrCodigoContainingIgnoreCase(name,name).stream().map(this::dto).toList();}
 @PostMapping public ActivoFijo crear(@RequestBody ActivoFijo dato){dato.setId(null);return activos.save(dato);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void eliminar(@PathVariable Long id){
  if(!activos.existsById(id))throw new ResponseStatusException(HttpStatus.NOT_FOUND,id.toString());
  if(transferencias.existsByActivo_Id(id)||revalorizaciones.existsByActivo_Id(id)||bajas.existsByActivo_Id(id))throw new ResponseStatusException(HttpStatus.CONFLICT,"El producto tiene movimientos asociados y no se puede eliminar.");
  activos.deleteById(id);
 }
 private ActivoFijoDto dto(ActivoFijo a){return new ActivoFijoDto(a.getId(),a.getCodigo(),a.getDescripcion(),a.getValorActual(),a.getEstado());}
}
