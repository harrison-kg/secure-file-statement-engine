package za.co.securestatementapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import za.co.securestatementapi.entity.AuditLog;

import java.util.UUID;

public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {
}