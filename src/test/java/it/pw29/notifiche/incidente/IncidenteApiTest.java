package it.pw29.notifiche.incidente;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Prova le API come le usa la pagina web: richieste HTTP vere, risposte JSON. */
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(roles = "OPERATORE")
@Transactional
class IncidenteApiTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void aperturaDiUnIncidenteSopraSoglia() throws Exception {
        mvc.perform(post("/api/incidenti").with(csrf()).contentType(MediaType.APPLICATION_JSON).content("""
                        {"servizio":"S1","titolo":"Telecamere offline","descrizione":"Nessuna immagine",
                         "dataEvidenza":"2026-12-10T09:00:00","misure":{"fermo_min":31}}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.significativo").value(true))
                .andExpect(jsonPath("$.documenti.length()").value(3))
                .andExpect(jsonPath("$.documenti[0].scadenza").value("2026-12-11T09:00:00"));
    }

    @Test
    void campiObbligatoriMancantiDannoErrore400() throws Exception {
        mvc.perform(post("/api/incidenti").with(csrf()).contentType(MediaType.APPLICATION_JSON).content("""
                        {"servizio":"S1","descrizione":"Nessuna immagine"}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errore").value("Dati non validi"));
    }

    @Test
    void servizioInesistenteDaErrore400() throws Exception {
        mvc.perform(post("/api/incidenti").with(csrf()).contentType(MediaType.APPLICATION_JSON).content("""
                        {"servizio":"S9","titolo":"x","descrizione":"y","dataEvidenza":"2026-12-10T09:00:00"}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errore").value("Servizio sconosciuto: S9"));
    }

    @Test
    void ogniServizioMostraIParametriDelleSueRegole() throws Exception {
        mvc.perform(get("/api/servizi"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].codice").value("S1"))
                .andExpect(jsonPath("$[0].parametri").value(org.hamcrest.Matchers.hasItems(
                        "fermo_min", "telecamere_off_pct", "durata_min", "record_coinvolti")))
                // IS-4 vale solo per i soggetti essenziali: Mediolano e' importante
                .andExpect(jsonPath("$[0].parametri").value(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.hasItem("accesso_non_autorizzato"))));
    }
}
