package com.betacom.jpa.certificato;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.betacom.jpa.dto.input.CertificatoReq;
import com.betacom.jpa.models.Socio;
import com.betacom.jpa.repositories.ICertificatoRepository;
import com.betacom.jpa.repositories.ISocioRepository;

import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class CertificatoControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private ISocioRepository socioR;
	
	@Autowired
	private ICertificatoRepository certR;

	private Integer testSocioId;

	@BeforeEach
	public void setupH2() {
		List<Socio> soci = socioR.findAll();
		for (Socio s : soci) {
			if (s.getCertificato() != null) {
				s.setCertificato(null);
				socioR.save(s);
			}
		}
				certR.deleteAll();
		
		if (socioR.count() == 0) {
			Socio s = new Socio();
			s.setNome("Anna");
			s.setCognome("Neri");
			s.setCodiceFiscale("NRANNA80A01H501U");
			s.setEmail("anna@neri.it");
			s = socioR.save(s);
			testSocioId = s.getId();
		} else {
			testSocioId = socioR.findAll().get(0).getId();
		}
	}

	@Test
	@Order(1)
	public void updateCertificatoRest() throws Exception {
		log.debug("updateCertificatoRest");

		CertificatoReq req = new CertificatoReq();
		req.setDataCertificato(LocalDate.now());
		req.setSocioID(testSocioId);
		req.setTipo(true);
		mockMvc.perform(put("/rest/certificato/update")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(req)))
				.andExpect(status().isOk());
	}

	@Test
	@Order(2)
	public void updateCertificatoErrorRest() throws Exception {
		log.debug("updateCertificatoErrorRest");

		CertificatoReq req = new CertificatoReq();
		req.setSocioID(testSocioId);
		req.setTipo(false);

		mockMvc.perform(put("/rest/certificato/update")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(req)))
				.andExpect(status().isBadRequest()); 
	}
}