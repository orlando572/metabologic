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
@DisplayName("PlanNutricionalController - Pruebas")
public class PlanNutricionalControllerTest {

	@Autowired
	MockMvc mockMvc;

	// ─── OP-5: POST /api/plan/generar ────────────────────────────────────────

	@Test
	@DisplayName("OP-5 | Caso 1: POST /generar con datos válidos retorna 200")
	public void testGenerarPlan_solicitudValida_retorna200() throws Exception {
		URI uri = new URI("/api/plan/generar");
		MockHttpServletRequestBuilder req = MockMvcRequestBuilders.post(uri).accept(MediaType.APPLICATION_JSON);
		req.contentType(MediaType.APPLICATION_JSON);
		req.content("{\"usuarioId\":1,\"objetivo\":\"PERDIDA_PESO\",\"caloriasBase\":2000.0}");

		MvcResult result = mockMvc.perform(req).andReturn();
		assertEquals(HttpStatus.OK.value(), result.getResponse().getStatus());
	}

	@Test
	@DisplayName("OP-5 | Caso 2: POST /generar retorna calorías objetivo y distribución de macros")
	public void testGenerarPlan_retornaCaloriasYMacros() throws Exception {
		URI uri = new URI("/api/plan/generar");
		MockHttpServletRequestBuilder req = MockMvcRequestBuilders.post(uri).accept(MediaType.APPLICATION_JSON);
		req.contentType(MediaType.APPLICATION_JSON);
		req.content("{\"usuarioId\":1,\"objetivo\":\"PERDIDA_PESO\",\"caloriasBase\":2000.0}");

		MvcResult result = mockMvc.perform(req).andReturn();
		String body = result.getResponse().getContentAsString();

		assertEquals(HttpStatus.OK.value(), result.getResponse().getStatus());
		assertTrue(body.contains("caloriasObjetivo"));
		assertTrue(body.contains("distribMacros"));
	}

	@Test
	@DisplayName("OP-5 | Caso 3: POST /generar con patología DIABETES incluye restricción glucémica")
	public void testGenerarPlan_conDiabetes_restriccionGlucemica() throws Exception {
		URI uri = new URI("/api/plan/generar");
		MockHttpServletRequestBuilder req = MockMvcRequestBuilders.post(uri).accept(MediaType.APPLICATION_JSON);
		req.contentType(MediaType.APPLICATION_JSON);
		req.content("{\"usuarioId\":2,\"objetivo\":\"MANTENIMIENTO\",\"caloriasBase\":1800.0,"
				+ "\"patologias\":[\"DIABETES\"]}");

		MvcResult result = mockMvc.perform(req).andReturn();
		String body = result.getResponse().getContentAsString();

		assertEquals(HttpStatus.OK.value(), result.getResponse().getStatus());
		assertTrue(body.contains("glucémica") || body.contains("glucemica"));
	}

	// ─── OP-6: POST /api/plan/validar-alergia ────────────────────────────────

	@Test
	@DisplayName("OP-6 | Caso 1: POST /validar-alergia alimento sin conflicto retorna esSeguro true")
	public void testValidarAlergia_alimentoSeguro_esSeguroTrue() throws Exception {
		URI uri = new URI("/api/plan/validar-alergia");
		MockHttpServletRequestBuilder req = MockMvcRequestBuilders.post(uri).accept(MediaType.APPLICATION_JSON);
		req.contentType(MediaType.APPLICATION_JSON);
		req.content("{\"usuarioId\":1,\"alimentoNombre\":\"Arroz blanco\","
				+ "\"alergiasUsuario\":[\"gluten\"],\"alergenosAlimento\":[\"ninguno\"]}");

		MvcResult result = mockMvc.perform(req).andReturn();
		String body = result.getResponse().getContentAsString();

		assertEquals(HttpStatus.OK.value(), result.getResponse().getStatus());
		assertTrue(body.contains("\"esSeguro\":true"));
	}

	@Test
	@DisplayName("OP-6 | Caso 2: POST /validar-alergia alimento con alérgeno coincidente retorna esSeguro false")
	public void testValidarAlergia_alimentoPeligroso_esSeguroFalse() throws Exception {
		URI uri = new URI("/api/plan/validar-alergia");
		MockHttpServletRequestBuilder req = MockMvcRequestBuilders.post(uri).accept(MediaType.APPLICATION_JSON);
		req.contentType(MediaType.APPLICATION_JSON);
		req.content("{\"usuarioId\":2,\"alimentoNombre\":\"Pan integral\","
				+ "\"alergiasUsuario\":[\"gluten\"],\"alergenosAlimento\":[\"gluten\",\"sesamo\"]}");

		MvcResult result = mockMvc.perform(req).andReturn();
		String body = result.getResponse().getContentAsString();

		assertEquals(HttpStatus.OK.value(), result.getResponse().getStatus());
		assertTrue(body.contains("\"esSeguro\":false"));
		assertTrue(body.contains("PELIGRO"));
	}

