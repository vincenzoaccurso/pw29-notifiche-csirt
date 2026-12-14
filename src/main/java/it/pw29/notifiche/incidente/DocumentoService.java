package it.pw29.notifiche.incidente;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/** Bozze dei tre documenti: precompilazione dai dati dell'incidente e salvataggio a versioni. */
@Service
@Transactional
public class DocumentoService {

    private final DocumentoRepository documenti;
    private final JsonMapper json;
    private final Clock orologio;

    public DocumentoService(DocumentoRepository documenti, JsonMapper json, Clock orologio) {
        this.documenti = documenti;
        this.json = json;
        this.orologio = orologio;
    }

    /**
     * Versione 1 di ogni documento: i dati gia' noti dell'incidente vengono copiati,
     * cosi' l'operatore non li riscrive tre volte (RF2, riuso dei dati).
     */
    public void precompila(Incidente inc) {
        Map<String, Object> base = new LinkedHashMap<>();
        base.put("ente", inc.getEnte().getNome());
        base.put("servizio", inc.getServizio().getCodice() + " - " + inc.getServizio().getNome());
        base.put("titolo", inc.getTitolo());
        base.put("descrizione", inc.getDescrizione());
        base.put("dataEvidenza", inc.getDataEvidenza().toString());
        base.put("fattispecie", inc.getQualificazioni().stream()
                .map(q -> q.getFattispecie().getCodice()).toList());
        LocalDateTime adesso = LocalDateTime.now(orologio);
        for (Documento d : inc.getDocumenti()) {
            d.nuovaVersione(json.writeValueAsString(base), adesso);
        }
    }

    /** Salva il contenuto modificato dall'operatore come nuova versione della bozza. */
    public DocumentoDto salvaBozza(Long id, JsonNode contenuto) {
        if (contenuto == null || !contenuto.isObject()) {
            throw new IllegalArgumentException("Il contenuto deve essere un oggetto JSON");
        }
        Documento d = trova(id);
        d.nuovaVersione(contenuto.toString(), LocalDateTime.now(orologio));
        return DocumentoDto.da(d, json);
    }

    @Transactional(readOnly = true)
    public DocumentoDto leggi(Long id) {
        return DocumentoDto.da(trova(id), json);
    }

    private Documento trova(Long id) {
        return documenti.findById(id).orElseThrow(() -> new NoSuchElementException("Documento non trovato: " + id));
    }

    /** Il documento con il contenuto dell'ultima versione e l'elenco delle versioni. */
    public record DocumentoDto(Long id, Long incidenteId, String tipo, String stato, LocalDateTime scadenza,
                               JsonNode contenuto, List<Versione> versioni) {

        public record Versione(int numero, LocalDateTime creataIl, LocalDateTime inviataIl) {
        }

        static DocumentoDto da(Documento d, JsonMapper json) {
            VersioneDocumento ultima = d.ultimaVersione();
            return new DocumentoDto(d.getId(), d.getIncidente().getId(), d.getTipo().name(), d.getStato().name(),
                    d.getScadenza(), ultima == null ? null : json.readTree(ultima.getContenutoJson()),
                    d.getVersioni().stream()
                            .map(v -> new Versione(v.getNumero(), v.getCreataIl(), v.getInviataIl())).toList());
        }
    }
}
