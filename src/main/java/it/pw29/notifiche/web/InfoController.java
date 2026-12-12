package it.pw29.notifiche.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Primo endpoint REST di prova: risponde a GET /api/info con un JSON.
 * Serve solo a verificare che backend e frontend comunichino.
 */
@RestController
@RequestMapping("/api")
public class InfoController {

    @GetMapping("/info")
    public Map<String, String> info() {
        return Map.of(
                "applicazione", "Notifiche CSIRT",
                "ente", "Comune di Mediolano (caso di studio)",
                "versione", "0.1.0");
    }
}
