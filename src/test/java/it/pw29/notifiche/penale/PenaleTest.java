package it.pw29.notifiche.penale;

import it.pw29.notifiche.incidente.IncidenteService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static it.pw29.notifiche.penale.Indicatore.*;
import static org.junit.jupiter.api.Assertions.*;

/** RF9: dagli indicatori alle ipotesi di reato, e la segnalazione solo dopo una valutazione positiva. */
@SpringBootTest
@Transactional
class PenaleTest {

    @Autowired private IncidenteService incidenti;
    @Autowired private PenaleService penale;

    private Long incidente() {
        return incidenti.apri("S1", "Telecamere cifrate", "Ransomware sui server della videosorveglianza",
                LocalDateTime.of(2026, 12, 10, 9, 0), Map.of("fermo_min", BigDecimal.valueOf(120))).getId();
    }

    @Test
    void sistemaDiInteressePubblicoCambiaLArticolo() {
        assertEquals(List.of("art. 635-bis c.p. (danneggiamento di informazioni, dati e programmi)"),
                Indicatore.ipotesi(List.of(DATI_DANNEGGIATI), false));
        assertEquals(List.of("art. 635-ter c.p. (danneggiamento di dati pubblici o di interesse pubblico)"),
                Indicatore.ipotesi(List.of(DATI_DANNEGGIATI), true));
    }

    @Test
    void ransomwareSullaVideosorveglianza() {
        Long id = incidente();
        var v = penale.valuta(id, List.of(ACCESSO_ABUSIVO, DATI_DANNEGGIATI, MALWARE), true,
                ValutazionePenale.Esito.DA_SEGNALARE, "Server cifrati da terzi dopo un accesso con credenziali rubate");
        assertTrue(v.getIpotesi().contains("615-ter, comma 3"));
        assertTrue(v.getIpotesi().contains("635-ter"));
        assertTrue(v.getIpotesi().contains("635-quater.1"));

        penale.registraSegnalazione(id, LocalDateTime.of(2026, 12, 10, 15, 0),
                "Procura della Repubblica di Mediolano", "PROT-2026-1234", null);
        var q = penale.quadro(id);
        assertEquals(1, q.segnalazioni().size());
        assertEquals(1, q.segnalazioni().getFirst().valutazione());
    }

    @Test
    void senzaValutazionePositivaNonSiRegistraLaSegnalazione() {
        Long id = incidente();
        assertThrows(IllegalStateException.class, () -> penale.registraSegnalazione(id,
                LocalDateTime.of(2026, 12, 10, 15, 0), "Procura", "P-1", null));
        penale.valuta(id, List.of(), false, ValutazionePenale.Esito.NON_RILEVANTE, "Guasto dell'alimentatore");
        assertThrows(IllegalStateException.class, () -> penale.registraSegnalazione(id,
                LocalDateTime.of(2026, 12, 10, 15, 0), "Procura", "P-1", null));
    }

    @Test
    void perSegnalareServeAlmenoUnIndicatoreEUnaMotivazione() {
        Long id = incidente();
        assertThrows(IllegalArgumentException.class,
                () -> penale.valuta(id, List.of(), false, ValutazionePenale.Esito.DA_SEGNALARE, "x"));
        assertThrows(IllegalArgumentException.class,
                () -> penale.valuta(id, List.of(FRODE), false, ValutazionePenale.Esito.DA_SEGNALARE, " "));
    }

    @Test
    void leValutazioniSiAggiungonoNelloStorico() {
        Long id = incidente();
        penale.valuta(id, List.of(), false, ValutazionePenale.Esito.DA_APPROFONDIRE, "In attesa dei log");
        penale.valuta(id, List.of(ACCESSO_ABUSIVO), true, ValutazionePenale.Esito.DA_SEGNALARE, "Nei log un accesso estero");
        var q = penale.quadro(id);
        assertEquals(2, q.valutazioni().size());
        assertEquals("DA_APPROFONDIRE", q.valutazioni().get(0).esito());
        assertEquals(6, q.domande().size());
    }
}
