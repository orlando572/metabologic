package com.project.metabologic.service;

import com.project.metabologic.dto.PlanNutricionalDTO;
import com.project.metabologic.dto.SolicitudPlanDTO;
import com.project.metabologic.dto.ValidacionAlergiaDTO;
import com.project.metabologic.enums.ObjetivoEnum;
import com.project.metabologic.model.DistribucionMacros;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PlanNutricionalService - Pruebas Unitarias")
class PlanNutricionalServiceTest {

    private PlanNutricionalService service;

    @BeforeEach
    void setUp() {
        service = new PlanNutricionalService();
    }

    // ─── OP-5: generarPlan ────────────────────────────────────────────────────

    @Test
    @DisplayName("OP-5 | Caso 1: Plan de pérdida de peso aplica déficit -500 kcal")
    void generarPlan_perdidaPeso_aplicaDeficit() {
        SolicitudPlanDTO solicitud = solicitudBase(2000.0, ObjetivoEnum.PERDIDA_PESO);

        PlanNutricionalDTO plan = service.generarPlan(solicitud);

        assertEquals(1500.0, plan.getCaloriasObjetivo(), 0.01);
        assertEquals(ObjetivoEnum.PERDIDA_PESO, plan.getObjetivo());
        assertNotNull(plan.getDistribMacros());
    }

    @Test
    @DisplayName("OP-5 | Caso 2: Plan de ganancia muscular aplica superávit +400 kcal")
    void generarPlan_gananciaMuscular_aplicaSuperavit() {
        SolicitudPlanDTO solicitud = solicitudBase(2200.0, ObjetivoEnum.GANANCIA_MUSCULAR);

        PlanNutricionalDTO plan = service.generarPlan(solicitud);

        assertEquals(2600.0, plan.getCaloriasObjetivo(), 0.01);
    }

    @Test
    @DisplayName("OP-5 | Caso 3: Patología DIABETES agrega restricción de carga glucémica")
    void generarPlan_conDiabetes_agregarRestriccionGlucemica() {
        SolicitudPlanDTO solicitud = solicitudBase(1800.0, ObjetivoEnum.MANTENIMIENTO);
        solicitud.setPatologias(List.of("DIABETES"));

        PlanNutricionalDTO plan = service.generarPlan(solicitud);

        assertTrue(plan.getRestriccionesAplicadas().stream()
                .anyMatch(r -> r.toLowerCase().contains("glucémica") || r.toLowerCase().contains("glucemica")));
    }

    @Test
    @DisplayName("OP-5 | Caso 4: Solicitud sin usuarioId lanza IllegalArgumentException")
    void generarPlan_sinUsuarioId_lanzaExcepcion() {
        SolicitudPlanDTO solicitud = new SolicitudPlanDTO();
        solicitud.setObjetivo(ObjetivoEnum.MANTENIMIENTO);
        solicitud.setCaloriasBase(2000.0);
        // usuarioId = null

        assertThrows(IllegalArgumentException.class, () -> service.generarPlan(solicitud));
    }

    // ─── OP-6: validarSeguridadAlimentaria ───────────────────────────────────

    @Test
    @DisplayName("OP-6 | Caso 1: Alimento sin alérgenos coincidentes → esSeguro=true")
    void validarAlergia_sinConflictos_esSeguro() {
        ValidacionAlergiaDTO resultado = service.validarSeguridadAlimentaria(
                1L,
                List.of("gluten", "lactosa"),
                "Arroz blanco",
                List.of("ninguno"));

        assertTrue(resultado.isEsSeguro());
        assertTrue(resultado.getConflictos().isEmpty());
        assertEquals("Alimento seguro para el paciente", resultado.getMensaje());
    }

    @Test
    @DisplayName("OP-6 | Caso 2: Alimento con alérgeno coincidente → esSeguro=false")
    void validarAlergia_conConflicto_noEsSeguro() {
        ValidacionAlergiaDTO resultado = service.validarSeguridadAlimentaria(
                2L,
                List.of("gluten", "mariscos"),
                "Pan de trigo",
                List.of("gluten", "sésamo"));

        assertFalse(resultado.isEsSeguro());
        assertTrue(resultado.getConflictos().contains("gluten"));
        assertTrue(resultado.getMensaje().contains("PELIGRO"));
    }

