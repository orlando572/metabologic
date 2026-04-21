package com.project.metabologic.dto;

import com.project.metabologic.enums.ModoEvaluacionEnum;
import com.project.metabologic.enums.NivelActividadEnum;
import com.project.metabologic.enums.SexoEnum;

public class SolicitudEvaluacionDTO {
	private Long usuarioId;
	private Double peso;
	private Double talla;
	private Integer edad;
	private SexoEnum sexo;
	private NivelActividadEnum nivelActividad;
	private ModoEvaluacionEnum modo;
	// Campos avanzados opcionales
	private Double masaMagra;
	private Double porcentajeGrasaCorporal;
	private Double perimetroCintura;
	private Double perimetroCadera;
	private Double glucosa;
	private Double colesterolTotal;
	private Double trigliceridos;

	public SolicitudEvaluacionDTO() {
	}

	public Long getUsuarioId() {
		return usuarioId;
	}

	public void setUsuarioId(Long usuarioId) {
		this.usuarioId = usuarioId;
	}

	public Double getPeso() {
		return peso;
	}

	public void setPeso(Double peso) {
		this.peso = peso;
	}

	public Double getTalla() {
		return talla;
	}

	public void setTalla(Double talla) {
		this.talla = talla;
	}

	public Integer getEdad() {
		return edad;
	}

	public void setEdad(Integer edad) {
		this.edad = edad;
	}

	public SexoEnum getSexo() {
		return sexo;
	}

	public void setSexo(SexoEnum sexo) {
		this.sexo = sexo;
	}

	public NivelActividadEnum getNivelActividad() {
		return nivelActividad;
	}

	public void setNivelActividad(NivelActividadEnum nivelActividad) {
		this.nivelActividad = nivelActividad;
	}

	public ModoEvaluacionEnum getModo() {
		return modo;
	}

	public void setModo(ModoEvaluacionEnum modo) {
		this.modo = modo;
	}

	public Double getMasaMagra() {
		return masaMagra;
	}

	public void setMasaMagra(Double masaMagra) {
		this.masaMagra = masaMagra;
	}

	public Double getPorcentajeGrasaCorporal() {
		return porcentajeGrasaCorporal;
	}

	public void setPorcentajeGrasaCorporal(Double pct) {
		this.porcentajeGrasaCorporal = pct;
	}

	public Double getPerimetroCintura() {
		return perimetroCintura;
	}

	public void setPerimetroCintura(Double perimetroCintura) {
		this.perimetroCintura = perimetroCintura;
	}

	public Double getPerimetroCadera() {
		return perimetroCadera;
	}

	public void setPerimetroCadera(Double perimetroCadera) {
		this.perimetroCadera = perimetroCadera;
	}

	public Double getGlucosa() {
		return glucosa;
	}

	public void setGlucosa(Double glucosa) {
		this.glucosa = glucosa;
	}

	public Double getColesterolTotal() {
		return colesterolTotal;
	}

	public void setColesterolTotal(Double colesterolTotal) {
		this.colesterolTotal = colesterolTotal;
	}

	public Double getTrigliceridos() {
		return trigliceridos;
	}

	public void setTrigliceridos(Double trigliceridos) {
		this.trigliceridos = trigliceridos;
	}
}
