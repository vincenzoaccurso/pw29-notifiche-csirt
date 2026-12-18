package it.pw29.notifiche.incidente;

import it.pw29.notifiche.audit.AuditService;
import it.pw29.notifiche.tassonomia.TcVersioneRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * I tre documenti per il CSIRT: precompilazione, bozze a versioni, controllo, invio con impronta,
 * verifica dell'integrita' ed esportazione.
 */
@Service
@Transactional
public class DocumentoService {

    private final DocumentoRepository documenti;
    private final ValidatoreDocumento validatore;
    private final TcVersioneRepository versioniTassonomia;
    private final AuditService audit;
    private final JsonMapper json;
    private final Clock orologio;

    public DocumentoService(DocumentoRepository documenti, ValidatoreDocumento validatore,
                            TcVersioneRepository versioniTassonomia, AuditService audit,
                            JsonMapper json, Clock orologio) {
        this.documenti = documenti;
        this.validatore = validatore;
        this.versioniTassonomia = versioniTassonomia;
        this.audit = audit;
        this.json = json;
        this.orologio = orologio;
    }

    /**
     * Versione 1 di ogni documento: tutti i campi previsti dalla matrice, con gia' scritti
     * i dati noti dell'incidente (RF2, riuso dei dati). Gli altri restano vuoti da compilare.
     */
    public void precompila(Incidente inc) {
        LocalDateTime adesso = adesso();
        for (Documento d : inc.getDocumenti()) {
            ObjectNode c = json.createObjectNode();
            for (CampoDocumento campo : MatriceCampi.campiPer(d.getTipo())) {
                switch (campo.tipo()) {
                    case SI_NO -> c.putNull(campo.nome());
                    case FATTISPECIE, LISTA_CODICI_TC -> c.putArray(campo.nome());
                    default -> c.put(campo.nome(), "");
                }
            }
            c.put("ente", inc.getEnte().getNome());
            c.put("servizio", inc.getServizio().getCodice() + " - " + inc.getServizio().getNome());
            c.put("titolo", inc.getTitolo());
            c.put("descrizione", inc.getDescrizione());
            c.put("dataEvidenza", inc.getDataEvidenza().toString());
            inc.fattispecieCorrenti().forEach(c.withArray("fattispecie")::add);
            d.nuovaVersione(c.toString(), adesso);
        }
    }

    /** Salva il contenuto modificato dall'operatore come nuova versione della bozza. */
    public DocumentoDto salvaBozza(Long id, JsonNode contenuto) {
        if (contenuto == null || !contenuto.isObject()) {
            throw new IllegalArgumentException("Il contenuto deve essere un oggetto JSON");
        }
        Documento d = trova(id);
        VersioneDocumento v = d.nuovaVersione(contenuto.toString(), adesso());
        audit.registra("SALVATAGGIO_BOZZA", d.getIncidente().getId(), d.getId(),
                d.getTipo() + " versione " + v.getNumero());
        return dto(d);
    }

    /**
     * Invio (RF6). Prima controlla l'ordine (pre-notifica, poi notifica, poi relazione finale)
     * e i campi obbligatori; poi blocca l'ultima versione con l'impronta SHA-256.
     */
    public DocumentoDto invia(Long id) {
        Documento d = trova(id);
        Incidente inc = d.getIncidente();
        Documento precedente = switch (d.getTipo()) {
            case PRE_NOTIFICA -> null;
            case NOTIFICA -> inc.documento(Documento.Tipo.PRE_NOTIFICA);
            case RELAZIONE_FINALE -> inc.documento(Documento.Tipo.NOTIFICA);
        };
        if (precedente != null && precedente.getStato() != Documento.Stato.INVIATO) {
            throw new IllegalStateException("Prima va inviato il documento " + precedente.getTipo());
        }
        List<String> errori = validatore.errori(d.getTipo(), contenuto(d.ultimaVersione()));
        if (!errori.isEmpty()) {
            audit.registra("INVIO_RIFIUTATO", inc.getId(), d.getId(), errori.size() + " errori");
            throw new DocumentoNonValidoException(errori);
        }

        LocalDateTime adesso = adesso();
        VersioneDocumento inviata = d.invia(adesso, impronta(d.ultimaVersione().getContenutoJson()));
        audit.registra("INVIO", inc.getId(), d.getId(), d.getTipo() + " versione " + inviata.getNumero()
                + ", SHA-256 " + inviata.getHashSha256());

        switch (d.getTipo()) {
            case PRE_NOTIFICA -> riusa(d, inc.documento(Documento.Tipo.NOTIFICA), adesso);
            case NOTIFICA -> {
                Documento finale = inc.documento(Documento.Tipo.RELAZIONE_FINALE);
                finale.fissaScadenza(Scadenze.relazioneFinale(adesso));
                riusa(d, finale, adesso);
            }
            case RELAZIONE_FINALE -> inc.chiudi();
        }
        return dto(d);
    }

    /** Ricalcola l'impronta della versione inviata e la confronta con quella salvata all'invio. */
    @Transactional(readOnly = true)
    public Verifica verifica(Long id) {
        VersioneDocumento v = trova(id).versioneInviata();
        if (v == null) {
            throw new IllegalStateException("Il documento non e' ancora stato inviato");
        }
        String ricalcolata = impronta(v.getContenutoJson());
        return new Verifica(v.getHashSha256(), ricalcolata, ricalcolata.equals(v.getHashSha256()));
    }

