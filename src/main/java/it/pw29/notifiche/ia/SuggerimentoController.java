package it.pw29.notifiche.ia;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** API dell'assistente di classificazione (RF11). */
@RestController
@RequestMapping("/api")
public class SuggerimentoController {

    private final SuggerimentoService servizio;

    public SuggerimentoController(SuggerimentoService servizio) {
        this.servizio = servizio;
    }

    public record Richiesta(String motore) {
    }

    public record Decisione(boolean accetta, List<String> codici) {
    }

    @GetMapping("/ia/motori")
    public List<SuggerimentoService.Motore> motori() {
        return servizio.motori();
    }

    @GetMapping("/incidenti/{id}/suggerimenti")
    public List<SuggerimentoService.SuggerimentoDto> elenco(@PathVariable Long id) {
        return servizio.elenco(id);
    }

    @PostMapping("/incidenti/{id}/suggerimenti")
    @ResponseStatus(HttpStatus.CREATED)
    public SuggerimentoService.SuggerimentoDto richiedi(@PathVariable Long id,
                                                       @RequestBody(required = false) Richiesta r) {
        return servizio.richiedi(id, r == null ? null : r.motore());
    }

    @PostMapping("/suggerimenti/{id}/decisione")
    public SuggerimentoService.SuggerimentoDto decidi(@PathVariable Long id, @RequestBody Decisione d) {
        return servizio.decidi(id, d.accetta(), d.codici());
    }
}
