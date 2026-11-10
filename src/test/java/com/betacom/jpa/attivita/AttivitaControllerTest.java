package com.betacom.jpa.attivita;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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

import com.betacom.jpa.dto.input.AttivitaReq;
import com.betacom.jpa.models.Attivita;
import com.betacom.jpa.repositories.IAttivitaRepository;

import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class AttivitaControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private IAttivitaRepository attivitaR;

	private Integer testAttivitaId;

	@BeforeEach
	public void setupH2() {
		
		if (attivitaR.count() == 0) {
			Attivita a = new Attivita();
			a.setDescrizione("YOGA PRE-TEST");
			a.setPrezzo(20L);
			a = attivitaR.save(a);
			testAttivitaId = a.getId();
		} else {
			testAttivitaId = attivitaR.findAll().get(0).getId();
		}
	}

	@Test
	@Order(1)
	public void createAttivitaRest() throws Exception {
		log.debug("createAttivitaRest");

		AttivitaReq req = new AttivitaReq();
		req.setDescrizione("PILATES");
		req.setPrezzo(35L);

		mockMvc.perform(post("/rest/attivita/create")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(req)))
				.andExpect(status().isOk());
	}

	@Test
	@Order(2)
	public void createAttivitaErrorRest() throws Exception {
		log.debug("createAttivitaErrorRest");

		AttivitaReq req = new AttivitaReq();
		req.setPrezzo(30L);

		mockMvc.perform(post("/rest/attivita/create")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(req)))
				.andExpect(status().isBadRequest());
	}

	@Test
	@Order(3)
	public void updateAttivitaRest() throws Exception {
		log.debug("updateAttivitaRest");

		AttivitaReq req = new AttivitaReq();
		req.setId(testAttivitaId); 
		req.setDescrizione("YOGA POST-TEST");
		req.setPrezzo(25L);

		mockMvc.perform(patch("/rest/attivita/update")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(req)))
				.andExpect(status().isOk());
	}

	@Test
	@Order(4)
	public void updateAttivitaErrorRest() throws Exception {
		log.debug("updateAttivitaErrorRest");

		AttivitaReq req = new AttivitaReq();
		req.setDescrizione("ZUMBA");

		mockMvc.perform(patch("/rest/attivita/update")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(req)))
				.andExpect(status().isBadRequest());
	}

	@Test
	@Order(5)
	public void listRest() throws Exception {
		log.debug("listRest");

		mockMvc.perform(get("/rest/attivita/list"))
				.andExpect(status().isOk());
	}

	@Test
	@Order(6)
	public void deleteRest() throws Exception {
		log.debug("deleteRest");

		mockMvc.perform(delete("/rest/attivita/delete/{attivitaID}", testAttivitaId))
				.andExpect(status().isOk());
	}
}