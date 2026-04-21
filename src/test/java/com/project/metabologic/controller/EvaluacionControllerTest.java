package com.project.metabologic.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("EvaluacionController - Pruebas")
public class EvaluacionControllerTest {

    @Autowired
    MockMvc mockMvc;

    // ─── OP-1: POST /api/evaluacion/metabolismo ───────────────────────────────

    @Test
    @DisplayName("OP-1 | Caso 1: POST /metabolismo con datos válidos retorna 200")
    public void testCalcularMetabolismo_solicitudValida_retorna200() throws Exception {
        URI uri = new URI("/api/evaluacion/metabolismo");
        MockHttpServletRequestBuilder req = MockMvcRequestBuilders.post(uri)
                .accept(MediaType.APPLICATION_JSON);
        req.contentType(MediaType.APPLICATION_JSON);
        req.content("{\"usuarioId\":1,\"peso\":75.0,\"talla\":175.0,\"edad\":30,"
                + "\"sexo\":\"MASCULINO\",\"nivelActividad\":\"MODERADO\",\"modo\":\"BASICO\"}");

        MvcResult result = mockMvc.perform(req).andReturn();
        assertEquals(HttpStatus.OK.value(), result.getResponse().getStatus());
    }

    @Test
    @DisplayName("OP-1 | Caso 2: POST /metabolismo retorna TMB y fórmula en el body")
    public void testCalcularMetabolismo_respuestaConTmbYFormula() throws Exception {
        URI uri = new URI("/api/evaluacion/metabolismo");
        MockHttpServletRequestBuilder req = MockMvcRequestBuilders.post(uri)
                .accept(MediaType.APPLICATION_JSON);
        req.contentType(MediaType.APPLICATION_JSON);
        req.content("{\"usuarioId\":1,\"peso\":75.0,\"talla\":175.0,\"edad\":30,"
                + "\"sexo\":\"MASCULINO\",\"nivelActividad\":\"MODERADO\",\"modo\":\"BASICO\"}");

        MvcResult result = mockMvc.perform(req).andReturn();
        String body = result.getResponse().getContentAsString();

        assertEquals(HttpStatus.OK.value(), result.getResponse().getStatus());
        assertTrue(body.contains("tmb"));
        assertTrue(body.contains("Mifflin-St Jeor"));
    }

    @Test
    @DisplayName("OP-1 | Caso 3: POST /metabolismo modo AVANZADO con masa magra usa Katch-McArdle")
    public void testCalcularMetabolismo_modoAvanzado_usaKatchMcArdle() throws Exception {
        URI uri = new URI("/api/evaluacion/metabolismo");
        MockHttpServletRequestBuilder req = MockMvcRequestBuilders.post(uri)
                .accept(MediaType.APPLICATION_JSON);
        req.contentType(MediaType.APPLICATION_JSON);
        req.content("{\"usuarioId\":2,\"peso\":80.0,\"talla\":178.0,\"edad\":28,"
                + "\"sexo\":\"MASCULINO\",\"nivelActividad\":\"INTENSO\","
                + "\"modo\":\"AVANZADO\",\"masaMagra\":65.0}");

        MvcResult result = mockMvc.perform(req).andReturn();
        String body = result.getResponse().getContentAsString();

        assertEquals(HttpStatus.OK.value(), result.getResponse().getStatus());
        assertTrue(body.contains("Katch-McArdle"));
    }

    // ─── OP-2: GET /api/evaluacion/imc ───────────────────────────────────────

    @Test
    @DisplayName("OP-2 | Caso 1: GET /imc con peso y talla válidos retorna 200")
    public void testCalcularImc_parametrosValidos_retorna200() throws Exception {
        MockHttpServletRequestBuilder req = MockMvcRequestBuilders.get("/api/evaluacion/imc")
                .param("peso", "75.0")
                .param("talla", "175.0")
                .accept(MediaType.APPLICATION_JSON);

        MvcResult result = mockMvc.perform(req).andReturn();
        assertEquals(HttpStatus.OK.value(), result.getResponse().getStatus());
    }

    @Test
    @DisplayName("OP-2 | Caso 2: GET /imc retorna IMC y clasificación en el body")
    public void testCalcularImc_retornaImcYClasificacion() throws Exception {
        MockHttpServletRequestBuilder req = MockMvcRequestBuilders.get("/api/evaluacion/imc")
                .param("peso", "70.0")
                .param("talla", "175.0")
                .accept(MediaType.APPLICATION_JSON);

        MvcResult result = mockMvc.perform(req).andReturn();
        String body = result.getResponse().getContentAsString();

        assertEquals(HttpStatus.OK.value(), result.getResponse().getStatus());
        assertTrue(body.contains("imc"));
        assertTrue(body.contains("clasificacionImc"));
    }

    @Test
    @DisplayName("OP-2 | Caso 3: GET /imc sin parámetros retorna 400")
    public void testCalcularImc_sinParametros_retorna400() throws Exception {
        MockHttpServletRequestBuilder req = MockMvcRequestBuilders.get("/api/evaluacion/imc")
                .accept(MediaType.APPLICATION_JSON);

        MvcResult result = mockMvc.perform(req).andReturn();

        assertEquals(HttpStatus.BAD_REQUEST.value(), result.getResponse().getStatus());
    }

    // ─── OP-3: POST /api/evaluacion/comparar-formulas ────────────────────────

