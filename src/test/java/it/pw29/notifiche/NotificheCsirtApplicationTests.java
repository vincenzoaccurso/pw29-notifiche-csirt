package it.pw29.notifiche;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Verifica che l'applicazione parta e che l'endpoint di prova risponda. */
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(roles = "OPERATORE")
class NotificheCsirtApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void endpointInfoRisponde() throws Exception {
        mockMvc.perform(get("/api/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.applicazione").value("Notifiche CSIRT"));
    }
}
