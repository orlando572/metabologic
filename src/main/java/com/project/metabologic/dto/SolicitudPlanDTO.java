package com.project.metabologic.dto;

import com.project.metabologic.enums.ObjetivoEnum;
import java.util.List;

public class SolicitudPlanDTO {
	private Long usuarioId;
	private ObjetivoEnum objetivo;
	private Double caloriasBase;
	private List<String> alergias;
	private List<String> blacklist;
	private List<String> whitelist;
	private List<String> patologias;

	public SolicitudPlanDTO() {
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

	public Double getCaloriasBase() {
		return caloriasBase;
	}

	public void setCaloriasBase(Double caloriasBase) {
		this.caloriasBase = caloriasBase;
	}

	public List<String> getAlergias() {
		return alergias;
	}

	public void setAlergias(List<String> alergias) {
		this.alergias = alergias;
	}

	public List<String> getBlacklist() {
		return blacklist;
	}

	public void setBlacklist(List<String> blacklist) {
		this.blacklist = blacklist;
	}

	public List<String> getWhitelist() {
		return whitelist;
	}

	public void setWhitelist(List<String> whitelist) {
		this.whitelist = whitelist;
	}

	public List<String> getPatologias() {
		return patologias;
	}

	public void setPatologias(List<String> patologias) {
		this.patologias = patologias;
	}
}
