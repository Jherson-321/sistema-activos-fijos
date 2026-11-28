package com.sistemaactivo.backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class EstadoController {

    @GetMapping("/api/estado")
    public Map<String, String> obtenerEstado() {

        return Map.of(
                "mensaje", "El sistema de activos fijos funciona correctamente",
                "estado", "ACTIVO"
        );
    }
}