    @Test
    @DisplayName("OP-3 | Caso 1: POST /comparar-formulas retorna 200")
    public void testCompararFormulas_solicitudValida_retorna200() throws Exception {
        URI uri = new URI("/api/evaluacion/comparar-formulas");
        MockHttpServletRequestBuilder req = MockMvcRequestBuilders.post(uri)
                .accept(MediaType.APPLICATION_JSON);
        req.contentType(MediaType.APPLICATION_JSON);
        req.content("{\"peso\":75.0,\"talla\":175.0,\"edad\":30,"
                + "\"sexo\":\"MASCULINO\",\"nivelActividad\":\"MODERADO\",\"modo\":\"BASICO\"}");

        MvcResult result = mockMvc.perform(req).andReturn();
        assertEquals(HttpStatus.OK.value(), result.getResponse().getStatus());
    }

    @Test
    @DisplayName("OP-3 | Caso 2: POST /comparar-formulas sin masa magra retorna 2 fórmulas")
    public void testCompararFormulas_sinMasaMagra_dosSFormulas() throws Exception {
        URI uri = new URI("/api/evaluacion/comparar-formulas");
        MockHttpServletRequestBuilder req = MockMvcRequestBuilders.post(uri)
                .accept(MediaType.APPLICATION_JSON);
        req.contentType(MediaType.APPLICATION_JSON);
        req.content("{\"peso\":75.0,\"talla\":175.0,\"edad\":30,"
                + "\"sexo\":\"FEMENINO\",\"nivelActividad\":\"LIGERO\",\"modo\":\"BASICO\"}");

        MvcResult result = mockMvc.perform(req).andReturn();
        String body = result.getResponse().getContentAsString();

        assertEquals(HttpStatus.OK.value(), result.getResponse().getStatus());
        assertTrue(body.contains("Harris-Benedict"));
        assertTrue(body.contains("Mifflin-St Jeor"));
    }

    @Test
    @DisplayName("OP-3 | Caso 3: POST /comparar-formulas con masa magra incluye Katch-McArdle")
    public void testCompararFormulas_conMasaMagra_incluyeKatchMcArdle() throws Exception {
        URI uri = new URI("/api/evaluacion/comparar-formulas");
        MockHttpServletRequestBuilder req = MockMvcRequestBuilders.post(uri)
                .accept(MediaType.APPLICATION_JSON);
        req.contentType(MediaType.APPLICATION_JSON);
        req.content("{\"peso\":80.0,\"talla\":178.0,\"edad\":28,"
                + "\"sexo\":\"MASCULINO\",\"nivelActividad\":\"INTENSO\","
                + "\"modo\":\"AVANZADO\",\"masaMagra\":65.0}");

        MvcResult result = mockMvc.perform(req).andReturn();
        String body = result.getResponse().getContentAsString();

        assertEquals(HttpStatus.OK.value(), result.getResponse().getStatus());
        assertTrue(body.contains("Katch-McArdle"));
    }

    // ─── OP-4: POST /api/evaluacion/alertas-clinicas ─────────────────────────

    @Test
    @DisplayName("OP-4 | Caso 1: POST /alertas-clinicas paciente sano retorna lista vacía")
    public void testAlertasClinicas_pacienteSano_listaVacia() throws Exception {
        URI uri = new URI("/api/evaluacion/alertas-clinicas");
        MockHttpServletRequestBuilder req = MockMvcRequestBuilders.post(uri)
                .accept(MediaType.APPLICATION_JSON);
        req.contentType(MediaType.APPLICATION_JSON);
        req.content("{\"peso\":70.0,\"talla\":175.0,\"edad\":25,"
                + "\"sexo\":\"MASCULINO\",\"nivelActividad\":\"MODERADO\",\"modo\":\"BASICO\"}");

        MvcResult result = mockMvc.perform(req).andReturn();
        String body = result.getResponse().getContentAsString();

        assertEquals(HttpStatus.OK.value(), result.getResponse().getStatus());
        assertEquals("[]", body);
    }

    @Test
    @DisplayName("OP-4 | Caso 2: POST /alertas-clinicas con glucosa alta genera alerta de diabetes")
    public void testAlertasClinicas_glucosaAlta_alertaDiabetes() throws Exception {
        URI uri = new URI("/api/evaluacion/alertas-clinicas");
        MockHttpServletRequestBuilder req = MockMvcRequestBuilders.post(uri)
                .accept(MediaType.APPLICATION_JSON);
        req.contentType(MediaType.APPLICATION_JSON);
        req.content("{\"peso\":80.0,\"talla\":175.0,\"edad\":45,"
                + "\"sexo\":\"MASCULINO\",\"nivelActividad\":\"SEDENTARIO\","
                + "\"modo\":\"AVANZADO\",\"glucosa\":135.0}");

        MvcResult result = mockMvc.perform(req).andReturn();
        String body = result.getResponse().getContentAsString();

        assertEquals(HttpStatus.OK.value(), result.getResponse().getStatus());
        assertTrue(body.contains("diabetes") || body.contains("Glucosa"));
    }

    @Test
    @DisplayName("OP-4 | Caso 3: POST /alertas-clinicas con obesidad genera alerta de IMC")
    public void testAlertasClinicas_obesidad_alertaImc() throws Exception {
        URI uri = new URI("/api/evaluacion/alertas-clinicas");
        MockHttpServletRequestBuilder req = MockMvcRequestBuilders.post(uri)
                .accept(MediaType.APPLICATION_JSON);
        req.contentType(MediaType.APPLICATION_JSON);
        req.content("{\"peso\":110.0,\"talla\":170.0,\"edad\":40,"
                + "\"sexo\":\"MASCULINO\",\"nivelActividad\":\"SEDENTARIO\",\"modo\":\"BASICO\"}");

        MvcResult result = mockMvc.perform(req).andReturn();
        String body = result.getResponse().getContentAsString();

        assertEquals(HttpStatus.OK.value(), result.getResponse().getStatus());
        assertTrue(body.contains("Obesidad"));
    }
}
