package com.project.metabologic.dto;

import java.util.List;

public class ValidacionAlergiaDTO {
	private Long usuarioId;
	private String alimentoNombre;
	private List<String> alergenosAlimento;
	private List<String> alergiasUsuario;
	private boolean esSeguro;
	private List<String> conflictos;
	private String mensaje;

	public ValidacionAlergiaDTO() {
	}

	public Long getUsuarioId() {
		return usuarioId;
	}

	public void setUsuarioId(Long usuarioId) {
		this.usuarioId = usuarioId;
	}

	public String getAlimentoNombre() {
		return alimentoNombre;
	}

	public void setAlimentoNombre(String alimentoNombre) {
		this.alimentoNombre = alimentoNombre;
	}

	public List<String> getAlergenosAlimento() {
		return alergenosAlimento;
	}

	public void setAlergenosAlimento(List<String> alergenosAlimento) {
		this.alergenosAlimento = alergenosAlimento;
	}

	public List<String> getAlergiasUsuario() {
		return alergiasUsuario;
	}

	public void setAlergiasUsuario(List<String> alergiasUsuario) {
		this.alergiasUsuario = alergiasUsuario;
	}

	public boolean isEsSeguro() {
		return esSeguro;
	}

	public void setEsSeguro(boolean esSeguro) {
		this.esSeguro = esSeguro;
	}

	public List<String> getConflictos() {
		return conflictos;
	}

	public void setConflictos(List<String> conflictos) {
		this.conflictos = conflictos;
	}

	public String getMensaje() {
		return mensaje;
	}

	public void setMensaje(String mensaje) {
		this.mensaje = mensaje;
	}
}