    @Test
    @DisplayName("OP-6 | Caso 3: Lista de alergias vacía → siempre seguro")
    void validarAlergia_sinAlergias_siempreSeguro() {
        ValidacionAlergiaDTO resultado = service.validarSeguridadAlimentaria(
                3L,
                List.of(),
                "Leche",
                List.of("lactosa", "caseína"));

        assertTrue(resultado.isEsSeguro());
        assertEquals(3L, resultado.getUsuarioId());
    }

    @Test
    @DisplayName("OP-6 | Caso 4: Múltiples conflictos de alérgenos registrados")
    void validarAlergia_multiplesConflictos_listaCompleta() {
        ValidacionAlergiaDTO resultado = service.validarSeguridadAlimentaria(
                4L,
                List.of("gluten", "lactosa", "mariscos"),
                "Pizza con mariscos",
                List.of("gluten", "lactosa", "tomate"));

        assertFalse(resultado.isEsSeguro());
        assertEquals(2, resultado.getConflictos().size());
        assertTrue(resultado.getConflictos().containsAll(List.of("gluten", "lactosa")));
    }

    // ─── OP-7: calcularDistribucionMacros ────────────────────────────────────

    @Test
    @DisplayName("OP-7 | Caso 1: Pérdida de peso tiene mayor % proteínas (30%)")
    void distribucionMacros_perdidaPeso_porcentajesCorrectos() {
        DistribucionMacros macros = service.calcularDistribucionMacros(2000.0, ObjetivoEnum.PERDIDA_PESO);

        assertEquals(30.0, macros.getPorcentajeProteinas(), 0.01);
        assertEquals(40.0, macros.getPorcentajeCarbohidratos(), 0.01);
        assertEquals(30.0, macros.getPorcentajeGrasas(), 0.01);
    }

    @Test
    @DisplayName("OP-7 | Caso 2: Ganancia muscular prioriza proteínas (35%)")
    void distribucionMacros_gananciaMuscular_altaProteina() {
        DistribucionMacros macros = service.calcularDistribucionMacros(2500.0, ObjetivoEnum.GANANCIA_MUSCULAR);

        assertEquals(35.0, macros.getPorcentajeProteinas(), 0.01);
        // Proteínas en gramos: (2500 × 0.35) / 4 = 218.75 g
        assertEquals(218.75, macros.getProteinasG(), 0.01);
    }

    @Test
    @DisplayName("OP-7 | Caso 3: Calorías cero lanza IllegalArgumentException")
    void distribucionMacros_caloriasCero_lanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> service.calcularDistribucionMacros(0.0, ObjetivoEnum.MANTENIMIENTO));
    }

    // ─── OP-8: calcularCaloriasObjetivo ──────────────────────────────────────

    @Test
    @DisplayName("OP-8 | Caso 1: Pérdida de peso resta 500 kcal al GET")
    void caloriasObjetivo_perdidaPeso_resta500() {
        Double resultado = service.calcularCaloriasObjetivo(2000.0, ObjetivoEnum.PERDIDA_PESO);
        assertEquals(1500.0, resultado, 0.01);
    }

    @Test
    @DisplayName("OP-8 | Caso 2: Ganancia muscular suma 400 kcal al GET")
    void caloriasObjetivo_gananciaMuscular_suma400() {
        Double resultado = service.calcularCaloriasObjetivo(2200.0, ObjetivoEnum.GANANCIA_MUSCULAR);
        assertEquals(2600.0, resultado, 0.01);
    }

    @Test
    @DisplayName("OP-8 | Caso 3: Mantenimiento retorna el mismo GET sin modificar")
    void caloriasObjetivo_mantenimiento_sinCambio() {
        Double resultado = service.calcularCaloriasObjetivo(1900.0, ObjetivoEnum.MANTENIMIENTO);
        assertEquals(1900.0, resultado, 0.01);
    }

    @Test
    @DisplayName("OP-8 | Caso 4: GET negativo lanza IllegalArgumentException")
    void caloriasObjetivo_getNegativo_lanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> service.calcularCaloriasObjetivo(-100.0, ObjetivoEnum.PERDIDA_PESO));
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private SolicitudPlanDTO solicitudBase(Double calorias, ObjetivoEnum objetivo) {
        SolicitudPlanDTO s = new SolicitudPlanDTO();
        s.setUsuarioId(1L);
        s.setCaloriasBase(calorias);
        s.setObjetivo(objetivo);
        return s;
    }
}
