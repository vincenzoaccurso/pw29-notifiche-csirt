package it.pw29.notifiche.evidenze;

import it.pw29.notifiche.incidente.IncidenteService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** RF10: impronta all'acquisizione, catena di custodia, scoperta di una manomissione. */
@SpringBootTest(properties = "app.evidenze.cartella=target/evidenze-test")
@Transactional
class EvidenzaTest {

    @Autowired private IncidenteService incidenti;
    @Autowired private EvidenzaService evidenze;

    private static final String LOG = "2026-12-10 08:59:12 DENY 203.0.113.7 -> 10.1.2.3:445\n";

    private Evidenza acquisisci() {
        Long inc = incidenti.apri("S1", "Telecamere offline", "Accessi sospetti dal firewall",
                LocalDateTime.of(2026, 12, 10, 9, 0), Map.of("fermo_min", BigDecimal.valueOf(45))).getId();
        return evidenze.acquisisci(inc, "Estratto del log del firewall", "Firewall del centro dati comunale",
                "firewall.log", "text/plain", new ByteArrayInputStream(LOG.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void lImprontaEQuellaDelFileAcquisito() {
        Evidenza e = acquisisci();
        // impronta calcolata a parte sullo stesso contenuto
        assertEquals(it.pw29.notifiche.incidente.ImprontaTestHelper.sha256(LOG), e.getSha256());
        assertEquals(1, e.getNumero());
        assertTrue(evidenze.verifica(e.getId()));
    }

    @Test
    void laCatenaDiCustodiaRegistraOgniPassaggio() {
        Evidenza e = acquisisci();
        evidenze.passaggio(e.getId(), "Ufficio sistemi informativi", "Analisi tecnica");
        evidenze.passaggio(e.getId(), "Polizia Postale", "Consegna per le indagini");
        Evidenza dopo = evidenze.trova(e.getId());
        assertEquals(2, dopo.getPassaggi().size());
        assertEquals("Ufficio sistemi informativi", dopo.getPassaggi().get(1).getDaChi(),
                "chi consegna e' chi aveva ricevuto al passaggio precedente");
        assertEquals("Polizia Postale", dopo.custodeAttuale());
        assertTrue(dopo.getPassaggi().stream().allMatch(PassaggioCustodia::isImprontaIntegra));
    }

    @Test
    void unaModificaDelFileVieneScoperta() throws Exception {
        Evidenza e = acquisisci();
        Path file = Path.of(e.getPercorso());
        file.toFile().setWritable(true);
        Files.writeString(file, "riga aggiunta\n", StandardOpenOption.APPEND);

        assertFalse(evidenze.verifica(e.getId()));
        PassaggioCustodia p = evidenze.passaggio(e.getId(), "Procura", "Trasmissione");
        assertFalse(p.isImprontaIntegra(), "il passaggio resta registrato ma segnalato come non integro");
    }
}
