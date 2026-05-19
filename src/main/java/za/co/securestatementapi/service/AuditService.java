package za.co.securestatementapi.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import za.co.securestatementapi.entity.AuditLog;
import za.co.securestatementapi.repository.AuditLogRepository;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository repository;

    public void log(String customerId, String action, UUID statementId) {
        log.info("audit customer [{}] :  action : {}",customerId,action);

        AuditLog log = AuditLog.builder()
                .customerId(customerId)
                .action(action)
                .statementId(statementId)
                .timestamp(LocalDateTime.now())
                .build();

        repository.save(log);
    }
}