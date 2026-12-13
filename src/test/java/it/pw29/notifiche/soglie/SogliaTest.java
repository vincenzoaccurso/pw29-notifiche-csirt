package it.pw29.notifiche.soglie;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * I due scenari di soglia richiesti dalla traccia, sulla regola R3 (videosorveglianza, S1):
 * un evento appena sopra la soglia attiva la notifica, uno appena sotto no.
 */
@SpringBootTest
class SogliaTest {

    @Autowired
    private ValutazioneService valutazione;

    private ValutazioneService.Esito valuta(Ente.TipoSoggetto tipo, String servizio, Map<String, Integer> misure) {
        Map<String, BigDecimal> m = new java.util.HashMap<>();
        misure.forEach((k, v) -> m.put(k, BigDecimal.valueOf(v)));
        return valutazione.valuta(tipo, servizio, m);
    }

    @Test
    void fermoDi31MinutiAttivaLaNotifica() {
        var esito = valuta(Ente.TipoSoggetto.IMPORTANTE, "S1", Map.of("fermo_min", 31));
        assertTrue(esito.significativo());
        assertEquals("R3", esito.regoleAttivate().getFirst().regola());
        assertEquals("IS-3", esito.regoleAttivate().getFirst().fattispecie());
    }

    @Test
    void fermoDi30MinutiNonAttivaLaNotifica() {
        var esito = valuta(Ente.TipoSoggetto.IMPORTANTE, "S1", Map.of("fermo_min", 30));
        assertFalse(esito.significativo());
    }

    @Test
    void laSogliaDiS1NonValePerS3() {
        var esito = valuta(Ente.TipoSoggetto.IMPORTANTE, "S3", Map.of("fermo_min", 31, "in_fascia_servizio", 1));
        assertFalse(esito.significativo());
    }

    @Test
    void guastoParzialeRichiedeEntrambeLeCondizioni() {
        assertFalse(valuta(Ente.TipoSoggetto.IMPORTANTE, "S1",
                Map.of("telecamere_off_pct", 30, "durata_min", 60)).significativo());
        assertTrue(valuta(Ente.TipoSoggetto.IMPORTANTE, "S1",
                Map.of("telecamere_off_pct", 30, "durata_min", 121)).significativo());
    }

    @Test
    void is4ValeSoloPerISoggettiEssenziali() {
        assertFalse(valuta(Ente.TipoSoggetto.IMPORTANTE, "S2", Map.of("accesso_non_autorizzato", 1)).significativo());
        assertTrue(valuta(Ente.TipoSoggetto.ESSENZIALE, "S2", Map.of("accesso_non_autorizzato", 1)).significativo());
    }
}
