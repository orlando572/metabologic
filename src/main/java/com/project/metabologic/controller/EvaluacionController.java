package com.project.metabologic.controller;

import com.project.metabologic.dto.ResultadoMetabolicoDTO;
import com.project.metabologic.dto.SolicitudEvaluacionDTO;
import com.project.metabologic.service.EvaluacionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador de Evaluación Antropométrica y Metabólica
 *
 * Operaciones expuestas: OP-1 POST /api/evaluacion/metabolismo → Calcula TMB +
 * GET + IMC + alertas OP-2 GET /api/evaluacion/imc → Calcula IMC y
 * clasificación OP-3 POST /api/evaluacion/comparar-formulas → Compara
 * Harris-Benedict, Mifflin, Katch-McArdle OP-4 POST
 * /api/evaluacion/alertas-clinicas → Genera alertas clínicas
 */
@RestController
@RequestMapping("/api/evaluacion")
public class EvaluacionController {

	private final EvaluacionService evaluacionService;

	public EvaluacionController(EvaluacionService evaluacionService) {
		this.evaluacionService = evaluacionService;
	}

	/**
	 * OP-1: Cálculo completo del metabolismo basal y gasto energético total.
	 * Selecciona automáticamente la fórmula según el modo (BASICO / AVANZADO).
	 */
	@PostMapping("/metabolismo")
	public ResponseEntity<ResultadoMetabolicoDTO> calcularMetabolismo(@RequestBody SolicitudEvaluacionDTO solicitud) {
		ResultadoMetabolicoDTO resultado = evaluacionService.calcularMetabolismo(solicitud);
		return ResponseEntity.ok(resultado);
	}

	/**
	 * OP-2: Cálculo rápido del IMC y su clasificación (OMS).
	 */
	@GetMapping("/imc")
	public ResponseEntity<ResultadoMetabolicoDTO> calcularImc(
	        @RequestParam(value = "peso", required = false) Double peso,
	        @RequestParam(value = "talla", required = false) Double talla) {

	    if (peso == null || talla == null) {
	        throw new IllegalArgumentException("Los parámetros 'peso' y 'talla' son obligatorios");
	    }

	    ResultadoMetabolicoDTO resultado = evaluacionService.calcularImc(peso, talla);
	    return ResponseEntity.ok(resultado);
	}

	/**
	 * OP-3: Compara los tres modelos de TMB disponibles para el mismo paciente.
	 */
	@PostMapping("/comparar-formulas")
	public ResponseEntity<List<ResultadoMetabolicoDTO>> compararFormulas(
			@RequestBody SolicitudEvaluacionDTO solicitud) {
		List<ResultadoMetabolicoDTO> comparacion = evaluacionService.compararFormulas(solicitud);
		return ResponseEntity.ok(comparacion);
	}

	/**
	 * OP-4: Genera alertas clínicas basadas en IMC, perímetros y bioquímica.
	 */
	@PostMapping("/alertas-clinicas")
	public ResponseEntity<List<String>> generarAlertasClinicas(@RequestBody SolicitudEvaluacionDTO solicitud) {
		List<String> alertas = evaluacionService.generarAlertasClinicas(solicitud);
		return ResponseEntity.ok(alertas);
	}

	// Manejo de errores de validación
	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<String> handleValidationError(IllegalArgumentException ex) {
		return ResponseEntity.badRequest().body(ex.getMessage());
	}
}
