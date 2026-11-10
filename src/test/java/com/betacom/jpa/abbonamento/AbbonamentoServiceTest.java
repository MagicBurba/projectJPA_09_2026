package com.betacom.jpa.abbonamento;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.List;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.betacom.jpa.dto.input.AbbonamentoReq;
import com.betacom.jpa.dto.output.AbbonamentoDTO;
import com.betacom.jpa.models.Socio;
import com.betacom.jpa.repositories.IAbbonamentoRepository;
import com.betacom.jpa.repositories.ISocioRepository;
import com.betacom.jpa.services.interfaces.IAbbonamentoServices;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class AbbonamentoServiceTest {

	@Autowired
	private IAbbonamentoServices abbS;
	
	@Autowired
	private ISocioRepository socioR;
	
	@Autowired
	private IAbbonamentoRepository abbR;
	
	private Integer testSocioId;
	
	@BeforeEach
	public void setup() {
		abbR.deleteAll();
		if (socioR.count() == 0) {
			Socio s = new Socio();
			s.setNome("Luigi");
			s.setCognome("Bianchi");
			s.setCodiceFiscale("BNCLLG80A01H501U");
			s.setEmail("luigi@bianchi.it");
			s = socioR.save(s);
			testSocioId = s.getId();
		} else {
			testSocioId = socioR.findAll().get(0).getId();
		}
	}
	
	@Order(1)
	@Test
	public void createAbbonamentoTest() {
		log.debug("Create-list Abbonamento Service");
		try {
			AbbonamentoReq req = new AbbonamentoReq();
			req.setDataAbbonamento(LocalDate.now());
			req.setDurataAbbonamento(12);
			req.setSocioID(testSocioId);
			abbS.create(req);
			
			AbbonamentoReq req2 = new AbbonamentoReq();
			req2.setDataAbbonamento(LocalDate.now().plusDays(10));
			req2.setSocioID(testSocioId); 
			abbS.create(req2);
			
			List<AbbonamentoDTO> lA = abbS.listBySocio(testSocioId);
			
			AbbonamentoDTO abbDefault = lA.stream()
					.filter(a -> a.getDurataAbbonamento().equals(6))
					.findFirst()
					.orElseThrow(() -> new AssertionError("L'abbonamento con durata di default (6) non è stato trovato!"));
			
			Assertions.assertThat(abbDefault.getDurataAbbonamento()).isEqualTo(6);
			
		} catch (Exception e) {
			org.junit.jupiter.api.Assertions.fail("Errore durante il salvataggio nel DB: " + e.getMessage());
		}
	}
	
	@Order(2)
	@Test
	public void createAbbonamentoSocioNonTrovatoError() {
		log.debug("createAbbonamentoSocioNonTrovatoError");
		
		AbbonamentoReq req = new AbbonamentoReq();
		req.setDataAbbonamento(LocalDate.now());
		req.setSocioID(9999);
		
		assertThrows(Exception.class, () -> abbS.create(req), "Ci si aspettava un'eccezione socio-ntfnd ma non è stata lanciata!");
	}
	
	@Order(3)
	@Test
	public void createAbbonamentoAttivitaError() {
		log.debug("createAbbonamentoAttivitaError");
		
		AbbonamentoReq req = new AbbonamentoReq();
		req.setId(9999); 
		req.setAttivitaID(1);
		
		assertThrows(Exception.class, () -> abbS.createAbbonamentoAttivita(req));
	}
}