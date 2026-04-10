package com.webmasterh256.reliablewebhookengine.services;

import com.webmasterh256.reliablewebhookengine.models.*;
import com.webmasterh256.reliablewebhookengine.repositories.EventLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EventLogService {
  
  private final EventLogRepository repository;
  
  public EventLog register(String payload, String targetUrl) {
    return repository.save(new EventLog(payload, targetUrl));
  }
  
  public List<EventLog> findPending() {
    return repository.findByStatusAndRetryCountLessThan(EventStatus.PENDING, 3);
  }
  
  public List<EventLog> findAll() {
    return repository.findAll();
  }
  
  public EventLog save(EventLog event) {
    return repository.save(event);
  }
}
