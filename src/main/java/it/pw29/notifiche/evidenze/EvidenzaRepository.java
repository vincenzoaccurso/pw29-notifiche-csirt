package it.pw29.notifiche.evidenze;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EvidenzaRepository extends JpaRepository<Evidenza, Long> {

    List<Evidenza> findByIncidenteIdOrderByNumero(Long incidenteId);
}
