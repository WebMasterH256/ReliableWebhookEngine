package com.webmasterh256.reliablewebhookengine.controllers;

import com.webmasterh256.reliablewebhookengine.models.EventLog;
import com.webmasterh256.reliablewebhookengine.repositories.EventLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/events")
@RequiredArgsConstructor
public class EventLogController {
  private final EventLogRepository repository;
  
  @PostMapping
  public EventLog save(@RequestBody EventLog eventLog) {
    return repository.save(eventLog);
  }
  
  @GetMapping
  public EventLog findById(@RequestParam long id) {
    return repository.findById(id).orElse(null);
  }
}
