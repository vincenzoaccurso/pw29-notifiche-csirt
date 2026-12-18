package it.pw29.notifiche.scenario;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.AbstractMockHttpServletRequestBuilder;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

/**
 * Scenario simulato completo sul Comune di Mediolano, eseguito attraverso le API come farebbe la pagina web.
 * Scrive la traccia di esecuzione (chi ha fatto cosa, risposta del server, versioni e impronte) in
 * target/traccia-scenario.md, oppure in docs/scenario/ con -DaggiornaScenario=true.
 *
 * Storia: un ransomware cifra i server della videosorveglianza (S1). All'inizio sembra un fermo del servizio
 * (IS-3); l'analisi scopre che sono uscite delle immagini, quindi l'incidente viene riclassificato IS-1 + IS-3.
 */
@SpringBootTest(properties = "app.evidenze.cartella=target/evidenze-scenario")
@AutoConfigureMockMvc
class ScenarioMediolanoTest {

    @Autowired private MockMvc mvc;
    @Autowired private JsonMapper json;

    private final StringBuilder traccia = new StringBuilder();
    private int passo = 0;

    private static final String OPERATORE = "operatore", REFERENTE = "referente";

    @Test
    void ransomwareSullaVideosorveglianza() throws Exception {
        traccia.append("# Scenario simulato: ransomware sulla videosorveglianza del Comune di Mediolano\n\n")
               .append("Generato dal test ScenarioMediolanoTest il ")
               .append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))).append(".\n")
               .append("Ogni riga e' una chiamata reale alle API dell'applicazione.\n\n")
               .append("| Passo | Utente | Operazione | Risposta | Risultato |\n| --- | --- | --- | --- | --- |\n");

        // 1. La sala operativa rileva il fermo e apre il fascicolo
        JsonNode inc = chiama(OPERATORE, "Apre il fascicolo: telecamere ferme 95 minuti", post("/api/incidenti")
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"servizio":"S1","titolo":"Videosorveglianza ferma: server cifrati",
                         "descrizione":"Alle 08:40 la centrale operativa perde le immagini; sui server compare una richiesta di riscatto",
                         "dataEvidenza":"2026-12-10T08:40:00",
                         "misure":{"fermo_min":95,"telecamere_off_pct":60,"durata_min":95}}"""), 201);
        long id = inc.get("id").asLong();
        assertTrue(inc.get("significativo").asBoolean());
        nota("incidente n. " + id + ", significativo, " + inc.get("qualificazioni").get(0).get("fattispecie").asString()
                + " (regola " + inc.get("qualificazioni").get(0).get("regola").asString() + "), scadenze: pre-notifica "
                + inc.get("documenti").get(0).get("scadenza").asString() + ", notifica " + inc.get("documenti").get(1).get("scadenza").asString());
        long pre = inc.get("documenti").get(0).get("id").asLong();
        long not = inc.get("documenti").get(1).get("id").asLong();
        long fin = inc.get("documenti").get(2).get("id").asLong();

        // 2. Si acquisisce il log come evidenza
        JsonNode ev = chiama(OPERATORE, "Acquisisce il log del firewall (E-1)", multipart("/api/incidenti/" + id + "/evidenze")
                .file(new MockMultipartFile("file", "firewall.log", "text/plain",
                        "2026-12-10 08:31:02 ALLOW 203.0.113.7 -> 10.20.1.5:3389 (RDP)\n".getBytes()))
                .param("descrizione", "Estratto del log del firewall 08:00-09:00")
                .param("fonte", "Firewall del centro dati comunale"), 201);
        nota(ev.get("codice").asString() + ", SHA-256 " + ev.get("sha256").asString());

        // 3. L'operatore compila la pre-notifica ma non puo' inviarla
        salva(OPERATORE, pre, completa(pre, """
                {"referente":"Referente CSIRT del Comune, tel. 02 0000000","sospettoAttoMalevolo":true,
                 "impattoTransfrontaliero":false}"""));
        chiama(OPERATORE, "Prova a inviare la pre-notifica", post("/api/documenti/" + pre + "/invio"), 403);
        nota("rifiutato: solo il Referente CSIRT invia");

        // 4. Il Referente invia la pre-notifica
        invia(pre);

        // 5. Notifica con la classificazione della tassonomia: prima incompleta (rifiutata), poi completa
        chiama(REFERENTE, "Prova a inviare la notifica senza gravita' e impatto", post("/api/documenti/" + not + "/invio"), 422);
        nota("rifiutato: mancano i campi obbligatori della notifica");
        salva(REFERENTE, not, completa(not, """
                {"gravita":"BC:SE_HI","impatto":["BC:IM_AV","BC:IM_SY"],
                 "classificazione":["TT:AV_DA","BC:RO_MA"],
                 "indicatoriCompromissione":"IP 203.0.113.7; accesso RDP alle 08:31"}"""));
        invia(not);

        // 6. L'analisi scopre l'uscita di immagini: riclassificazione
        JsonNode ric = chiama(REFERENTE, "Riclassifica: IS-3 -> IS-1 + IS-3", post("/api/incidenti/" + id + "/riclassificazione")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"fattispecie\":[\"IS-1\",\"IS-3\"],\"motivo\":\"Dai log risultano copiate all'esterno immagini di 12 telecamere\"}"), 200);
        nota("qualificazioni nello storico: " + ric.get("qualificazioni").size());

        // 7. Rilevanza penale, segnalazione e consegna dell'evidenza
        chiama(OPERATORE, "Valutazione penale: da segnalare", post("/api/incidenti/" + id + "/penale/valutazioni")
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"indicatori":["ACCESSO_ABUSIVO","DATI_DANNEGGIATI","MALWARE"],"interessePubblico":true,
                         "esito":"DA_SEGNALARE","motivazione":"Accesso RDP da IP estero, server cifrati, ransomware"}"""), 201);
        nota("ipotesi: 615-ter c. 3, 635-ter, 635-quater.1 c.p.");
        chiama(REFERENTE, "Registra la segnalazione alla Procura", post("/api/incidenti/" + id + "/penale/segnalazioni")
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"dataInvio":"2026-12-10T14:00:00","destinatario":"Procura della Repubblica di Mediolano",
                         "riferimento":"PROT-2026-0042"}"""), 201);
        nota("segnalazione registrata");
        JsonNode pass = chiama(OPERATORE, "Consegna E-1 alla Polizia Postale", post("/api/evidenze/" + ev.get("id").asLong() + "/passaggi")
                .contentType(MediaType.APPLICATION_JSON).content("{\"aChi\":\"Polizia Postale\",\"motivo\":\"Indagini\"}"), 200);
        nota("impronta al passaggio: " + (pass.get("passaggi").get(0).get("improntaIntegra").asBoolean() ? "integra" : "NON integra"));

        // 8. Relazione finale: l'incidente si chiude
        salva(REFERENTE, fin, completa(fin, """
                {"descrizioneDettagliata":"Accesso RDP con credenziali deboli, cifratura dei server, copia di immagini",
                 "causa":"BC:RO_MA","misureAttenuazione":"Ripristino da backup, RDP chiuso, MFA, cambio credenziali",
                 "dataRisoluzione":"2026-12-11T18:00"}"""));
        invia(fin);
        JsonNode chiuso = chiama(OPERATORE, "Legge il fascicolo", get("/api/incidenti/" + id), 200);
        assertEquals("CHIUSO", chiuso.get("stato").asString());
        nota("stato " + chiuso.get("stato").asString());

        // 9. Verifica finale dell'integrita' dei tre documenti inviati
        for (long d : new long[]{pre, not, fin}) {
            JsonNode v = chiama(OPERATORE, "Verifica l'integrita' del documento " + d, get("/api/documenti/" + d + "/verifica"), 200);
            assertTrue(v.get("integro").asBoolean());
            nota("integro");
        }

        traccia.append("\n## Registro delle operazioni del fascicolo\n\n| Quando | Utente | Azione | Dettagli |\n| --- | --- | --- | --- |\n");
        for (JsonNode a : chiama(OPERATORE, null, get("/api/incidenti/" + id + "/audit"), 200)) {
            traccia.append("| ").append(a.get("quando").asString()).append(" | ").append(a.get("utente").asString())
                   .append(" | ").append(a.get("azione").asString()).append(" | ")
                   .append(a.get("dettagli").asString().replace("|", "/")).append(" |\n");
        }
        Path file = Boolean.getBoolean("aggiornaScenario") ? Path.of("docs/scenario/traccia-esecuzione.md")
                                                           : Path.of("target/traccia-scenario.md");
        Files.writeString(file, traccia.toString());
    }

    // --- strumenti del test ---

    private JsonNode chiama(String utente, String descrizione, AbstractMockHttpServletRequestBuilder<?> richiesta, int atteso)
            throws Exception {
        String[] ruoli = utente.equals(REFERENTE) ? new String[]{"OPERATORE", "REFERENTE"} : new String[]{"OPERATORE"};
        MvcResult r = mvc.perform(richiesta.with(user(utente).roles(ruoli)).with(csrf())).andReturn();
        assertEquals(atteso, r.getResponse().getStatus(), descrizione + ": " + r.getResponse().getContentAsString());
        if (descrizione != null) {
            traccia.append("| ").append(++passo).append(" | ").append(utente).append(" | ").append(descrizione)
                   .append(" | ").append(atteso).append(" | ");
        }
        String corpo = r.getResponse().getContentAsString();
        return corpo.isEmpty() ? null : json.readTree(corpo);
    }

    private void nota(String testo) {
        traccia.append(testo.replace("|", "/")).append(" |\n");
    }

    /** Il contenuto attuale del documento con in piu' i campi indicati. */
    private String completa(long documento, String campi) throws Exception {
        JsonNode attuale = chiama(OPERATORE, null, get("/api/documenti/" + documento), 200).get("contenuto");
        ObjectNode c = (ObjectNode) attuale;
        json.readTree(campi).properties().forEach(e -> c.set(e.getKey(), e.getValue()));
        return c.toString();
    }

    private void salva(String utente, long documento, String contenuto) throws Exception {
        JsonNode d = chiama(utente, "Salva la bozza del documento " + documento, put("/api/documenti/" + documento)
                .contentType(MediaType.APPLICATION_JSON).content(contenuto), 200);
        nota(d.get("tipo").asString() + " versione " + d.get("versioni").size()
                + ", campi mancanti per l'invio: " + d.get("erroriPerInvio").size());
    }

    private void invia(long documento) throws Exception {
        JsonNode d = chiama(REFERENTE, "Invia il documento " + documento, post("/api/documenti/" + documento + "/invio"), 200);
        JsonNode v = d.get("versioni").get(d.get("versioni").size() - 1);
        nota(d.get("tipo").asString() + " versione " + v.get("numero").asInt() + " INVIATA, SHA-256 " + v.get("sha256").asString());
    }
}
