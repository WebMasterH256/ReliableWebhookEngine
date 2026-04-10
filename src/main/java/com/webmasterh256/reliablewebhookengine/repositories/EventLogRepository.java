package com.webmasterh256.reliablewebhookengine.repositories;

import com.webmasterh256.reliablewebhookengine.models.*;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface EventLogRepository extends JpaRepository<EventLog,Long> {
  
  List<EventLog> findByStatus(EventStatus status);
  
  List<EventLog> findByStatusAndRetryCountLessThan(EventStatus status, int maxRetries);
  
}
