package com.webmasterh256.reliablewebhookengine.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {
  
  @Bean
  public RestClient restClient() {
    return RestClient.builder()
        .requestInterceptor((request, body, execution) -> {
          request.getHeaders().set("X-Source", "reliable-webhook-engine");
          return execution.execute(request, body);
        })
        .build();
  }
  
}
