package com.portfolio.integration.partner;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;

@WebService(targetNamespace = "https://portfolio.local/legacy-partner/v1", name = "LegacyPartnerPort")
public interface LegacyPartnerPort {
    @WebMethod(operationName = "DispatchOrder")
    @WebResult(name = "partnerReference")
    String dispatchOrder(@WebParam(name = "canonicalOrderJson") String canonicalOrderJson);
}
