package com.sistemaactivo.backend.repository;
import com.sistemaactivo.backend.entity.Transferencia;
import org.springframework.data.jpa.repository.JpaRepository;
public interface TransferenciaRepository extends JpaRepository<Transferencia,Long> { boolean existsByActivo_Id(Long activoId); }
