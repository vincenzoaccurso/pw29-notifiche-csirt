package it.pw29.notifiche.soglie;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RegolaSogliaRepository extends JpaRepository<RegolaSoglia, Long> {

    List<RegolaSoglia> findByAttivaTrueOrderByCodice();
}
