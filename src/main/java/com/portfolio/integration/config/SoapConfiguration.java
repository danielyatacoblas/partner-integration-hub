package com.portfolio.integration.config;

import com.portfolio.integration.partner.LegacyPartnerPort;
import com.portfolio.integration.partner.LegacyPartnerSimulator;
import jakarta.xml.ws.Endpoint;
import org.apache.cxf.Bus;
import org.apache.cxf.endpoint.Client;
import org.apache.cxf.frontend.ClientProxy;
import org.apache.cxf.jaxws.EndpointImpl;
import org.apache.cxf.jaxws.JaxWsProxyFactoryBean;
import org.apache.cxf.transport.http.HTTPConduit;
import org.apache.cxf.configuration.security.AuthorizationPolicy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SoapConfiguration {
    @Bean
    Endpoint legacyPartnerEndpoint(Bus bus, LegacyPartnerSimulator implementation) {
        var endpoint = new EndpointImpl(bus, implementation);
        endpoint.publish("/legacy-partner");
        return endpoint;
    }

    @Bean
    LegacyPartnerPort legacyPartnerClient(
            @Value("${partners.soap.url}") String address,
            @Value("${partners.soap.username}") String username,
            @Value("${partners.soap.password}") String password) {
        var factory = new JaxWsProxyFactoryBean();
        factory.setServiceClass(LegacyPartnerPort.class);
        factory.setAddress(address);
        var proxy = (LegacyPartnerPort) factory.create();
        Client client = ClientProxy.getClient(proxy);
        var conduit = (HTTPConduit) client.getConduit();
        var auth = new AuthorizationPolicy();
        auth.setUserName(username);
        auth.setPassword(password);
        auth.setAuthorizationType("Basic");
        conduit.setAuthorization(auth);
        conduit.getClient().setConnectionTimeout(2_000);
        conduit.getClient().setReceiveTimeout(3_000);
        return proxy;
    }
}
