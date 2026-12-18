package it.pw29.notifiche.incidente;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/** API REST dei fascicoli di incidente. */
@RestController
@RequestMapping("/api/incidenti")
public class IncidenteController {

    private final IncidenteService servizio;
    private final it.pw29.notifiche.audit.AuditService audit;

    public IncidenteController(IncidenteService servizio, it.pw29.notifiche.audit.AuditService audit) {
        this.servizio = servizio;
        this.audit = audit;
    }

    /** Dati inviati dal modulo "nuovo incidente". La validazione e' fatta lato server. */
    public record NuovoIncidente(
            @NotBlank(message = "Indicare il servizio colpito") String servizio,
            @NotBlank(message = "Il titolo e' obbligatorio") @Size(max = 200) String titolo,
            @NotBlank(message = "La descrizione e' obbligatoria") @Size(max = 4000) String descrizione,
            @NotNull(message = "La data di evidenza e' obbligatoria") LocalDateTime dataEvidenza,
            Map<String, BigDecimal> misure) {
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FascicoloDto apri(@Valid @RequestBody NuovoIncidente r) {
        var inc = servizio.apri(r.servizio(), r.titolo(), r.descrizione(), r.dataEvidenza(),
                r.misure() == null ? Map.of() : r.misure());
        return servizio.fascicolo(inc.getId());
    }

    public record Riclassificazione(@jakarta.validation.constraints.NotEmpty(message = "Indicare almeno una fattispecie")
                                    List<String> fattispecie,
                                    @NotBlank(message = "Il motivo della riclassificazione e' obbligatorio") String motivo) {
    }

    @PostMapping("/{id}/riclassificazione")
    public FascicoloDto riclassifica(@PathVariable Long id, @Valid @RequestBody Riclassificazione r) {
        servizio.riclassifica(id, r.fattispecie(), r.motivo());
        return servizio.fascicolo(id);
    }

    @GetMapping("/{id}/audit")
    public List<it.pw29.notifiche.audit.VoceAudit> audit(@PathVariable Long id) {
        return audit.perIncidente(id);
    }

    @GetMapping
    public List<FascicoloDto> elenco() {
        return servizio.elenco();
    }

    @GetMapping("/{id}")
    public FascicoloDto fascicolo(@PathVariable Long id) {
        return servizio.fascicolo(id);
    }
}
