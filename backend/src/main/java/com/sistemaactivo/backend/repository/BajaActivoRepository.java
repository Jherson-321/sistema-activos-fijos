package com.sistemaactivo.backend.repository;
import com.sistemaactivo.backend.entity.BajaActivo;
import org.springframework.data.jpa.repository.JpaRepository;
public interface BajaActivoRepository extends JpaRepository<BajaActivo,Long> { boolean existsByActivo_Id(Long activoId); }
