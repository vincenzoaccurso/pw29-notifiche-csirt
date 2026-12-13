package it.pw29.notifiche.soglie;

import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

/** API per valutare se un evento e' un incidente significativo. */
@RestController
@RequestMapping("/api/valutazione")
public class ValutazioneController {

    private final ValutazioneService servizio;
    private final EnteRepository enti;

    public ValutazioneController(ValutazioneService servizio, EnteRepository enti) {
        this.servizio = servizio;
        this.enti = enti;
    }

    /**
     * Esempio dal browser: GET /api/valutazione?servizio=S1&fermo_min=31
     * Tutti i parametri diversi da "servizio" sono trattati come misure.
     */
    @GetMapping
    public ValutazioneService.Esito valuta(@RequestParam String servizio,
                                           @RequestParam Map<String, String> parametri) {
        Ente ente = enti.findByNome("Comune di Mediolano").orElseThrow();
        Map<String, BigDecimal> misure = new java.util.HashMap<>();
        parametri.forEach((k, v) -> {
            if (!k.equals("servizio")) {
                misure.put(k, new BigDecimal(v));
            }
        });
        return this.servizio.valuta(ente.getTipoSoggetto(), servizio, misure);
    }
}
