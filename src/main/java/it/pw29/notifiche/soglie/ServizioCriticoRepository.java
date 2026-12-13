package it.pw29.notifiche.soglie;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ServizioCriticoRepository extends JpaRepository<ServizioCritico, Long> {

    Optional<ServizioCritico> findByEnteAndCodice(Ente ente, String codice);

    List<ServizioCritico> findByEnteOrderByCodice(Ente ente);
}
