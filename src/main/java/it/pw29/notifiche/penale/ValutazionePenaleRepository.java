package it.pw29.notifiche.penale;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ValutazionePenaleRepository extends JpaRepository<ValutazionePenale, Long> {

    List<ValutazionePenale> findByIncidenteIdOrderByNumero(Long incidenteId);
}
