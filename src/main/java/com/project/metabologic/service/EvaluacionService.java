package com.project.metabologic.service;

import com.project.metabologic.dto.ResultadoMetabolicoDTO;
import com.project.metabologic.dto.SolicitudEvaluacionDTO;
import com.project.metabologic.enums.ModoEvaluacionEnum;
import com.project.metabologic.enums.NivelActividadEnum;
import com.project.metabologic.enums.SexoEnum;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class EvaluacionService {

	/**
	 * OP-1: Calcula TMB + GET + IMC + alertas según modo (BASICO o AVANZADO)
	 */
	public ResultadoMetabolicoDTO calcularMetabolismo(SolicitudEvaluacionDTO solicitud) {
		validarDatosBasicos(solicitud);

		ResultadoMetabolicoDTO resultado = new ResultadoMetabolicoDTO();
		double tmb;
		String formula;

		if (solicitud.getModo() == ModoEvaluacionEnum.AVANZADO && solicitud.getMasaMagra() != null) {
			// Katch-McArdle: TMB = 370 + (21.6 × masa magra en kg)
			tmb = 370 + (21.6 * solicitud.getMasaMagra());
			formula = "Katch-McArdle";
		} else if (solicitud.getSexo() == SexoEnum.MASCULINO) {
			// Mifflin-St Jeor Masculino
			tmb = (10 * solicitud.getPeso()) + (6.25 * solicitud.getTalla()) - (5 * solicitud.getEdad()) + 5;
			formula = "Mifflin-St Jeor";
		} else {
			// Mifflin-St Jeor Femenino
			tmb = (10 * solicitud.getPeso()) + (6.25 * solicitud.getTalla()) - (5 * solicitud.getEdad()) - 161;
			formula = "Mifflin-St Jeor";
		}

		double factorActividad = getFactorActividad(solicitud.getNivelActividad());
		double get = Math.round(tmb * factorActividad * 100.0) / 100.0;
		tmb = Math.round(tmb * 100.0) / 100.0;

		double imc = calcularImcDouble(solicitud.getPeso(), solicitud.getTalla());
		String clasificacion = clasificarImc(imc);
		List<String> alertas = generarAlertas(solicitud, imc);

		resultado.setTmb(tmb);
		resultado.setGet(get);
		resultado.setImc(imc);
		resultado.setClasificacionImc(clasificacion);
		resultado.setFormulaUsada(formula);
		resultado.setModoEvaluacion(solicitud.getModo().name());
		resultado.setAlertas(alertas);

		return resultado;
	}

	/**
	 * OP-2: Calcula solo el IMC y su clasificación
	 */
	public ResultadoMetabolicoDTO calcularImc(Double peso, Double talla) {
		if (peso == null || talla == null || peso <= 0 || talla <= 0) {
			throw new IllegalArgumentException("Peso y talla deben ser valores positivos");
		}
		ResultadoMetabolicoDTO resultado = new ResultadoMetabolicoDTO();
		double imc = calcularImcDouble(peso, talla);
		resultado.setImc(imc);
		resultado.setClasificacionImc(clasificarImc(imc));
		resultado.setAlertas(new ArrayList<>());
		return resultado;
	}

	/**
	 * OP-3: Compara las 3 fórmulas (Harris-Benedict, Mifflin-St Jeor, Katch-McArdle
	 * si aplica)
	 */
	public List<ResultadoMetabolicoDTO> compararFormulas(SolicitudEvaluacionDTO solicitud) {
		validarDatosBasicos(solicitud);
		List<ResultadoMetabolicoDTO> comparacion = new ArrayList<>();

		// Harris-Benedict
		double tmbHB;
		if (solicitud.getSexo() == SexoEnum.MASCULINO) {
			tmbHB = 88.362 + (13.397 * solicitud.getPeso()) + (4.799 * solicitud.getTalla())
					- (5.677 * solicitud.getEdad());
		} else {
			tmbHB = 447.593 + (9.247 * solicitud.getPeso()) + (3.098 * solicitud.getTalla())
					- (4.330 * solicitud.getEdad());
		}
		ResultadoMetabolicoDTO hb = new ResultadoMetabolicoDTO();
		hb.setTmb(Math.round(tmbHB * 100.0) / 100.0);
		hb.setFormulaUsada("Harris-Benedict");
		comparacion.add(hb);

		// Mifflin-St Jeor
		double tmbMiff;
		if (solicitud.getSexo() == SexoEnum.MASCULINO) {
			tmbMiff = (10 * solicitud.getPeso()) + (6.25 * solicitud.getTalla()) - (5 * solicitud.getEdad()) + 5;
		} else {
			tmbMiff = (10 * solicitud.getPeso()) + (6.25 * solicitud.getTalla()) - (5 * solicitud.getEdad()) - 161;
		}
		ResultadoMetabolicoDTO miff = new ResultadoMetabolicoDTO();
		miff.setTmb(Math.round(tmbMiff * 100.0) / 100.0);
		miff.setFormulaUsada("Mifflin-St Jeor");
		comparacion.add(miff);

		// Katch-McArdle (solo si hay masa magra)
		if (solicitud.getMasaMagra() != null) {
			double tmbKM = 370 + (21.6 * solicitud.getMasaMagra());
			ResultadoMetabolicoDTO km = new ResultadoMetabolicoDTO();
			km.setTmb(Math.round(tmbKM * 100.0) / 100.0);
			km.setFormulaUsada("Katch-McArdle");
			comparacion.add(km);
		}

		return comparacion;
	}

	/**
	 * OP-4: Genera alertas clínicas basadas en parámetros bioquímicos y
	 * antropométricos
	 */
	public List<String> generarAlertasClinicas(SolicitudEvaluacionDTO solicitud) {
		double imc = calcularImcDouble(solicitud.getPeso(), solicitud.getTalla());
		return generarAlertas(solicitud, imc);
	}

	// ─── Métodos privados de apoyo ─────────────────────────────────────────────

	private double calcularImcDouble(Double peso, Double talla) {
		double tallaMt = talla / 100.0;
		double imc = peso / (tallaMt * tallaMt);
		return Math.round(imc * 100.0) / 100.0;
	}

	private String clasificarImc(double imc) {
		if (imc < 18.5)
			return "Bajo peso";
		else if (imc < 25.0)
			return "Peso normal";
		else if (imc < 30.0)
			return "Sobrepeso";
		else if (imc < 35.0)
			return "Obesidad Grado I";
		else if (imc < 40.0)
			return "Obesidad Grado II";
		else
			return "Obesidad Grado III (Mórbida)";
	}

	private double getFactorActividad(NivelActividadEnum nivel) {
		if (nivel == null)
			return 1.2;
		return switch (nivel) {
		case SEDENTARIO -> 1.2;
		case LIGERO -> 1.375;
		case MODERADO -> 1.55;
		case INTENSO -> 1.725;
		case MUY_INTENSO -> 1.9;
		};
	}

	private List<String> generarAlertas(SolicitudEvaluacionDTO solicitud, double imc) {
		List<String> alertas = new ArrayList<>();

		if (imc < 18.5)
			alertas.add("ALERTA: IMC bajo — riesgo de desnutrición");
		else if (imc >= 30.0)
			alertas.add("ALERTA: Obesidad detectada (IMC " + imc + ")");
		else if (imc >= 25.0)
			alertas.add("AVISO: Sobrepeso detectado (IMC " + imc + ")");

		if (solicitud.getGlucosa() != null) {
			if (solicitud.getGlucosa() > 126)
				alertas.add("CRÍTICO: Glucosa en ayunas > 126 mg/dL — posible diabetes");
			else if (solicitud.getGlucosa() > 100)
				alertas.add("AVISO: Glucosa en ayunas elevada — prediabetes");
		}
		if (solicitud.getColesterolTotal() != null && solicitud.getColesterolTotal() > 200) {
			alertas.add("AVISO: Colesterol total elevado > 200 mg/dL");
		}
		if (solicitud.getTrigliceridos() != null && solicitud.getTrigliceridos() > 150) {
			alertas.add("AVISO: Triglicéridos elevados > 150 mg/dL");
		}
		if (solicitud.getPerimetroCintura() != null) {
			boolean riesgo = (solicitud.getSexo() == SexoEnum.MASCULINO && solicitud.getPerimetroCintura() > 102)
					|| (solicitud.getSexo() == SexoEnum.FEMENINO && solicitud.getPerimetroCintura() > 88);
			if (riesgo)
				alertas.add("ALERTA: Perímetro de cintura elevado — riesgo cardiovascular aumentado");
		}
		return alertas;
	}

	private void validarDatosBasicos(SolicitudEvaluacionDTO s) {
		if (s.getPeso() == null || s.getPeso() <= 0)
			throw new IllegalArgumentException("Peso inválido");
		if (s.getTalla() == null || s.getTalla() <= 0)
			throw new IllegalArgumentException("Talla inválida");
		if (s.getEdad() == null || s.getEdad() <= 0)
			throw new IllegalArgumentException("Edad inválida");
		if (s.getSexo() == null)
			throw new IllegalArgumentException("Sexo requerido");
	}
}
