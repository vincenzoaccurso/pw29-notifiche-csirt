package it.pw29.notifiche.audit;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditRepository extends JpaRepository<VoceAudit, Long> {

    List<VoceAudit> findByIncidenteIdOrderById(Long incidenteId);
}
