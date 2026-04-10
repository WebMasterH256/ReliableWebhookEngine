package com.webmasterh256.reliablewebhookengine.workers;

import com.webmasterh256.reliablewebhookengine.models.EventLog;
import com.webmasterh256.reliablewebhookengine.models.EventStatus;
import com.webmasterh256.reliablewebhookengine.services.EventLogService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class EventDispatcherWorker {
  
  private static final int MAX_RETRIES = 3;
  
  private final EventLogService service;
  private final RestClient restClient;
  
  @Scheduled(fixedDelay = 60000)
  public void dispatch() {
    List<EventLog> pending = service.findPending();
    
    for (EventLog event : pending) {
      try {
        restClient.post()
            .uri(event.getTargetUrl())
            .contentType(MediaType.APPLICATION_JSON)
            .body(event.getPayload())
            .retrieve()
            .toBodilessEntity();
        
        event.setStatus(EventStatus.DELIVERED);
        log.info("Evento {} entregue com sucesso.", event.getId());
        
      } catch (Exception e) {
        int attempts = event.getRetryCount() + 1;
        event.setRetryCount(attempts);
        event.setStatus(attempts >= MAX_RETRIES ? EventStatus.DEAD_LETTER : EventStatus.FAILED);
        log.warn("Evento {} falhou. Tentativa {}/{}.", event.getId(), attempts, MAX_RETRIES);
      }
      
      event.setLastAttemptAt(LocalDateTime.now());
      service.save(event);
    }
  }
}
