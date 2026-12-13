package it.pw29.notifiche.incidente;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class IncidenteServiceTest {

    @Autowired
    private IncidenteService servizio;

    private final LocalDateTime evidenza = LocalDateTime.of(2026, 12, 10, 9, 0);

    @Test
    void incidenteSignificativoApreITreAdempimentiConLeScadenze() {
        var inc = servizio.apri("S1", "Telecamere offline", "Centrale operativa senza immagini",
                evidenza, Map.of("fermo_min", BigDecimal.valueOf(31)));
        var f = servizio.fascicolo(inc.getId());

        assertTrue(f.significativo());
        assertEquals("IN_NOTIFICA", f.stato());
        assertEquals("IS-3", f.qualificazioni().getFirst().fattispecie());
        assertEquals(3, f.documenti().size());
        assertEquals(evidenza.plusHours(24), scadenza(f, "PRE_NOTIFICA"));
        assertEquals(evidenza.plusHours(72), scadenza(f, "NOTIFICA"));
        assertNull(scadenza(f, "RELAZIONE_FINALE"), "la relazione finale scade un mese dopo l'invio della notifica");
    }

    @Test
    void incidenteSottoSogliaRestaInRegistroSenzaDocumenti() {
        var inc = servizio.apri("S1", "Telecamere offline", "Breve interruzione",
                evidenza, Map.of("fermo_min", BigDecimal.valueOf(30)));
        var f = servizio.fascicolo(inc.getId());

        assertFalse(f.significativo());
        assertEquals("REGISTRATO", f.stato());
        assertTrue(f.documenti().isEmpty());
        assertTrue(f.qualificazioni().isEmpty());
    }

    @Test
    void dataDiEvidenzaNelFuturoVieneRifiutata() {
        assertThrows(IllegalArgumentException.class, () -> servizio.apri("S1", "x", "y",
                LocalDateTime.now().plusDays(2), Map.of()));
    }

    private static LocalDateTime scadenza(FascicoloDto f, String tipo) {
        return f.documenti().stream().filter(d -> d.tipo().equals(tipo)).findFirst().orElseThrow().scadenza();
    }
}
