package com.betacom.jpa.attivita;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.betacom.jpa.dto.input.AttivitaReq;
import com.betacom.jpa.dto.output.AttivitaDTO;
import com.betacom.jpa.repositories.IAttivitaRepository;
import com.betacom.jpa.services.interfaces.IAttivitaServices;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class AttivitaServiceTest {

	@Autowired
	private IAttivitaServices attS;
	
	@Autowired
	private IAttivitaRepository attivitaR;
	
	@BeforeEach
	public void cleanUp() {
		attivitaR.deleteAll();
	}

	@Order(1)
	@Test
	public void createAttivitaTest() {
		log.debug("Create-list Attivita Service");
		try {
			AttivitaReq req = new AttivitaReq();
			req.setDescrizione("CROSSFIT");
			req.setPrezzo(50L);

			attS.create(req);
			List<AttivitaDTO> lA = attS.list();
			
			AttivitaDTO attCreated = lA.stream()
					.filter(a -> "CROSSFIT".equals(a.getDescrizione()))
					.findFirst()
					.orElseThrow(() -> new AssertionError("Attività CROSSFIT non trovata nel database!"));

			Assertions.assertThat(attCreated.getPrezzo()).isEqualTo(50L);

		} catch (Exception e) {
			org.junit.jupiter.api.Assertions.fail("Eccezione imprevista durante il salvataggio dell'attività: " + e.getMessage());
		}
	}

	@Order(2)
	@Test
	public void createAttivitaExistError() {
		log.debug("createAttivitaExistError");
		try {
			// Inseriamo CROSSFIT la prima volta
			AttivitaReq req1 = new AttivitaReq();
			req1.setDescrizione("CROSSFIT");
			req1.setPrezzo(50L);
			attS.create(req1);
			
			AttivitaReq req2 = new AttivitaReq();
			req2.setDescrizione("CROSSFIT");
			req2.setPrezzo(40L);
			
			assertThrows(Exception.class, () -> attS.create(req2), "Mi aspettavo un errore di duplicato ma l'attività è stata salvata!");
		} catch (Exception e) {
			org.junit.jupiter.api.Assertions.fail("Errore imprevisto nella preparazione del test: " + e.getMessage());
		}
	}
	
	@Order(3)
	@Test
	public void updateAttivitaNotFoundError() {
		log.debug("updateAttivitaNotFoundError");
		
		AttivitaReq req = new AttivitaReq();
		req.setId(9999); 
		req.setDescrizione("NUOVA DESCRIZIONE");
		
		assertThrows(Exception.class, () -> attS.update(req));
	}
	
	@Order(4)
	@Test
	public void deleteAttivitaNotFoundError() {
		log.debug("deleteAttivitaNotFoundError");
		
		assertThrows(Exception.class, () -> attS.delete(9999));
	}
}