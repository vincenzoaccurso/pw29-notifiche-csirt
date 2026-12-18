package it.pw29.notifiche.penale;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/** API della sezione "Rilevanza penale" del fascicolo (RF9). */
@RestController
@RequestMapping("/api/incidenti/{id}/penale")
public class PenaleController {

    private final PenaleService servizio;

    public PenaleController(PenaleService servizio) {
        this.servizio = servizio;
    }

    public record NuovaValutazione(List<Indicatore> indicatori, boolean interessePubblico,
                                   @NotNull(message = "Indicare l'esito") ValutazionePenale.Esito esito,
                                   @NotBlank(message = "La motivazione e' obbligatoria") String motivazione) {
    }

    public record NuovaSegnalazione(@NotNull(message = "Indicare la data di invio") LocalDateTime dataInvio,
                                    @NotBlank(message = "Indicare il destinatario") String destinatario,
                                    @NotBlank(message = "Indicare il numero di protocollo") String riferimento,
                                    String note) {
    }

    @GetMapping
    public PenaleService.Quadro quadro(@PathVariable Long id) {
        return servizio.quadro(id);
    }

    @PostMapping("/valutazioni")
    @ResponseStatus(HttpStatus.CREATED)
    public PenaleService.Quadro valuta(@PathVariable Long id, @Valid @RequestBody NuovaValutazione v) {
        servizio.valuta(id, v.indicatori(), v.interessePubblico(), v.esito(), v.motivazione());
        return servizio.quadro(id);
    }

    @PostMapping("/segnalazioni")
    @ResponseStatus(HttpStatus.CREATED)
    public PenaleService.Quadro segnala(@PathVariable Long id, @Valid @RequestBody NuovaSegnalazione s) {
        servizio.registraSegnalazione(id, s.dataInvio(), s.destinatario(), s.riferimento(), s.note());
        return servizio.quadro(id);
    }
}