	@Test
	@DisplayName("OP-6 | Caso 3: POST /validar-alergia respuesta contiene datos del usuario y alimento")
	public void testValidarAlergia_respuestaContieneUsuarioYAlimento() throws Exception {
		URI uri = new URI("/api/plan/validar-alergia");
		MockHttpServletRequestBuilder req = MockMvcRequestBuilders.post(uri).accept(MediaType.APPLICATION_JSON);
		req.contentType(MediaType.APPLICATION_JSON);
		req.content("{\"usuarioId\":3,\"alimentoNombre\":\"Leche\","
				+ "\"alergiasUsuario\":[\"lactosa\"],\"alergenosAlimento\":[\"lactosa\",\"caseina\"]}");

		MvcResult result = mockMvc.perform(req).andReturn();
		String body = result.getResponse().getContentAsString();

		assertEquals(HttpStatus.OK.value(), result.getResponse().getStatus());
		assertTrue(body.contains("usuarioId"));
		assertTrue(body.contains("alimentoNombre"));
	}

	// ─── OP-7: GET /api/plan/distribucion-macros ─────────────────────────────

	@Test
	@DisplayName("OP-7 | Caso 1: GET /distribucion-macros con parámetros válidos retorna 200")
	public void testDistribucionMacros_parametrosValidos_retorna200() throws Exception {
		MockHttpServletRequestBuilder req = MockMvcRequestBuilders.get("/api/plan/distribucion-macros")
				.param("calorias", "2000.0").param("objetivo", "PERDIDA_PESO").accept(MediaType.APPLICATION_JSON);

		MvcResult result = mockMvc.perform(req).andReturn();
		assertEquals(HttpStatus.OK.value(), result.getResponse().getStatus());
	}

	@Test
	@DisplayName("OP-7 | Caso 2: GET /distribucion-macros retorna proteínas, carbos y grasas en gramos")
	public void testDistribucionMacros_retornaMacrosEnGramos() throws Exception {
		MockHttpServletRequestBuilder req = MockMvcRequestBuilders.get("/api/plan/distribucion-macros")
				.param("calorias", "2000.0").param("objetivo", "GANANCIA_MUSCULAR").accept(MediaType.APPLICATION_JSON);

		MvcResult result = mockMvc.perform(req).andReturn();
		String body = result.getResponse().getContentAsString();

		assertEquals(HttpStatus.OK.value(), result.getResponse().getStatus());
		assertTrue(body.contains("proteinasG"));
		assertTrue(body.contains("carbohidratosG"));
		assertTrue(body.contains("grasasG"));
	}

	@Test
	@DisplayName("OP-7 | Caso 3: GET /distribucion-macros sin parámetros retorna 400")
	public void testDistribucionMacros_sinParametros_retorna400() throws Exception {
		MockHttpServletRequestBuilder req = MockMvcRequestBuilders.get("/api/plan/distribucion-macros")
				.accept(MediaType.APPLICATION_JSON);

		MvcResult result = mockMvc.perform(req).andReturn();
		assertEquals(HttpStatus.BAD_REQUEST.value(), result.getResponse().getStatus());
	}

	// ─── OP-8: GET /api/plan/calorias-objetivo ───────────────────────────────

	@Test
	@DisplayName("OP-8 | Caso 1: GET /calorias-objetivo pérdida de peso resta 500 kcal")
	public void testCaloriasObjetivo_perdidaPeso_resta500() throws Exception {
		MockHttpServletRequestBuilder req = MockMvcRequestBuilders.get("/api/plan/calorias-objetivo")
				.param("get", "2000.0").param("objetivo", "PERDIDA_PESO").accept(MediaType.APPLICATION_JSON);

		MvcResult result = mockMvc.perform(req).andReturn();
		String body = result.getResponse().getContentAsString();

		assertEquals(HttpStatus.OK.value(), result.getResponse().getStatus());
		assertTrue(body.contains("1500.0"));
	}

	@Test
	@DisplayName("OP-8 | Caso 2: GET /calorias-objetivo ganancia muscular suma 400 kcal")
	public void testCaloriasObjetivo_gananciaMuscular_suma400() throws Exception {
		MockHttpServletRequestBuilder req = MockMvcRequestBuilders.get("/api/plan/calorias-objetivo")
				.param("get", "2200.0").param("objetivo", "GANANCIA_MUSCULAR").accept(MediaType.APPLICATION_JSON);

		MvcResult result = mockMvc.perform(req).andReturn();
		String body = result.getResponse().getContentAsString();

		assertEquals(HttpStatus.OK.value(), result.getResponse().getStatus());
		assertTrue(body.contains("2600.0"));
	}

	@Test
	@DisplayName("OP-8 | Caso 3: GET /calorias-objetivo sin parámetros retorna 400")
	public void testCaloriasObjetivo_sinParametros_retorna400() throws Exception {
		MockHttpServletRequestBuilder req = MockMvcRequestBuilders.get("/api/plan/calorias-objetivo")
				.accept(MediaType.APPLICATION_JSON);

		MvcResult result = mockMvc.perform(req).andReturn();
		assertEquals(HttpStatus.BAD_REQUEST.value(), result.getResponse().getStatus());
	}
}
