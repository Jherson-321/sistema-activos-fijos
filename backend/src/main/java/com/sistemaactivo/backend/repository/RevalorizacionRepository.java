package com.sistemaactivo.backend.repository;
import com.sistemaactivo.backend.entity.Revalorizacion;
import org.springframework.data.jpa.repository.JpaRepository;
public interface RevalorizacionRepository extends JpaRepository<Revalorizacion,Long> { boolean existsByActivo_Id(Long activoId); }
