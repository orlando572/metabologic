package com.project.metabologic.model;

import com.project.metabologic.enums.ModoEvaluacionEnum;
import java.time.LocalDate;

public class EvaluacionAntropometrica {
	private Long id;
	private Long usuarioId;
	private ModoEvaluacionEnum modo;
	private Double peso; // kg
	private Double talla; // cm
	private LocalDate fechaRegistro;

	// Campos avanzados (opcionales)
	private Double porcentajeGrasaCorporal;
	private Double masaMagra; // kg
	private Double masaGrasa; // kg
	private Double perimetroCintura; // cm
	private Double perimetroCadera; // cm
	private Double glucosa; // mg/dL
	private Double colesterolTotal;
	private Double trigliceridos;

	public EvaluacionAntropometrica() {
	}

	// Getters y setters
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

	public ModoEvaluacionEnum getModo() {
		return modo;
	}

	public void setModo(ModoEvaluacionEnum modo) {
		this.modo = modo;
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

	public LocalDate getFechaRegistro() {
		return fechaRegistro;
	}

	public void setFechaRegistro(LocalDate fechaRegistro) {
		this.fechaRegistro = fechaRegistro;
	}

	public Double getPorcentajeGrasaCorporal() {
		return porcentajeGrasaCorporal;
	}

	public void setPorcentajeGrasaCorporal(Double porcentajeGrasaCorporal) {
		this.porcentajeGrasaCorporal = porcentajeGrasaCorporal;
	}

	public Double getMasaMagra() {
		return masaMagra;
	}

	public void setMasaMagra(Double masaMagra) {
		this.masaMagra = masaMagra;
	}

	public Double getMasaGrasa() {
		return masaGrasa;
	}

	public void setMasaGrasa(Double masaGrasa) {
		this.masaGrasa = masaGrasa;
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
