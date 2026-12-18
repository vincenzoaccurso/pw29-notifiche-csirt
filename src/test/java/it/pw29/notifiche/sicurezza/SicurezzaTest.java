package it.pw29.notifiche.sicurezza;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Chi puo' fare cosa: senza login niente, l'operatore compila, solo il Referente CSIRT invia. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SicurezzaTest {

    @Autowired
    private MockMvc mvc;

    private static final String NUOVO = """
            {"servizio":"S1","titolo":"Telecamere offline","descrizione":"Nessuna immagine",
             "dataEvidenza":"2026-12-10T09:00:00","misure":{"fermo_min":31}}""";

    @Test
    void senzaLoginLeApiRispondono401() throws Exception {
        mvc.perform(get("/api/incidenti")).andExpect(status().isUnauthorized());
    }

    @Test
    void senzaLoginLaPaginaMandaAlLogin() throws Exception {
        mvc.perform(get("/incidenti.html").accept(MediaType.TEXT_HTML)).andExpect(status().is3xxRedirection());
    }

    @Test
    @WithMockUser(username = "operatore", roles = "OPERATORE")
    void senzaCodiceCsrfUnaModificaVieneRifiutata() throws Exception {
        mvc.perform(post("/api/incidenti").contentType(MediaType.APPLICATION_JSON).content(NUOVO))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "operatore", roles = "OPERATORE")
    void lOperatoreApreIncidentiMaNonInvia() throws Exception {
        mvc.perform(post("/api/incidenti").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(NUOVO))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/documenti/1/invio").with(csrf())).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "referente", roles = {"OPERATORE", "REFERENTE"})
    void ilReferentePuoInviare() throws Exception {
        // la richiesta passa il controllo dei permessi: il documento 999 non esiste (404), non e' un 403
        mvc.perform(post("/api/documenti/999/invio").with(csrf())).andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void lAmministratoreNonInviaNotifiche() throws Exception {
        mvc.perform(post("/api/documenti/999/invio").with(csrf())).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "referente", roles = {"OPERATORE", "REFERENTE"})
    void ilRegistroRiportaIlNomeDellUtente() throws Exception {
        String risposta = mvc.perform(post("/api/incidenti").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(NUOVO))
                .andReturn().getResponse().getContentAsString();
        String id = risposta.replaceAll("^\\{\"id\":(\\d+).*", "$1");
        mvc.perform(get("/api/incidenti/" + id + "/audit"))
                .andExpect(jsonPath("$[0].utente").value("referente"));
    }
}
