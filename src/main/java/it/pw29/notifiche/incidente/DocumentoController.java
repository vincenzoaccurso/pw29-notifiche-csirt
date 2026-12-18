package it.pw29.notifiche.incidente;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;

/** API REST dei documenti (pre-notifica, notifica, relazione finale). */
@RestController
@RequestMapping("/api/documenti")
public class DocumentoController {

    private final DocumentoService servizio;
    private final EsportatorePdf pdf;

    public DocumentoController(DocumentoService servizio, EsportatorePdf pdf) {
        this.servizio = servizio;
        this.pdf = pdf;
    }

    /** La matrice dei campi obbligatori, generata dal codice. */
    @GetMapping(value = "/matrice", produces = "text/markdown;charset=UTF-8")
    public String matrice() {
        return MatriceCampi.markdown();
    }

    @GetMapping("/{id}")
    public DocumentoService.DocumentoDto leggi(@PathVariable Long id) {
        return servizio.leggi(id);
    }

    @PutMapping("/{id}")
    public DocumentoService.DocumentoDto salva(@PathVariable Long id, @RequestBody JsonNode contenuto) {
        return servizio.salvaBozza(id, contenuto);
    }

    @PostMapping("/{id}/invio")
    public DocumentoService.DocumentoDto invia(@PathVariable Long id) {
        return servizio.invia(id);
    }

    @GetMapping("/{id}/verifica")
    public DocumentoService.Verifica verifica(@PathVariable Long id) {
        return servizio.verifica(id);
    }

    @GetMapping("/{id}/export.json")
    public ResponseEntity<DocumentoService.Esportazione> esportaJson(@PathVariable Long id) {
        var e = servizio.esporta(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + nomeFile(e, "json"))
                .body(e);
    }

    @GetMapping("/{id}/export.pdf")
    public ResponseEntity<byte[]> esportaPdf(@PathVariable Long id) {
        var e = servizio.esporta(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=" + nomeFile(e, "pdf"))
                .body(pdf.pdf(e));
    }

    private static String nomeFile(DocumentoService.Esportazione e, String estensione) {
        return "incidente-" + e.incidenteId() + "-" + e.tipo().toLowerCase() + "-v" + e.versione() + "." + estensione;
    }
}
