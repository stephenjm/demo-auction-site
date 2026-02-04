package com.auction.repository.postgres;

import com.auction.model.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditRepository extends JpaRepository<AuditLog, Long> {
    
    List<AuditLog> findByEntityId(String entityId);
    
    List<AuditLog> findByUserId(String userId);
    
    Page<AuditLog> findByEntityIdOrderByTimestampDesc(String entityId, Pageable pageable);
    
    List<AuditLog> findByTimestampBetween(LocalDateTime startTime, LocalDateTime endTime);
}
