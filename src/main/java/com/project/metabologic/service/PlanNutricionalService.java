package com.project.metabologic.service;

import com.project.metabologic.dto.PlanNutricionalDTO;
import com.project.metabologic.dto.SolicitudPlanDTO;
import com.project.metabologic.dto.ValidacionAlergiaDTO;
import com.project.metabologic.enums.ObjetivoEnum;
import com.project.metabologic.model.DistribucionMacros;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class PlanNutricionalService {

	/**
	 * OP-5: Genera un plan nutricional con restricciones clínicas y preferencias
	 */
	public PlanNutricionalDTO generarPlan(SolicitudPlanDTO solicitud) {
		validarSolicitud(solicitud);

		double caloriasObjetivo = calcularCaloriasObjetivo(solicitud.getCaloriasBase(), solicitud.getObjetivo());
		DistribucionMacros macros = calcularDistribucionMacros(caloriasObjetivo, solicitud.getObjetivo());

		List<String> restricciones = new ArrayList<>();
		List<String> advertencias = new ArrayList<>();

		// Aplicar restricciones por patología
		if (solicitud.getPatologias() != null) {
			for (String patologia : solicitud.getPatologias()) {
				switch (patologia.toUpperCase()) {
				case "DIABETES" -> restricciones.add("Carga glucémica limitada a 80 unidades/día");
				case "HIPERTENSION" -> restricciones.add("Sodio máximo: 1500 mg/día");
				case "DISLIPIDEMIA" -> restricciones.add("Grasas saturadas < 7% del total calórico");
				case "ENFERMEDAD_RENAL" -> {
					restricciones.add("Proteínas limitadas a 0.6–0.8 g/kg/día");
					restricciones.add("Potasio y fósforo restringidos");
				}
				}
			}
		}

		// Advertencias por blacklist vs whitelist
		if (solicitud.getBlacklist() != null && !solicitud.getBlacklist().isEmpty()) {
			advertencias.add(
					"Se excluyeron " + solicitud.getBlacklist().size() + " alimento(s) por preferencia del paciente");
		}
		if (solicitud.getWhitelist() != null && !solicitud.getWhitelist().isEmpty()) {
			advertencias
					.add("Se priorizaron " + solicitud.getWhitelist().size() + " alimento(s) favoritos del paciente");
		}

		PlanNutricionalDTO plan = new PlanNutricionalDTO();
		plan.setId(System.currentTimeMillis());
		plan.setUsuarioId(solicitud.getUsuarioId());
		plan.setObjetivo(solicitud.getObjetivo());
		plan.setTmb(solicitud.getCaloriasBase());
		plan.setGet(solicitud.getCaloriasBase());
		plan.setCaloriasObjetivo(caloriasObjetivo);
		plan.setDistribMacros(macros);
		plan.setEstado("BORRADOR");
		plan.setFechaGeneracion(LocalDate.now());
		plan.setRestriccionesAplicadas(restricciones);
		plan.setAdvertencias(advertencias);

		return plan;
	}

	/**
	 * OP-6: Valida si un alimento es seguro para un usuario (alergias)
	 */
	public ValidacionAlergiaDTO validarSeguridadAlimentaria(Long usuarioId, List<String> alergiasUsuario,
			String alimentoNombre, List<String> alergenosAlimento) {
		if (alergiasUsuario == null)
			alergiasUsuario = new ArrayList<>();
		if (alergenosAlimento == null)
			alergenosAlimento = new ArrayList<>();

		List<String> conflictos = new ArrayList<>();
		for (String alergeno : alergenosAlimento) {
			for (String alergia : alergiasUsuario) {
				if (alergia.equalsIgnoreCase(alergeno)) {
					conflictos.add(alergeno);
				}
			}
		}

		ValidacionAlergiaDTO resultado = new ValidacionAlergiaDTO();
		resultado.setUsuarioId(usuarioId);
		resultado.setAlimentoNombre(alimentoNombre);
		resultado.setAlergenosAlimento(alergenosAlimento);
		resultado.setAlergiasUsuario(alergiasUsuario);
		resultado.setConflictos(conflictos);
		resultado.setEsSeguro(conflictos.isEmpty());
		resultado.setMensaje(conflictos.isEmpty() ? "Alimento seguro para el paciente"
				: "PELIGRO: Contiene alérgenos registrados: " + conflictos);

		return resultado;
	}

	/**
	 * OP-7: Calcula la distribución de macros para unas calorías y objetivo dado
	 */
	public DistribucionMacros calcularDistribucionMacros(Double calorias, ObjetivoEnum objetivo) {
		if (calorias == null || calorias <= 0)
			throw new IllegalArgumentException("Calorías deben ser positivas");

		double pctProteinas, pctCarbos, pctGrasas;

		switch (objetivo) {
		case PERDIDA_PESO -> {
			pctProteinas = 0.30;
			pctCarbos = 0.40;
			pctGrasas = 0.30;
		}
		case GANANCIA_MUSCULAR -> {
			pctProteinas = 0.35;
			pctCarbos = 0.45;
			pctGrasas = 0.20;
		}
		default -> { // MANTENIMIENTO
			pctProteinas = 0.25;
			pctCarbos = 0.50;
			pctGrasas = 0.25;
		}
		}

		DistribucionMacros macros = new DistribucionMacros();
		macros.setCaloriasTotal(calorias);
		macros.setProteinasG(round2((calorias * pctProteinas) / 4.0));
		macros.setCarbohidratosG(round2((calorias * pctCarbos) / 4.0));
		macros.setGrasasG(round2((calorias * pctGrasas) / 9.0));
		macros.setPorcentajeProteinas(pctProteinas * 100);
		macros.setPorcentajeCarbohidratos(pctCarbos * 100);
		macros.setPorcentajeGrasas(pctGrasas * 100);

		return macros;
	}

	/**
	 * OP-8: Ajusta las calorías objetivo según el objetivo terapéutico
	 */
	public Double calcularCaloriasObjetivo(Double get, ObjetivoEnum objetivo) {
		if (get == null || get <= 0)
			throw new IllegalArgumentException("GET debe ser positivo");
		return switch (objetivo) {
		case PERDIDA_PESO -> round2(get - 500);
		case GANANCIA_MUSCULAR -> round2(get + 400);
		case MANTENIMIENTO -> round2(get);
		};
	}

	private double round2(double val) {
		return Math.round(val * 100.0) / 100.0;
	}

	private void validarSolicitud(SolicitudPlanDTO s) {
		if (s.getUsuarioId() == null)
			throw new IllegalArgumentException("usuarioId requerido");
		if (s.getObjetivo() == null)
			throw new IllegalArgumentException("objetivo requerido");
		if (s.getCaloriasBase() == null || s.getCaloriasBase() <= 0)
			throw new IllegalArgumentException("caloriasBase inválidas");
	}
}
