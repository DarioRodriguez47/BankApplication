package com.devsu.hackerearth.backend.account.gateway;

import java.util.concurrent.CompletableFuture;

public interface ClientGateway{

  CompletableFuture<String> getClientName(Long clientId);
}
