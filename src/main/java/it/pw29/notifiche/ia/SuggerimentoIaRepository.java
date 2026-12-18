package it.pw29.notifiche.ia;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SuggerimentoIaRepository extends JpaRepository<SuggerimentoIa, Long> {

    List<SuggerimentoIa> findByIncidenteIdOrderById(Long incidenteId);
}
