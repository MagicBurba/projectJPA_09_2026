package com.betacom.jpa.certificato;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.betacom.jpa.dto.input.CertificatoReq;
import com.betacom.jpa.models.Certificato;
import com.betacom.jpa.models.Socio;
import com.betacom.jpa.repositories.ISocioRepository;
import com.betacom.jpa.services.interfaces.ICertificatoServices;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class CertificatoServiceTest {

	@Autowired
	private ICertificatoServices certS;

	@Autowired
	private ISocioRepository socioR;
	
	private Integer getTestSocioId() {
		if (socioR.count() > 0) {
			return socioR.findAll().get(0).getId();
		}
		Socio s = new Socio();
		s.setNome("Anna");
		s.setCognome("Neri");
		s.setCodiceFiscale("NRANNA80A01H501U");
		s.setEmail("anna@neri.it");
		return socioR.save(s).getId();
	}

	@Order(1)
	@Test
	public void updateCertificatoNuovoTest() {
		log.debug("updateCertificatoNuovoTest");
		try {
			CertificatoReq req = new CertificatoReq();
			req.setDataCerticifato(LocalDate.now());
			req.setSocioID(getTestSocioId());

			certS.updateCertificato(req);

			Socio socUpdated = socioR.findById(getTestSocioId()).orElseThrow();
			Certificato cert = socUpdated.getCertificato();

			Assertions.assertThat(cert).isNotNull();
			Assertions.assertThat(cert.getTipo()).isFalse(); 

		} catch (Exception e) {
			new AssertionError("Errore nella creazione del nuovo certificato: " + e.getMessage());
		}
	}

	@Order(2)
	@Test
	public void updateCertificatoEsistenteTest() {
		log.debug("updateCertificatoEsistenteTest");
		try {
			CertificatoReq reqUpdate = new CertificatoReq();
			reqUpdate.setDataCerticifato(LocalDate.now());
			reqUpdate.setSocioID(getTestSocioId());
			reqUpdate.setTipo(true); 
			
			certS.updateCertificato(reqUpdate);

			Socio socUpdated = socioR.findById(getTestSocioId()).orElseThrow();
			Certificato cert = socUpdated.getCertificato();

			Assertions.assertThat(cert).isNotNull();
			Assertions.assertThat(cert.getTipo()).isTrue();
			Assertions.assertThat(cert.getDataCerticifato()).isEqualTo(LocalDate.now());

		} catch (Exception e) {
			new AssertionError("Errore durante l'aggiornamento del certificato esistente: " + e.getMessage());
		}
	}

	@Order(3)
	@Test
	public void updateCertificatoSocioNonTrovatoError() {
		log.debug("updateCertificatoSocioNonTrovatoError");

		CertificatoReq req = new CertificatoReq();
		req.setDataCerticifato(LocalDate.now());
		req.setSocioID(9999); 

		assertThrows(Exception.class, () -> certS.updateCertificato(req));
	}
}