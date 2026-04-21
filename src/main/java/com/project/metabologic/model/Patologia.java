package com.project.metabologic.model;

import com.project.metabologic.enums.TipoPatologiaEnum;
import java.util.List;

public class Patologia {
	private Long id;
	private String nombre;
	private TipoPatologiaEnum tipo;
	private Double limiteMaxSodio;
	private Double limiteMaxCargaGlucemica;
	private Double limiteMaxGrasaSaturada;
	private List<String> restricciones;

	public Patologia() {
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public TipoPatologiaEnum getTipo() {
		return tipo;
	}

	public void setTipo(TipoPatologiaEnum tipo) {
		this.tipo = tipo;
	}

	public Double getLimiteMaxSodio() {
		return limiteMaxSodio;
	}

	public void setLimiteMaxSodio(Double limiteMaxSodio) {
		this.limiteMaxSodio = limiteMaxSodio;
	}

	public Double getLimiteMaxCargaGlucemica() {
		return limiteMaxCargaGlucemica;
	}

	public void setLimiteMaxCargaGlucemica(Double limiteMaxCargaGlucemica) {
		this.limiteMaxCargaGlucemica = limiteMaxCargaGlucemica;
	}

	public Double getLimiteMaxGrasaSaturada() {
		return limiteMaxGrasaSaturada;
	}

	public void setLimiteMaxGrasaSaturada(Double limiteMaxGrasaSaturada) {
		this.limiteMaxGrasaSaturada = limiteMaxGrasaSaturada;
	}

	public List<String> getRestricciones() {
		return restricciones;
	}

	public void setRestricciones(List<String> restricciones) {
		this.restricciones = restricciones;
	}
}
