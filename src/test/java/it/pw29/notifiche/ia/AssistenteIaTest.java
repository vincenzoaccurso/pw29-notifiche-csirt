package it.pw29.notifiche.ia;

import it.pw29.notifiche.incidente.Documento;
import it.pw29.notifiche.incidente.DocumentoRepository;
import it.pw29.notifiche.incidente.Incidente;
import it.pw29.notifiche.incidente.IncidenteRepository;
import it.pw29.notifiche.incidente.IncidenteService;
import it.pw29.notifiche.soglie.Ente;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** RF11: pseudonimizzazione, proposte motivate, codici controllati e nessuna modifica senza conferma. */
@SpringBootTest
@Transactional
@Import(AssistenteIaTest.MotoreFinto.class)
class AssistenteIaTest {

    /** Un motore di prova che "inventa" un codice: serve a verificare che il servizio lo scarti. */
    @TestConfiguration
    static class MotoreFinto {
        @Bean
        AssistenteClassificazione finto() {
            return new AssistenteClassificazione() {
                public String motore() { return "FINTO"; }
                public boolean disponibile() { return true; }
                public List<Proposta> suggerisci(String testo, Map<String, String> catalogo) {
                    return List.of(new Proposta("TT:XX_INVENTATO", null, "codice che non esiste"),
                            new Proposta("tt:ma_ra", null, "minuscolo ma valido"),
                            new Proposta("IS-4", null, "riservata ai soggetti essenziali"));
                }
            };
        }
    }

    @Autowired private IncidenteService incidenti;
    @Autowired private IncidenteRepository repoIncidenti;
    @Autowired private DocumentoRepository repoDocumenti;
    @Autowired private SuggerimentoService servizio;
    @Autowired private CatalogoCodici catalogo;
    @Autowired private AssistenteClaude claude;
    @Autowired private JsonMapper json;

    private Long incidente() {
        return incidenti.apri("S1", "Telecamere cifrate da ransomware",
                "Ransomware sui server della videosorveglianza: tutte le telecamere offline. "
                        + "Segnalato da mario.rossi@comune.mediolano.it, tel. 333 1234567. "
                        + "Connessioni sospette da 203.0.113.45",
                LocalDateTime.of(2026, 12, 10, 9, 0), Map.of("fermo_min", BigDecimal.valueOf(120))).getId();
    }

    private Documento notifica(Long incidenteId) {
        Incidente inc = repoIncidenti.findById(incidenteId).orElseThrow();
        return repoDocumenti.findById(inc.documento(Documento.Tipo.NOTIFICA).getId()).orElseThrow();
    }

    @Test
    void iDatiPersonaliVengonoMascheratiGliIpNo() {
        var r = Pseudonimizzatore.pseudonimizza("Scrivere a anna@esempio.it o anna@esempio.it, CF RSSMRA80A01F205X, "
                + "tel. +39 02 12345678, targa AB 123 CD, IBAN IT60X0542811101000000123456, IP 10.1.2.3");
        assertEquals("Scrivere a [EMAIL_1] o [EMAIL_1], CF [CF_1], tel. [TEL_1], targa [TARGA_1], "
                + "IBAN [IBAN_1], IP 10.1.2.3", r.testo());
        assertEquals(6, r.sostituzioni());
    }

    @Test
    void ilMotoreLocaleEPrevedibileEUsaSoloCodiciEsistenti() {
        AssistenteLocale locale = new AssistenteLocale();
        String testo = "Ransomware: server cifrati, servizio non disponibile";
        assertEquals(locale.suggerisci(testo, Map.of()), locale.suggerisci(testo, Map.of()));

        // ogni codice delle regole deve esistere nella tassonomia attiva (o essere una fattispecie)
        Incidente inc = repoIncidenti.findById(incidente()).orElseThrow();
        Map<String, String> tutti = new java.util.HashMap<>(catalogo.per(inc.getEnte()));
        tutti.put("IS-4", "solo essenziali");
        for (AssistenteLocale.Regola r : AssistenteLocale.REGOLE) {
            for (String c : r.codici()) {
                assertTrue(tutti.containsKey(c), "Codice inesistente nella regola: " + c);
            }
        }
    }

    @Test
    void ilSuggerimentoNonModificaIlDocumentoFinoAllaConferma() {
        Long id = incidente();
        int versioniPrima = notifica(id).getVersioni().size();

        var s = servizio.richiedi(id, "LOCALE");
        assertEquals("PROPOSTO", s.stato());
        assertEquals("NOTIFICA", s.tipoDocumento());
        assertTrue(s.testoAnalizzato().contains("[EMAIL_1]"));
        assertFalse(s.testoAnalizzato().contains("mario.rossi"));
        assertTrue(s.testoAnalizzato().contains("203.0.113.45"));
        assertEquals(2, s.datiMascherati());
        List<String> codici = s.proposte().stream().map(Proposta::codice).toList();
        assertTrue(codici.containsAll(List.of("TT:MA_RA", "TT:AV_DA", "BC:IM_AV", "BC:SE_HI", "IS-3")));
        assertFalse(codici.contains("IS-4"), "Mediolano e' un soggetto importante: IS-4 non si propone");
        s.proposte().forEach(p -> assertFalse(p.motivo().isBlank()));
        assertEquals(versioniPrima, notifica(id).getVersioni().size(), "Nessuna modifica senza conferma");

        var deciso = servizio.decidi(s.id(), true, List.of("BC:SE_HI", "BC:IM_AV", "TT:MA_RA"));
        assertEquals("ACCETTATO", deciso.stato());
        Documento n = notifica(id);
        assertEquals(versioniPrima + 1, n.getVersioni().size());
        JsonNode c = json.readTree(n.ultimaVersione().getContenutoJson());
        assertEquals("BC:SE_HI", c.path("gravita").asString());
        assertEquals("BC:IM_AV", c.path("impatto").get(0).asString());
        assertEquals("TT:MA_RA", c.path("classificazione").get(0).asString());

        assertThrows(IllegalStateException.class, () -> servizio.decidi(s.id(), false, List.of()),
                "La decisione si prende una volta sola");
    }

    @Test
    void siAccettanoSoloCodiciPropostiENonLeFattispecie() {
        Long id = incidente();
        var s = servizio.richiedi(id, "LOCALE");
        assertThrows(IllegalArgumentException.class, () -> servizio.decidi(s.id(), true, List.of("TT:SO_PH")));
        assertThrows(IllegalArgumentException.class, () -> servizio.decidi(s.id(), true, List.of("IS-3")));
        assertThrows(IllegalArgumentException.class, () -> servizio.decidi(s.id(), true, List.of()));
        assertEquals("RIFIUTATO", servizio.decidi(s.id(), false, null).stato());
    }

    @Test
    void iCodiciInventatiSiScartano() {
        var s = servizio.richiedi(incidente(), "FINTO");
        assertEquals(List.of("TT:MA_RA"), s.proposte().stream().map(Proposta::codice).toList());
        assertNotNull(s.proposte().getFirst().nome());
    }

    @Test
    void ilMotoreClaudeESpentoSenzaChiave() {
        assertFalse(claude.disponibile());
        assertThrows(IllegalStateException.class, () -> servizio.richiedi(incidente(), "CLAUDE"));
        var lette = claude.leggi("Ecco: {\"proposte\":[{\"codice\":\"TT:AV_DD\",\"motivo\":\"traffico\"}]} fine");
        assertEquals(List.of(new Proposta("TT:AV_DD", null, "traffico")), lette);
    }
}
