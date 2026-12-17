package com.devsu.hackerearth.backend.account.gateway;

import java.util.concurrent.CompletableFuture;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.JsonNode;

@Component
public class ClientGatewayImpl  implements ClientGateway{

  private static final Logger log = LoggerFactory.getLogger(ClientGatewayImpl.class);

  private final RestTemplate restTemplate;
  private final String clientServiceUrl;

  public ClientGatewayImpl(RestTemplate restTemplate,
    @Value("${client.service.url:http://localhost:8001}") String clientServiceUrl){

    this.restTemplate = restTemplate;
    this.clientServiceUrl = clientServiceUrl;
    }

    @Async
    @Override
    public CompletableFuture<String> getClientName(Long clientId){
      try{
        JsonNode client = restTemplate.getForObject(clientServiceUrl + "/api/clients/{id}", JsonNode.class, clientId);
        if(client != null && client.hasNonNull("name")){
          return CompletableFuture.completedFuture(client.get("name").asText());
        }
      } catch(RestClientException ex){
        log.warn("Client service unavailable for client {}: {}", clientId, ex.getMessage());
      }
      return CompletableFuture.completedFuture("Cliente" + clientId);
    }


}
