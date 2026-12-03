package com.sistemaactivo.backend.repository;
import com.sistemaactivo.backend.entity.ActivoFijo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
public interface ActivoFijoRepository extends JpaRepository<ActivoFijo,Long> {
 List<ActivoFijo> findByDescripcionContainingIgnoreCaseOrCodigoContainingIgnoreCase(String descripcion,String codigo);
 Optional<ActivoFijo> findFirstByIdGreaterThanOrderByIdAsc(Long id);
 Optional<ActivoFijo> findFirstByIdLessThanOrderByIdDesc(Long id);
 Optional<ActivoFijo> findFirstByOrderByIdAsc();
 Optional<ActivoFijo> findFirstByOrderByIdDesc();
 boolean existsByAuxiliar_Id(Long auxiliarId);
 boolean existsByOficina_Id(Long oficinaId);
 boolean existsByResponsable_Id(Long responsableId);
 boolean existsByCodigoIgnoreCase(String codigo);
 boolean existsByCodigoIgnoreCaseAndIdNot(String codigo, Long id);
 @Query("select coalesce(sum(a.valorActual),0) from ActivoFijo a") BigDecimal calcularTotalValorActual();
}
