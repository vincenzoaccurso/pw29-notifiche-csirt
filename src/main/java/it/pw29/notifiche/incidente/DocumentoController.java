package it.pw29.notifiche.incidente;

import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;

/** API REST delle bozze dei documenti (pre-notifica, notifica, relazione finale). */
@RestController
@RequestMapping("/api/documenti")
public class DocumentoController {

    private final DocumentoService servizio;

    public DocumentoController(DocumentoService servizio) {
        this.servizio = servizio;
    }

    @GetMapping("/{id}")
    public DocumentoService.DocumentoDto leggi(@PathVariable Long id) {
        return servizio.leggi(id);
    }

    @PutMapping("/{id}")
    public DocumentoService.DocumentoDto salva(@PathVariable Long id, @RequestBody JsonNode contenuto) {
        return servizio.salvaBozza(id, contenuto);
    }
}
