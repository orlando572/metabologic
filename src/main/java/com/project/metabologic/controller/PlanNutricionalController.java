package com.project.metabologic.controller;

import com.project.metabologic.dto.PlanNutricionalDTO;
import com.project.metabologic.dto.SolicitudPlanDTO;
import com.project.metabologic.dto.ValidacionAlergiaDTO;
import com.project.metabologic.enums.ObjetivoEnum;
import com.project.metabologic.model.DistribucionMacros;
import com.project.metabologic.service.PlanNutricionalService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controlador del Motor de Planificación Nutricional
 *
 * Operaciones expuestas: OP-5 POST /api/plan/generar → Genera plan nutricional
 * completo OP-6 POST /api/plan/validar-alergia → Valida seguridad alimentaria
 * OP-7 GET /api/plan/distribucion-macros → Calcula distribución de
 * macronutrientes OP-8 GET /api/plan/calorias-objetivo → Ajusta calorías según
 * objetivo
 */
@RestController
@RequestMapping("/api/plan")
public class PlanNutricionalController {

	private final PlanNutricionalService planService;

	public PlanNutricionalController(PlanNutricionalService planService) {
		this.planService = planService;
	}

	/**
	 * OP-5: Genera un plan nutricional completo aplicando restricciones clínicas,
	 * alergias, blacklist/whitelist y objetivo metabólico del paciente.
	 */
	@PostMapping("/generar")
	public ResponseEntity<PlanNutricionalDTO> generarPlan(@RequestBody SolicitudPlanDTO solicitud) {
		PlanNutricionalDTO plan = planService.generarPlan(solicitud);
		return ResponseEntity.ok(plan);
	}

	/**
	 * OP-6: Valida si un alimento específico es seguro para un paciente dado su
	 * perfil de alergias (hard constraint / fail-safe).
	 */
	@PostMapping("/validar-alergia")
	public ResponseEntity<ValidacionAlergiaDTO> validarSeguridadAlimentaria(@RequestBody Map<String, Object> body) {

		Long usuarioId = Long.valueOf(body.get("usuarioId").toString());
		String alimentoNombre = body.get("alimentoNombre").toString();

		@SuppressWarnings("unchecked")
		List<String> alergiasUsuario = (List<String>) body.get("alergiasUsuario");
		@SuppressWarnings("unchecked")
		List<String> alergenosAlimento = (List<String>) body.get("alergenosAlimento");

		ValidacionAlergiaDTO resultado = planService.validarSeguridadAlimentaria(usuarioId, alergiasUsuario,
				alimentoNombre, alergenosAlimento);

		// Si el alimento no es seguro, retornamos 200 con esSeguro=false
		// (el frontend decide si bloquearlo; el backend siempre informa)
		return ResponseEntity.ok(resultado);
	}

	/**
	 * OP-7: Calcula la distribución óptima de macronutrientes para un total
	 * calórico y objetivo dado.
	 */
	@GetMapping("/distribucion-macros")
	public ResponseEntity<DistribucionMacros> calcularDistribucionMacros(
			@RequestParam(value = "calorias", required = false) Double calorias,
			@RequestParam(value = "objetivo", required = false) ObjetivoEnum objetivo) {

		if (calorias == null || objetivo == null) {
			throw new IllegalArgumentException("Los parámetros 'calorias' y 'objetivo' son obligatorios");
		}

		DistribucionMacros macros = planService.calcularDistribucionMacros(calorias, objetivo);
		return ResponseEntity.ok(macros);
	}

	/**
	 * OP-8: Calcula las calorías objetivo ajustadas según el objetivo terapéutico
	 * (déficit -500 kcal, superávit +400 kcal, mantenimiento = GET).
	 */
	@GetMapping("/calorias-objetivo")
	public ResponseEntity<Map<String, Double>> calcularCaloriasObjetivo(
			@RequestParam(value = "get", required = false) Double get,
			@RequestParam(value = "objetivo", required = false) ObjetivoEnum objetivo) {

		if (get == null || objetivo == null) {
			throw new IllegalArgumentException("Los parámetros 'get' y 'objetivo' son obligatorios");
		}

		Double calorias = planService.calcularCaloriasObjetivo(get, objetivo);
		return ResponseEntity.ok(Map.of("caloriasObjetivo", calorias, "getOriginal", get));
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<String> handleValidationError(IllegalArgumentException ex) {
		return ResponseEntity.badRequest().body(ex.getMessage());
	}
}
