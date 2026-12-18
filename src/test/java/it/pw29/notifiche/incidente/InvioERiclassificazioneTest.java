package it.pw29.notifiche.incidente;

import it.pw29.notifiche.audit.AuditService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** Il flusso completo: invio dei tre documenti, immutabilita' (RF6), riclassificazione (RF7), export (RF8). */
@SpringBootTest
@Transactional
class InvioERiclassificazioneTest {

    @Autowired private IncidenteService incidenti;
    @Autowired private DocumentoService documenti;
    @Autowired private AuditService audit;
    @Autowired private EsportatorePdf pdf;
    @Autowired private JsonMapper json;

    private Long apriIncidente() {
        return incidenti.apri("S1", "Telecamere offline", "La centrale operativa non riceve immagini",
                LocalDateTime.of(2026, 12, 10, 9, 0), Map.of("fermo_min", BigDecimal.valueOf(45))).getId();
    }

    private Long id(Long incidente, String tipo) {
        return incidenti.fascicolo(incidente).documenti().stream()
                .filter(d -> d.tipo().equals(tipo)).findFirst().orElseThrow().id();
    }

    @Test
    void laPreNotificaPrecompilataNonSiPuoInviareFinoAQuandoNonECompleta() {
        Long inc = apriIncidente();
        Long pre = id(inc, "PRE_NOTIFICA");

        var e = assertThrows(DocumentoNonValidoException.class, () -> documenti.invia(pre));
        assertEquals(3, e.getErrori().size(), "mancano referente, sospetto atto malevolo, impatto transfrontaliero");
    }

    @Test
    void lOrdineDegliInviiERispettato() {
        Long inc = apriIncidente();
        documenti.salvaBozza(id(inc, "NOTIFICA"), MatriceCampiTest.esempio(json, Documento.Tipo.NOTIFICA));
        assertThrows(IllegalStateException.class, () -> documenti.invia(id(inc, "NOTIFICA")),
                "prima va inviata la pre-notifica");
    }

    @Test
    void flussoCompleto() {
        Long inc = apriIncidente();
        Long pre = id(inc, "PRE_NOTIFICA");
        Long not = id(inc, "NOTIFICA");
        Long fin = id(inc, "RELAZIONE_FINALE");

        // 1. Pre-notifica: compilata e inviata, riceve l'impronta
        documenti.salvaBozza(pre, MatriceCampiTest.esempio(json, Documento.Tipo.PRE_NOTIFICA));
        var preInviata = documenti.invia(pre);
        assertEquals("INVIATO", preInviata.stato());
        String impronta = preInviata.versioni().getLast().sha256();
        assertEquals(64, impronta.length());

        // 2. Un documento inviato non si modifica piu'
        assertThrows(IllegalStateException.class,
                () -> documenti.salvaBozza(pre, MatriceCampiTest.esempio(json, Documento.Tipo.PRE_NOTIFICA)));

        // 3. Riuso dei dati: la notifica ha gia' il referente scritto nella pre-notifica
        assertEquals("Mario Rossi, 02 0000000", documenti.leggi(not).contenuto().get("referente").asString());

        // 4. La riclassificazione prima della notifica non e' prevista
        assertThrows(IllegalStateException.class, () -> incidenti.riclassifica(inc, List.of("IS-1"), "test"));

        // 5. Notifica: la relazione finale riceve la scadenza di un mese
        documenti.salvaBozza(not, MatriceCampiTest.esempio(json, Documento.Tipo.NOTIFICA));
        var notInviata = documenti.invia(not);
        var finale = documenti.leggi(fin);
        assertNotNull(finale.scadenza());
        assertEquals(notInviata.versioni().getLast().creataIl().toLocalDate().plusMonths(1),
                finale.scadenza().toLocalDate());

        // 6. Riclassificazione: si scopre che sono usciti dati (IS-1)
        incidenti.riclassifica(inc, List.of("IS-1", "IS-3"), "Esfiltrate le immagini di una telecamera");
        var f = incidenti.fascicolo(inc);
        assertEquals(2, f.qualificazioni().stream().filter(FascicoloDto.QualificazioneDto::corrente).count());
        assertTrue(f.qualificazioni().stream().anyMatch(q -> !q.corrente()), "la qualificazione vecchia resta nello storico");
        //    ... i documenti inviati sono rimasti identici
        assertTrue(documenti.verifica(pre).integro());
        assertTrue(documenti.verifica(not).integro());
        assertEquals(impronta, documenti.verifica(pre).improntaSalvata());
        //    ... la relazione finale in bozza riporta le nuove fattispecie
        assertEquals(2, documenti.leggi(fin).contenuto().get("fattispecie").size());

        // 7. Relazione finale: l'incidente si chiude
        var c = MatriceCampiTest.esempio(json, Documento.Tipo.RELAZIONE_FINALE);
        c.putArray("fattispecie").add("IS-1").add("IS-3");
        documenti.salvaBozza(fin, c);
        documenti.invia(fin);
        assertEquals("CHIUSO", incidenti.fascicolo(inc).stato());

        // 8. Esportazione e registro delle operazioni
        var export = documenti.esporta(not);
        assertEquals("NOTIFICA", export.tipo());
        assertNotNull(export.sha256());
        byte[] file = pdf.pdf(export);
        assertEquals("%PDF", new String(file, 0, 4));
        List<String> azioni = audit.perIncidente(inc).stream().map(v -> v.getAzione()).toList();
        assertTrue(azioni.containsAll(List.of("APERTURA", "SALVATAGGIO_BOZZA", "INVIO", "RICLASSIFICAZIONE")), azioni.toString());
    }
}
