package com.project.metabologic.dto;

import com.project.metabologic.enums.ObjetivoEnum;
import com.project.metabologic.model.DistribucionMacros;
import java.time.LocalDate;
import java.util.List;

public class PlanNutricionalDTO {
	private Long id;
	private Long usuarioId;
	private ObjetivoEnum objetivo;
	private Double tmb;
	private Double get;
	private Double caloriasObjetivo;
	private DistribucionMacros distribMacros;
	private String estado;
	private LocalDate fechaGeneracion;
	private List<String> restriccionesAplicadas;
	private List<String> advertencias;

	public PlanNutricionalDTO() {
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getUsuarioId() {
		return usuarioId;
	}

	public void setUsuarioId(Long usuarioId) {
		this.usuarioId = usuarioId;
	}

	public ObjetivoEnum getObjetivo() {
		return objetivo;
	}

	public void setObjetivo(ObjetivoEnum objetivo) {
		this.objetivo = objetivo;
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

	public Double getCaloriasObjetivo() {
		return caloriasObjetivo;
	}

	public void setCaloriasObjetivo(Double caloriasObjetivo) {
		this.caloriasObjetivo = caloriasObjetivo;
	}

	public DistribucionMacros getDistribMacros() {
		return distribMacros;
	}

	public void setDistribMacros(DistribucionMacros distribMacros) {
		this.distribMacros = distribMacros;
	}

	public String getEstado() {
		return estado;
	}

	public void setEstado(String estado) {
		this.estado = estado;
	}

	public LocalDate getFechaGeneracion() {
		return fechaGeneracion;
	}

	public void setFechaGeneracion(LocalDate fechaGeneracion) {
		this.fechaGeneracion = fechaGeneracion;
	}

	public List<String> getRestriccionesAplicadas() {
		return restriccionesAplicadas;
	}

	public void setRestriccionesAplicadas(List<String> restriccionesAplicadas) {
		this.restriccionesAplicadas = restriccionesAplicadas;
	}

	public List<String> getAdvertencias() {
		return advertencias;
	}

	public void setAdvertencias(List<String> advertencias) {
		this.advertencias = advertencias;
	}
}
