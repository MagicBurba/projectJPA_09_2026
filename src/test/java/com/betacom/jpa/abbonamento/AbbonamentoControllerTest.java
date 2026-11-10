package com.betacom.jpa.abbonamento;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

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

import com.betacom.jpa.dto.input.AbbonamentoReq;
import com.betacom.jpa.models.Attivita;
import com.betacom.jpa.models.Socio;
import com.betacom.jpa.repositories.IAbbonamentoRepository;
import com.betacom.jpa.repositories.IAttivitaRepository;
import com.betacom.jpa.repositories.ISocioRepository;

import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class AbbonamentoControllerTest {
	
	@Autowired
	private MockMvc mockMvc;
	
	@Autowired
	private ObjectMapper objectMapper;
	
	@Autowired
	private ISocioRepository socioR;
	
	@Autowired
	private IAttivitaRepository attivitaR;
	
	@Autowired
	private IAbbonamentoRepository abbR;

	private Integer testSocioId;
	private Integer testAttivitaId;
	private Integer testAbbonamentoId;
	
	@BeforeEach
	public void setupH2() {
		abbR.deleteAll();
		
		if (socioR.count() == 0) {
			Socio s = new Socio();
			s.setNome("Mario");
			s.setCognome("Rossi");
			s.setCodiceFiscale("RSSMRA80A01H501U");
			s.setEmail("mario@rossi.it");
			s = socioR.save(s);
			testSocioId = s.getId();
		} else {
			testSocioId = socioR.findAll().get(0).getId();
		}
		
		if (attivitaR.count() == 0) {
			Attivita a = new Attivita();
			a.setDescrizione("TEST ATTIVITA");
			a.setPrezzo(100L);
			a = attivitaR.save(a);
			testAttivitaId = a.getId();
		} else {
			testAttivitaId = attivitaR.findAll().get(0).getId();
		}
	}
	
	@Test
	@Order(1)
	public void createAbbonamentoRest() throws Exception {
		log.debug("createAbbonamentoRest");
		
		AbbonamentoReq req = new AbbonamentoReq();
		req.setDataAbbonamento(LocalDate.now());
		req.setDurataAbbonamento(12);
		req.setSocioID(testSocioId); 
		
		mockMvc.perform(post("/rest/abbonamento/create")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(req))
				).andExpect(status().isOk());
	}
	
	@Test
	@Order(2)
	public void createAbbonamentoErrorRest() throws Exception {
		log.debug("createAbbonamentoErrorRest");
		
		AbbonamentoReq req = new AbbonamentoReq();
		req.setDurataAbbonamento(12);
		
		mockMvc.perform(post("/rest/abbonamento/create")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(req))
				).andExpect(status().isBadRequest()); 
	}
	
	@Test
	@Order(3)
	public void listBySocioRest() throws Exception {
		log.debug("listBySocioRest");
		
		mockMvc.perform(get("/rest/abbonamento/listBySocio")
					.param("socioID", testSocioId.toString())
				)
				.andExpect(status().isOk());
	}
	
	@Test
	@Order(4)
	public void updateAbbonamentoRest() throws Exception {
		log.debug("updateAbbonamentoRest");
		
		// Step A: Crea
		AbbonamentoReq reqCreate = new AbbonamentoReq();
		reqCreate.setDataAbbonamento(LocalDate.now());
		reqCreate.setDurataAbbonamento(6);
		reqCreate.setSocioID(testSocioId);
		mockMvc.perform(post("/rest/abbonamento/create")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(reqCreate))
				).andExpect(status().isOk());
				
		testAbbonamentoId = abbR.findAll().get(0).getId();
		
		AbbonamentoReq reqUpdate = new AbbonamentoReq();
		reqUpdate.setId(testAbbonamentoId); 
		reqUpdate.setSocioID(testSocioId); 
		reqUpdate.setDurataAbbonamento(24);
		
		mockMvc.perform(patch("/rest/abbonamento/update")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(reqUpdate))
				).andExpect(status().isOk());
	}

	@Test
	@Order(5)
	public void createAbbonamentoAttivitaRest() throws Exception {
		log.debug("createAbbonamentoAttivitaRest");
		
		AbbonamentoReq reqCreate = new AbbonamentoReq();
		reqCreate.setDataAbbonamento(LocalDate.now());
		reqCreate.setSocioID(testSocioId);
		mockMvc.perform(post("/rest/abbonamento/create")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(reqCreate))
				).andExpect(status().isOk());
				
		testAbbonamentoId = abbR.findAll().get(0).getId();
		
		AbbonamentoReq req = new AbbonamentoReq();
		req.setId(testAbbonamentoId); 
		req.setAttivitaID(testAttivitaId); 
		
		mockMvc.perform(post("/rest/abbonamento/createAbbonamentoAttivita")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(req))
				).andExpect(status().isOk());
	}

	@Test
	@Order(6)
	public void deleteAbbonamentoAttivitaRest() throws Exception {
		log.debug("deleteAbbonamentoAttivitaRest");
		
		AbbonamentoReq reqCreate = new AbbonamentoReq();
		reqCreate.setDataAbbonamento(LocalDate.now());
		reqCreate.setSocioID(testSocioId);
		mockMvc.perform(post("/rest/abbonamento/create")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(reqCreate))
				).andExpect(status().isOk());
				
		testAbbonamentoId = abbR.findAll().get(0).getId();
		
		AbbonamentoReq reqAtt = new AbbonamentoReq();
		reqAtt.setId(testAbbonamentoId); 
		reqAtt.setAttivitaID(testAttivitaId); 
		mockMvc.perform(post("/rest/abbonamento/createAbbonamentoAttivita")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(reqAtt))
				).andExpect(status().isOk());
		
		mockMvc.perform(delete("/rest/abbonamento/deleteAbbonamentoAttivita/{abboID}/{attivitaID}", 
				testAbbonamentoId, testAttivitaId))
			.andExpect(status().isOk());
	}
	
	@Test
	@Order(7)
	public void deleteRest() throws Exception {
		log.debug("deleteRest");
		
		AbbonamentoReq reqCreate = new AbbonamentoReq();
		reqCreate.setDataAbbonamento(LocalDate.now());
		reqCreate.setSocioID(testSocioId);
		mockMvc.perform(post("/rest/abbonamento/create")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(reqCreate))
				).andExpect(status().isOk());
				
		testAbbonamentoId = abbR.findAll().get(0).getId();
		
		mockMvc.perform(delete("/rest/abbonamento/delete/{abboID}/{socioID}", 
				testAbbonamentoId, testSocioId))
			.andExpect(status().isOk());
	}
}