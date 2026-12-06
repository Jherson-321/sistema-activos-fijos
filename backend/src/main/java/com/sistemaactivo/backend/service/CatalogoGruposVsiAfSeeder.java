package com.sistemaactivo.backend.service;

import com.sistemaactivo.backend.entity.Auxiliar;
import com.sistemaactivo.backend.entity.GrupoContable;
import com.sistemaactivo.backend.repository.AuxiliarRepository;
import com.sistemaactivo.backend.repository.GrupoContableRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Loads the fixed VSIAF accounting-group catalog and replaces the old demo row. */
@Component
public class CatalogoGruposVsiAfSeeder implements ApplicationRunner {
    private record GrupoBase(int codigo, String nombre, int vidaUtil, boolean depreciar, boolean actualizar) {}

    // Code 35 is intentionally absent: the VSIAF reference table leaves it blank.
    private static final List<GrupoBase> CATALOGO = List.of(
        new GrupoBase(1, "EDIFICACIONES", 40, true, true),
        new GrupoBase(2, "MUEBLES Y ENSERES DE OFICINA", 10, true, true),
        new GrupoBase(3, "MAQUINARIA EN GENERAL", 8, true, true),
        new GrupoBase(4, "EQUIPO MEDICO Y DE LABORATORIO", 8, true, true),
        new GrupoBase(5, "EQUIPO DE COMUNICACIONES", 8, true, true),
        new GrupoBase(6, "EQUIPO EDUCACIONAL Y RECREATIVO", 8, true, true),
        new GrupoBase(7, "BARCOS Y LANCHAS EN GENERAL", 10, true, true),
        new GrupoBase(8, "VEHICULOS AUTOMOTORES", 5, true, true),
        new GrupoBase(9, "AVIONES", 5, true, true),
        new GrupoBase(10, "MAQUINARIA PARA LA CONSTRUCCION", 5, true, true),
        new GrupoBase(11, "MAQUINARIA AGRICOLA", 4, true, true),
        new GrupoBase(12, "ANIMALES DE TRABAJO", 4, true, true),
        new GrupoBase(13, "HERRAMIENTAS EN GENERAL", 4, true, true),
        new GrupoBase(14, "REPRODUCTORES Y HEMBRAS DE PEDIGREE", 8, true, true),
        new GrupoBase(15, "EQUIPOS DE COMPUTACION", 4, true, true),
        new GrupoBase(16, "CANALES DE REGADIO Y POZOS", 20, true, true),
        new GrupoBase(17, "ESTANQUES, BAÑADEROS Y ABREVADEROS", 10, true, true),
        new GrupoBase(18, "ALAMBRADOS, TRANQUERAS Y VALLAS", 10, true, true),
        new GrupoBase(19, "VIVIENDAS PARA EL PERSONAL", 20, true, true),
        new GrupoBase(20, "MUEBLES Y ENSERES EN VIVIENDAS DE PERSONAL", 10, true, true),
        new GrupoBase(21, "SILOS, ALMACENES Y GALPONES", 20, true, true),
        new GrupoBase(22, "TINGLADOS Y COBERTIZOS DE MADERA", 5, true, true),
        new GrupoBase(23, "TINGLADOS Y COBERTIZOS DE METAL", 10, true, true),
        new GrupoBase(24, "INSTALACION DE ELECTRIFICACION Y TELEFONIA RURAL", 10, true, true),
        new GrupoBase(25, "CAMINOS INTERIORES", 10, true, true),
        new GrupoBase(26, "CAÑA DE AZUCAR", 5, true, true),
        new GrupoBase(27, "VIDES", 8, true, true),
        new GrupoBase(28, "FRUTALES", 10, true, true),
        new GrupoBase(29, "LINEAS DE RECOLECCION DE LA INDUSTRIA PETROLERA", 5, true, true),
        new GrupoBase(30, "POZOS PETROLEROS", 5, true, true),
        new GrupoBase(31, "EQUIPOS DE CAMPO DE LA INDUSTRIA PETROLERA", 8, true, true),
        new GrupoBase(32, "PLANTA DE PROCESAMIENTO DE LA INDUSTRIA PETROLERA", 8, true, true),
        new GrupoBase(33, "DUCTOS DE LA INDUSTRIA PETROLERA", 10, true, true),
        new GrupoBase(34, "TERRENOS", 0, false, true),
        new GrupoBase(36, "OTROS ACTIVOS FIJOS", 0, false, false),
        new GrupoBase(37, "ACTIVOS INTANGIBLES", 5, true, true),
        new GrupoBase(38, "EQUIPO E INSTALACIONES", 8, true, true),
        new GrupoBase(39, "OTRAS PLANTACIONES", 8, true, true),
        new GrupoBase(40, "ACTIVOS MUSEOLOGICOS Y CULTURALES", 0, false, false)
    );

    private final GrupoContableRepository grupos;
    private final AuxiliarRepository auxiliares;

    public CatalogoGruposVsiAfSeeder(GrupoContableRepository grupos, AuxiliarRepository auxiliares) {
        this.grupos = grupos;
        this.auxiliares = auxiliares;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        sustituirFilaDemo();
        for (GrupoBase base : CATALOGO) {
            GrupoContable grupo = grupos.findByNombreIgnoreCase(base.nombre()).orElseGet(GrupoContable::new);
            boolean nuevo = grupo.getId() == null;
            grupo.setCodigo(base.codigo());
            grupo.setNombre(base.nombre());
            if (nuevo || grupo.getVidaUtilAnios() == null) grupo.setVidaUtilAnios(base.vidaUtil());
            if (nuevo || grupo.getDepreciar() == null) grupo.setDepreciar(base.depreciar());
            if (nuevo || grupo.getActualizar() == null) grupo.setActualizar(base.actualizar());
            if (nuevo || grupo.getActivo() == null) grupo.setActivo(true);
            grupos.save(grupo);
        }
    }

    private void sustituirFilaDemo() {
        GrupoContable demo = grupos.findByNombreIgnoreCase("GRUPO DEMO PRUEBAS").orElse(null);
        if (demo == null || grupos.findByNombreIgnoreCase("EDIFICACIONES").isPresent()) return;

        demo.setCodigo(1);
        demo.setNombre("EDIFICACIONES");
        demo.setVidaUtilAnios(40);
        demo.setObservaciones(null);
        demo.setDepreciar(true);
        demo.setActualizar(true);
        demo.setActivo(true);
        grupos.save(demo);

        for (Auxiliar auxiliar : auxiliares.findByGrupo_IdOrderByCodigoAsc(demo.getId())) {
            if ("DEMO01".equalsIgnoreCase(auxiliar.getCodigo())
                || "AUXILIAR DE PRUEBA".equalsIgnoreCase(auxiliar.getNombre())) {
                auxiliar.setCodigo("1");
                auxiliar.setNombre("LUCHITO");
                auxiliar.setActivo(true);
                auxiliares.save(auxiliar);
                break;
            }
        }
    }
}