    /** Dopo una riclassificazione, la relazione finale (se ancora in bozza) riporta le nuove fattispecie. */
    void aggiornaFattispecie(Incidente inc) {
        Documento finale = inc.documento(Documento.Tipo.RELAZIONE_FINALE);
        if (finale == null || finale.getStato() != Documento.Stato.BOZZA) return;
        ObjectNode c = (ObjectNode) contenuto(finale.ultimaVersione());
        c.putArray("fattispecie");
        inc.fattispecieCorrenti().forEach(c.withArray("fattispecie")::add);
        finale.nuovaVersione(c.toString(), adesso());
    }

    @Transactional(readOnly = true)
    public DocumentoDto leggi(Long id) {
        return dto(trova(id));
    }

    @Transactional(readOnly = true)
    public Esportazione esporta(Long id) {
        Documento d = trova(id);
        VersioneDocumento v = d.versioneInviata() != null ? d.versioneInviata() : d.ultimaVersione();
        return new Esportazione("PW29-CSIRT/1", d.getTipo().name(), d.getIncidente().getEnte().getNome(),
                d.getIncidente().getId(), d.getStato().name(), v.getNumero(), v.getInviataIl(), v.getHashSha256(),
                versioniTassonomia.findByAttivaTrue().orElseThrow().getCodice(), contenuto(v));
    }

    /** Copia nel documento successivo i campi gia' compilati che li' sono ancora vuoti. */
    private void riusa(Documento da, Documento verso, LocalDateTime adesso) {
        if (verso == null || verso.getStato() != Documento.Stato.BOZZA) return;
        JsonNode sorgente = contenuto(da.versioneInviata());
        ObjectNode destinazione = (ObjectNode) contenuto(verso.ultimaVersione());
        boolean cambiato = false;
        for (CampoDocumento campo : MatriceCampi.campiPer(verso.getTipo())) {
            JsonNode attuale = destinazione.get(campo.nome());
            JsonNode nuovo = sorgente.get(campo.nome());
            if (vuoto(attuale) && !vuoto(nuovo)) {
                destinazione.set(campo.nome(), nuovo);
                cambiato = true;
            }
        }
        if (cambiato) {
            verso.nuovaVersione(destinazione.toString(), adesso);
        }
    }

    private static boolean vuoto(JsonNode v) {
        return v == null || v.isNull() || (v.isString() && v.asString().isBlank()) || (v.isArray() && v.isEmpty());
    }

    static String impronta(String testo) {
        try {
            byte[] h = MessageDigest.getInstance("SHA-256").digest(testo.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(h);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private JsonNode contenuto(VersioneDocumento v) {
        return v == null ? null : json.readTree(v.getContenutoJson());
    }

    private Documento trova(Long id) {
        return documenti.findById(id).orElseThrow(() -> new NoSuchElementException("Documento non trovato: " + id));
    }

    private LocalDateTime adesso() {
        return LocalDateTime.now(orologio);
    }

    private DocumentoDto dto(Documento d) {
        VersioneDocumento ultima = d.ultimaVersione();
        JsonNode contenuto = contenuto(ultima);
        List<String> errori = d.getStato() == Documento.Stato.BOZZA ? validatore.errori(d.getTipo(), contenuto) : List.of();
        return new DocumentoDto(d.getId(), d.getIncidente().getId(), d.getTipo().name(), d.getStato().name(),
                d.getScadenza(), d.inRitardo(adesso()), contenuto, errori,
                MatriceCampi.campiPer(d.getTipo()).stream()
                        .map(c -> new DocumentoDto.Campo(c.nome(), c.etichetta(), c.tipo().name(), c.prefissoTc(),
                                c.obbligatorio(d.getTipo()))).toList(),
                d.getVersioni().stream().map(v -> new DocumentoDto.Versione(v.getNumero(), v.getCreataIl(),
                        v.getInviataIl(), v.getHashSha256())).toList());
    }

    /**
     * Il documento con il contenuto dell'ultima versione, gli errori che ne impediscono l'invio,
     * i campi previsti e l'elenco delle versioni.
     */
    public record DocumentoDto(Long id, Long incidenteId, String tipo, String stato, LocalDateTime scadenza,
                               boolean inRitardo, JsonNode contenuto, List<String> erroriPerInvio,
                               List<Campo> campi, List<Versione> versioni) {

        public record Campo(String nome, String etichetta, String tipo, String prefissoTc, boolean obbligatorio) {
        }

        public record Versione(int numero, LocalDateTime creataIl, LocalDateTime inviataIl, String sha256) {
        }
    }

    public record Verifica(String improntaSalvata, String improntaRicalcolata, boolean integro) {
    }

    /** Il documento come viene esportato in JSON (e, impaginato, in PDF). */
    public record Esportazione(String formato, String tipo, String ente, Long incidenteId, String stato,
                               int versione, LocalDateTime inviataIl, String sha256, String versioneTassonomia,
                               JsonNode contenuto) {
    }
}
