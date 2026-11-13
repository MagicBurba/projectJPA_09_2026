package com.betacom.jpa.services.interfaces;

import com.betacom.jpa.dto.input.CertificatoReq;

public interface ICertificatoServices {
	void updateCertificato(CertificatoReq req) throws Exception;
	void deleteCertificato(Integer id) throws Exception;
}
