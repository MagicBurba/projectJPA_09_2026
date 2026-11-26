package com.betacom.jpa.dto.input;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor


public class PersoneReq {

	@NotNull(groups = {ValidationGroup.Update.class, ValidationGroup.Attivita.class} , message = "persona-no-id" )
	private Integer id;
	
	@NotNull(groups = ValidationGroup.Create.class , message = "nome-no-data" )	
	private String nome;
	
	@NotNull(groups = ValidationGroup.Create.class , message = "cognome-no-data" )	
	private String cognome;
	
	@NotNull(groups = ValidationGroup.Create.class , message = "email-no-data" )	
	private String email;
	private String colore;
	

}
