package com.project.metabologic.service;

import com.project.metabologic.dto.ResultadoMetabolicoDTO;
import com.project.metabologic.dto.SolicitudEvaluacionDTO;
import com.project.metabologic.enums.ModoEvaluacionEnum;
import com.project.metabologic.enums.NivelActividadEnum;
import com.project.metabologic.enums.SexoEnum;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("EvaluacionService - Pruebas Unitarias")
class EvaluacionServiceTest {

    private EvaluacionService service;

    @BeforeEach
    void setUp() {
        service = new EvaluacionService();
    }

    // ─── OP-1: calcularMetabolismo ────────────────────────────────────────────

    @Test
    @DisplayName("OP-1 | Caso 1: TMB masculino modo BASICO con Mifflin-St Jeor")
    void calcularMetabolismo_masculinoBasico_usaMifflinStJeor() {
        SolicitudEvaluacionDTO s = solicitudBasicaMasculina(75.0, 175.0, 30, NivelActividadEnum.MODERADO);

        ResultadoMetabolicoDTO resultado = service.calcularMetabolismo(s);

        // TMB esperada: (10×75) + (6.25×175) - (5×30) + 5 = 750 + 1093.75 - 150 + 5 = 1698.75
        assertEquals(1698.75, resultado.getTmb(), 0.01);
        assertEquals("Mifflin-St Jeor", resultado.getFormulaUsada());
        assertNotNull(resultado.getGet());
        assertTrue(resultado.getGet() > resultado.getTmb());
    }

    @Test
    @DisplayName("OP-1 | Caso 2: TMB femenina modo BASICO con Mifflin-St Jeor")
    void calcularMetabolismo_femeninoBasico_usaMifflinStJeor() {
        SolicitudEvaluacionDTO s = new SolicitudEvaluacionDTO();
        s.setPeso(60.0); s.setTalla(162.0); s.setEdad(25);
        s.setSexo(SexoEnum.FEMENINO);
        s.setNivelActividad(NivelActividadEnum.LIGERO);
        s.setModo(ModoEvaluacionEnum.BASICO);

        ResultadoMetabolicoDTO resultado = service.calcularMetabolismo(s);

        // TMB femenina: (10×60) + (6.25×162) - (5×25) - 161 = 600 + 1012.5 - 125 - 161 = 1326.5
        assertEquals(1326.5, resultado.getTmb(), 0.01);
        assertEquals("BASICO", resultado.getModoEvaluacion());
    }

    @Test
    @DisplayName("OP-1 | Caso 3: Modo AVANZADO con masa magra usa Katch-McArdle")
    void calcularMetabolismo_avanzadoConMasaMagra_usaKatchMcArdle() {
        SolicitudEvaluacionDTO s = solicitudBasicaMasculina(80.0, 178.0, 28, NivelActividadEnum.INTENSO);
        s.setModo(ModoEvaluacionEnum.AVANZADO);
        s.setMasaMagra(65.0);

        ResultadoMetabolicoDTO resultado = service.calcularMetabolismo(s);

        // Katch-McArdle: 370 + (21.6 × 65) = 370 + 1404 = 1774
        assertEquals(1774.0, resultado.getTmb(), 0.01);
        assertEquals("Katch-McArdle", resultado.getFormulaUsada());
    }

    @Test
    @DisplayName("OP-1 | Caso 4: Datos inválidos lanzan IllegalArgumentException")
    void calcularMetabolismo_datosInvalidos_lanzaExcepcion() {
        SolicitudEvaluacionDTO s = new SolicitudEvaluacionDTO();
        s.setPeso(-5.0); s.setTalla(170.0); s.setEdad(30);
        s.setSexo(SexoEnum.MASCULINO);
        s.setModo(ModoEvaluacionEnum.BASICO);

        assertThrows(IllegalArgumentException.class, () -> service.calcularMetabolismo(s));
    }

    // ─── OP-2: calcularImc ────────────────────────────────────────────────────

    @Test
    @DisplayName("OP-2 | Caso 1: IMC peso normal (70 kg / 1.75 m)")
    void calcularImc_pesoNormal_clasificacionCorrecta() {
        ResultadoMetabolicoDTO resultado = service.calcularImc(70.0, 175.0);

        // IMC = 70 / (1.75^2) = 22.86
        assertEquals(22.86, resultado.getImc(), 0.01);
        assertEquals("Peso normal", resultado.getClasificacionImc());
    }

    @Test
    @DisplayName("OP-2 | Caso 2: IMC Obesidad Grado I")
    void calcularImc_obesidadGradoI_clasificacionCorrecta() {
        ResultadoMetabolicoDTO resultado = service.calcularImc(95.0, 170.0);

        // IMC = 95 / (1.70^2) = 32.87
        assertTrue(resultado.getImc() >= 30.0 && resultado.getImc() < 35.0);
        assertEquals("Obesidad Grado I", resultado.getClasificacionImc());
    }

