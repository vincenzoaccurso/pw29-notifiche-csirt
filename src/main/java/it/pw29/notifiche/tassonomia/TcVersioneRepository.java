package it.pw29.notifiche.tassonomia;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface TcVersioneRepository extends JpaRepository<TcVersione, Long> {

    Optional<TcVersione> findByAttivaTrue();

    Optional<TcVersione> findByCodice(String codice);

    /**
     * Query di conteggio richiesta dalla traccia: quante macrocategorie, predicati,
     * sotto-predicati e valori sono caricati per una versione.
     */
    @Query("""
            select new it.pw29.notifiche.tassonomia.ConteggioTassonomia(
                v.codice,
                (select count(m) from TcMacrocategoria m where m.versione = v),
                (select count(p) from TcPredicato p where p.macrocategoria.versione = v),
                (select count(s) from TcSottoPredicato s where s.predicato.macrocategoria.versione = v),
                (select count(x) from TcValore x where x.versione = v))
            from TcVersione v where v.codice = :codice
            """)
    Optional<ConteggioTassonomia> conteggio(String codice);
}
