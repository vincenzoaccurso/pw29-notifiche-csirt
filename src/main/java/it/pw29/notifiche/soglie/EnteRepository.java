package it.pw29.notifiche.soglie;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EnteRepository extends JpaRepository<Ente, Long> {

    Optional<Ente> findByNome(String nome);
}