    @Test
    @DisplayName("OP-2 | Caso 3: Talla cero lanza IllegalArgumentException")
    void calcularImc_tallaCero_lanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> service.calcularImc(70.0, 0.0));
    }

    // ─── OP-3: compararFormulas ───────────────────────────────────────────────

    @Test
    @DisplayName("OP-3 | Caso 1: Sin masa magra retorna 2 fórmulas")
    void compararFormulas_sinMasaMagra_retornaDosFormulas() {
        SolicitudEvaluacionDTO s = solicitudBasicaMasculina(75.0, 175.0, 30, NivelActividadEnum.MODERADO);

        List<ResultadoMetabolicoDTO> comparacion = service.compararFormulas(s);

        assertEquals(2, comparacion.size());
        assertEquals("Harris-Benedict", comparacion.get(0).getFormulaUsada());
        assertEquals("Mifflin-St Jeor", comparacion.get(1).getFormulaUsada());
    }

    @Test
    @DisplayName("OP-3 | Caso 2: Con masa magra retorna 3 fórmulas")
    void compararFormulas_conMasaMagra_retornaTresFormulas() {
        SolicitudEvaluacionDTO s = solicitudBasicaMasculina(80.0, 178.0, 28, NivelActividadEnum.INTENSO);
        s.setMasaMagra(65.0);

        List<ResultadoMetabolicoDTO> comparacion = service.compararFormulas(s);

        assertEquals(3, comparacion.size());
        assertTrue(comparacion.stream().anyMatch(r -> "Katch-McArdle".equals(r.getFormulaUsada())));
    }

    @Test
    @DisplayName("OP-3 | Caso 3: Valores de TMB son positivos y distintos entre fórmulas")
    void compararFormulas_valores_sonPositivosYDistintos() {
        SolicitudEvaluacionDTO s = solicitudBasicaMasculina(75.0, 175.0, 30, NivelActividadEnum.MODERADO);

        List<ResultadoMetabolicoDTO> comparacion = service.compararFormulas(s);

        comparacion.forEach(r -> assertTrue(r.getTmb() > 0, "TMB debe ser positiva"));
        // Harris-Benedict tiende a dar valores más altos que Mifflin en adultos
        assertNotEquals(comparacion.get(0).getTmb(), comparacion.get(1).getTmb());
    }

    // ─── OP-4: generarAlertasClinicas ─────────────────────────────────────────

    @Test
    @DisplayName("OP-4 | Caso 1: Sin patologías y peso normal → sin alertas críticas")
    void generarAlertas_pesoNormalSinPatologias_sinAlertas() {
        SolicitudEvaluacionDTO s = solicitudBasicaMasculina(70.0, 175.0, 30, NivelActividadEnum.MODERADO);

        List<String> alertas = service.generarAlertasClinicas(s);

        assertTrue(alertas.isEmpty(), "No debe haber alertas para un paciente sano");
    }

    @Test
    @DisplayName("OP-4 | Caso 2: Obesidad detectada genera alerta IMC")
    void generarAlertas_obesidad_alertaImc() {
        SolicitudEvaluacionDTO s = solicitudBasicaMasculina(110.0, 170.0, 40, NivelActividadEnum.SEDENTARIO);

        List<String> alertas = service.generarAlertasClinicas(s);

        assertTrue(alertas.stream().anyMatch(a -> a.contains("Obesidad")));
    }

    @Test
    @DisplayName("OP-4 | Caso 3: Glucosa > 126 genera alerta de diabetes")
    void generarAlertas_glucosaAlta_alertaDiabetes() {
        SolicitudEvaluacionDTO s = solicitudBasicaMasculina(80.0, 175.0, 45, NivelActividadEnum.SEDENTARIO);
        s.setModo(ModoEvaluacionEnum.AVANZADO);
        s.setGlucosa(135.0);

        List<String> alertas = service.generarAlertasClinicas(s);

        assertTrue(alertas.stream().anyMatch(a -> a.contains("diabetes") || a.contains("Glucosa")));
    }

    @Test
    @DisplayName("OP-4 | Caso 4: Perímetro cintura elevado en mujer genera alerta cardiovascular")
    void generarAlertas_cinturaMujerElevada_alertaCardiovascular() {
        SolicitudEvaluacionDTO s = new SolicitudEvaluacionDTO();
        s.setPeso(78.0); s.setTalla(160.0); s.setEdad(42);
        s.setSexo(SexoEnum.FEMENINO);
        s.setNivelActividad(NivelActividadEnum.SEDENTARIO);
        s.setModo(ModoEvaluacionEnum.AVANZADO);
        s.setPerimetroCintura(92.0); // > 88 cm en mujer → riesgo

        List<String> alertas = service.generarAlertasClinicas(s);

        assertTrue(alertas.stream().anyMatch(a -> a.contains("cintura") || a.contains("cardiovascular")));
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private SolicitudEvaluacionDTO solicitudBasicaMasculina(Double peso, Double talla,
                                                             int edad, NivelActividadEnum actividad) {
        SolicitudEvaluacionDTO s = new SolicitudEvaluacionDTO();
        s.setPeso(peso); s.setTalla(talla); s.setEdad(edad);
        s.setSexo(SexoEnum.MASCULINO);
        s.setNivelActividad(actividad);
        s.setModo(ModoEvaluacionEnum.BASICO);
        return s;
    }
}
