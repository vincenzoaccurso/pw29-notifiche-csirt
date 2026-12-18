package it.pw29.notifiche.incidente;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Validazione differenziata (RF5) e codici della tassonomia (RF4). */
@SpringBootTest
class MatriceCampiTest {

    @Autowired
    private ValidatoreDocumento validatore;

    @Autowired
    private JsonMapper json;

    /** Il file della documentazione deve essere identico alla matrice generata dal codice. */
    @Test
    void ilFileDellaMatriceEAllineatoAlCodice() throws Exception {
        Path file = Path.of("docs/matrice-campi.md");
        if (Boolean.getBoolean("aggiornaMatrice")) {
            Files.writeString(file, MatriceCampi.markdown());
        }
        assertEquals(MatriceCampi.markdown(), Files.readString(file),
                "Rigenerare il file con: ./mvnw test -Dtest=MatriceCampiTest -DaggiornaMatrice=true");
    }

    @Test
    void preNotificaIncompletaVieneRifiutataConICampiMancanti() {
        ObjectNode c = completo(Documento.Tipo.PRE_NOTIFICA);
        c.remove("referente");
        c.putNull("sospettoAttoMalevolo");
        List<String> errori = validatore.errori(Documento.Tipo.PRE_NOTIFICA, c);
        assertEquals(2, errori.size(), errori.toString());
        assertTrue(errori.get(0).contains("referente"));
        assertTrue(errori.get(1).contains("sospettoAttoMalevolo"));
    }

    @Test
    void notificaSenzaGravitaEImpattoVieneRifiutata() {
        ObjectNode c = completo(Documento.Tipo.NOTIFICA);
        c.put("gravita", "");
        c.putArray("impatto");
        List<String> errori = validatore.errori(Documento.Tipo.NOTIFICA, c);
        assertEquals(2, errori.size(), errori.toString());
    }

    @Test
    void relazioneFinaleSenzaCausaEMisureVieneRifiutata() {
        ObjectNode c = completo(Documento.Tipo.RELAZIONE_FINALE);
        c.remove("causa");
        c.remove("misureAttenuazione");
        List<String> errori = validatore.errori(Documento.Tipo.RELAZIONE_FINALE, c);
        assertEquals(2, errori.size(), errori.toString());
    }

    @Test
    void documentiCompletiSonoValidi() {
        for (Documento.Tipo t : Documento.Tipo.values()) {
            assertEquals(List.of(), validatore.errori(t, completo(t)), t.name());
        }
    }

    @Test
    void codiceInesistenteOdelTipoSbagliatoVieneRifiutato() {
        ObjectNode c = completo(Documento.Tipo.NOTIFICA);
        c.put("gravita", "BC:IM_AV");                       // esiste, ma e' un impatto, non una gravita'
        c.putArray("classificazione").add("TT:XX_INVENTATO"); // non esiste
        List<String> errori = validatore.errori(Documento.Tipo.NOTIFICA, c);
        assertEquals(2, errori.size(), errori.toString());
        assertTrue(errori.get(0).contains("non e' del tipo richiesto"));
        assertTrue(errori.get(1).contains("non esiste nella Tassonomia ACN 2.0"));
    }

    /** Un documento compilato in ogni campo obbligatorio, come lo scriverebbe il Referente CSIRT. */
    ObjectNode completo(Documento.Tipo tipo) {
        return esempio(json, tipo);
    }

    static ObjectNode esempio(JsonMapper json, Documento.Tipo tipo) {
        ObjectNode c = json.createObjectNode();
        c.put("ente", "Comune di Mediolano");
        c.put("referente", "Mario Rossi, 02 0000000");
        c.put("servizio", "S1 - Videosorveglianza urbana");
        c.put("titolo", "Telecamere offline");
        c.put("descrizione", "La centrale operativa non riceve immagini");
        c.put("dataEvidenza", "2026-12-10T09:00");
        c.putArray("fattispecie").add("IS-3");
        c.put("sospettoAttoMalevolo", false);
        c.put("impattoTransfrontaliero", false);
        if (tipo != Documento.Tipo.PRE_NOTIFICA) {
            c.put("gravita", "BC:SE_ME");
            c.putArray("impatto").add("BC:IM_AV");
            c.putArray("classificazione").add("TT:AV_OU");
        }
        if (tipo == Documento.Tipo.RELAZIONE_FINALE) {
            c.put("descrizioneDettagliata", "Guasto dell'alimentazione del nodo di rete della zona centro");
            c.put("causa", "BC:RO_SY");
            c.put("misureAttenuazione", "Sostituito l'alimentatore, aggiunto gruppo di continuita'");
        }
        return c;
    }
}
