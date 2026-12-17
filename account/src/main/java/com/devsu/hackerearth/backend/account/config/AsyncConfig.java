package com.devsu.hackerearth.backend.account.config;

import java.time.Duration;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.web.client.RestTemplate;


@Configuration
@EnableAsync
public class AsyncConfig {

  @Bean
  public RestTemplate restTemplate(RestTemplateBuilder builder){
    return builder.setConnectTimeout(Duration.ofSeconds(2))
    .setReadTimeout(Duration.ofSeconds(3)).build();

  }

}
