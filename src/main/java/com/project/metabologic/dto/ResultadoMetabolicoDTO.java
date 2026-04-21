package com.project.metabologic.dto;

import java.util.List;

public class ResultadoMetabolicoDTO {
	private Double tmb;
	private Double get;
	private Double imc;
	private String clasificacionImc;
	private String formulaUsada;
	private String modoEvaluacion;
	private List<String> alertas;

	public ResultadoMetabolicoDTO() {
	}

	public Double getTmb() {
		return tmb;
	}

	public void setTmb(Double tmb) {
		this.tmb = tmb;
	}

	public Double getGet() {
		return get;
	}

	public void setGet(Double get) {
		this.get = get;
	}

	public Double getImc() {
		return imc;
	}

	public void setImc(Double imc) {
		this.imc = imc;
	}

	public String getClasificacionImc() {
		return clasificacionImc;
	}

	public void setClasificacionImc(String clasificacionImc) {
		this.clasificacionImc = clasificacionImc;
	}

	public String getFormulaUsada() {
		return formulaUsada;
	}

	public void setFormulaUsada(String formulaUsada) {
		this.formulaUsada = formulaUsada;
	}

	public String getModoEvaluacion() {
		return modoEvaluacion;
	}

	public void setModoEvaluacion(String modoEvaluacion) {
		this.modoEvaluacion = modoEvaluacion;
	}

	public List<String> getAlertas() {
		return alertas;
	}

	public void setAlertas(List<String> alertas) {
		this.alertas = alertas;
	}
}
