package com.betacom.jpa.mapper;

import java.time.LocalDate;
import java.util.List;

import com.betacom.jpa.dto.output.CertificatoDTO;
import com.betacom.jpa.dto.output.SocioDTO;
import com.betacom.jpa.models.Socio;

public class SocioMap {
	
	public static SocioDTO buildSocioDTO(Socio s) {
		String statoCertificato = "assente";
		
		if (s.getCertificato() != null && s.getCertificato().getDataCertificato() != null) {
			LocalDate dataCert = s.getCertificato().getDataCertificato();
			LocalDate scadenza = dataCert.plusYears(1);
			LocalDate oggi = LocalDate.now();
			
			if (scadenza.isBefore(oggi)) {
				statoCertificato = "scaduto";
			} else {
				statoCertificato = "valido";
			}
		}
		return SocioDTO.builder()
				.id(s.getId())
				.cognome(s.getCognome())
				.nome(s.getNome())
				.codiceFiscale(s.getCodiceFiscale())
				.email(s.getEmail())
				.certificato(s.getCertificato() == null ? null : CertificatoDTO.builder()
						.id(s.getCertificato().getId())
						.dataCertificato(s.getCertificato().getDataCertificato())
						.tipo(s.getCertificato().getTipo() ? "agonistico" : "normale")
						.build())
				.statoCertificato(statoCertificato)
				.abbonamento(AbbonamentoMap.buildAbbonamentoDTO(s.getAbbonamento()))
				.build();
	}
	
	public static List<SocioDTO> buildSocioDTO(List<Socio> lS){
		return lS.stream()
				.map(s -> buildSocioDTO(s))
				.toList();
	}
}
