package com.webmasterh256.reliablewebhookengine.models;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "event_logs")
@Getter
@Setter
@NoArgsConstructor
public class EventLog {
  
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  
  @Column(nullable = false, columnDefinition = "TEXT")
  private String payload;
  
  @Column(nullable = false)
  private String targetUrl;
  
  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private EventStatus status = EventStatus.PENDING;
  
  @Column(nullable = false)
  private int retryCount = 0;
  
  @Column(nullable = false, updatable = false)
  private LocalDateTime createdAt = LocalDateTime.now();
  
  private LocalDateTime lastAttemptAt;
  
  public EventLog(String payload, String targetUrl) {
    this.payload = payload;
    this.targetUrl = targetUrl;
  }
}
