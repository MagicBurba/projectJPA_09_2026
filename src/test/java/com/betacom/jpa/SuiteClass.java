package com.betacom.jpa;

import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

import com.betacom.jpa.abbonamento.AbbonamentoControllerTest;
import com.betacom.jpa.abbonamento.AbbonamentoServiceTest;
import com.betacom.jpa.attivita.AttivitaControllerTest;
import com.betacom.jpa.attivita.AttivitaServiceTest;
import com.betacom.jpa.certificato.CertificatoControllerTest;
import com.betacom.jpa.certificato.CertificatoServiceTest;
import com.betacom.jpa.socio.SocioControllerTest;
import com.betacom.jpa.socio.SocioServiceTest;

@Suite
@SelectClasses({
	SocioServiceTest.class,
	SocioControllerTest.class,
	AttivitaServiceTest.class,
	AttivitaControllerTest.class,
	AbbonamentoServiceTest.class,
	AbbonamentoControllerTest.class,
	CertificatoControllerTest.class,
    CertificatoServiceTest.class
})

public class SuiteClass {

}
