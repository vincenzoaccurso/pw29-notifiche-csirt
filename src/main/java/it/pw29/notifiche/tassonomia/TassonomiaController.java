package it.pw29.notifiche.tassonomia;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** API REST in sola lettura sulla tassonomia. */
@RestController
@RequestMapping("/api/tassonomia")
public class TassonomiaController {

    private final TassonomiaService servizio;

    public TassonomiaController(TassonomiaService servizio) {
        this.servizio = servizio;
    }

    /** GET /api/tassonomia/conteggio?versione=2.0 (senza parametro: versione attiva). */
    @GetMapping("/conteggio")
    public ConteggioTassonomia conteggio(@RequestParam(required = false) String versione) {
        return servizio.conteggio(versione != null ? versione : servizio.versioneAttiva().getCodice());
    }

    /** GET /api/tassonomia/valori?versione=2.0 (senza parametro: versione attiva). */
    @GetMapping("/valori")
    public List<TassonomiaService.ValoreDto> valori(@RequestParam(required = false) String versione) {
        return servizio.valori(versione != null ? versione : servizio.versioneAttiva().getCodice());
    }
    @GetMapping("/cerca")
    public List<TassonomiaService.ValoreDto> cerca(@RequestParam String testo) {
        return servizio.cerca(testo);
    }
}
