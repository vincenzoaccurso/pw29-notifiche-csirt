package it.pw29.notifiche.tassonomia;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TcValoreRepository extends JpaRepository<TcValore, Long> {

    @EntityGraph(attributePaths = {"predicato", "predicato.macrocategoria", "sottoPredicato"})
    List<TcValore> findByVersioneCodiceOrderById(String versione);

    Optional<TcValore> findByVersioneCodiceAndCodice(String versione, String codice);
    List<TcValore> findByNomeContainingIgnoreCase(String testo);
}
