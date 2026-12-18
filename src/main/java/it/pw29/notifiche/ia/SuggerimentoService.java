package it.pw29.notifiche.ia;

import it.pw29.notifiche.audit.AuditService;
import it.pw29.notifiche.incidente.CampoDocumento;
import it.pw29.notifiche.incidente.Documento;
import it.pw29.notifiche.incidente.DocumentoService;
import it.pw29.notifiche.incidente.Incidente;
import it.pw29.notifiche.incidente.IncidenteRepository;
import it.pw29.notifiche.incidente.MatriceCampi;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Stream;

/**
 * RF11: assistente di classificazione con conferma umana obbligatoria.
 * 1) prende il testo dell'incidente e toglie i dati personali;
 * 2) il motore scelto propone dei codici, ognuno con il motivo;
 * 3) si tengono solo i codici esistenti (tassonomia attiva, fattispecie del soggetto);
 * 4) tutto viene registrato; il documento NON cambia finche' una persona non accetta.
 */
@Service
@Transactional
public class SuggerimentoService {

    private final IncidenteRepository incidenti;
    private final SuggerimentoIaRepository suggerimenti;
    private final List<AssistenteClassificazione> motori;
    private final CatalogoCodici catalogo;
    private final DocumentoService documenti;
    private final AuditService audit;
    private final JsonMapper json;
    private final Clock orologio;

    public SuggerimentoService(IncidenteRepository incidenti, SuggerimentoIaRepository suggerimenti,
                               List<AssistenteClassificazione> motori, CatalogoCodici catalogo,
                               DocumentoService documenti, AuditService audit, JsonMapper json, Clock orologio) {
        this.incidenti = incidenti;
        this.suggerimenti = suggerimenti;
        this.motori = motori;
        this.catalogo = catalogo;
        this.documenti = documenti;
        this.audit = audit;
        this.json = json;
        this.orologio = orologio;
    }

    public record Motore(String nome, boolean disponibile) {
    }

    public record SuggerimentoDto(Long id, Long incidenteId, Long documentoId, String tipoDocumento,
                                  LocalDateTime creatoIl, String richiestoDa, String motore, String testoAnalizzato,
                                  int datiMascherati, List<Proposta> proposte, String stato, String decisoDa,
                                  LocalDateTime decisoIl, List<String> codiciAccettati) {
    }

    public List<Motore> motori() {
        return motori.stream().map(m -> new Motore(m.motore(), m.disponibile())).toList();
    }

    /** Chiede un suggerimento per il documento in bozza (notifica, oppure relazione finale). */
    public SuggerimentoDto richiedi(Long incidenteId, String nomeMotore) {
        Incidente inc = trova(incidenteId);
        AssistenteClassificazione motore = motori.stream()
                .filter(m -> m.motore().equalsIgnoreCase(nomeMotore == null ? "LOCALE" : nomeMotore))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Motore sconosciuto: " + nomeMotore));
        if (!motore.disponibile()) {
            throw new IllegalStateException("Il motore " + motore.motore() + " non e' attivo");
        }
        Documento doc = documentoDaClassificare(inc);
        Pseudonimizzatore.Risultato testo = Pseudonimizzatore.pseudonimizza(testoDa(inc, doc));
        Map<String, String> ammessi = catalogo.per(inc.getEnte());

        Map<String, Proposta> valide = new LinkedHashMap<>();
        for (Proposta p : motore.suggerisci(testo.testo(), ammessi)) {
            String codice = p.codice() == null ? "" : p.codice().trim().toUpperCase(Locale.ROOT);
            if (ammessi.containsKey(codice)) { // i codici inventati o non previsti si scartano
                valide.putIfAbsent(codice, new Proposta(codice, ammessi.get(codice), p.motivo()));
            }
        }
        SuggerimentoIa s = suggerimenti.save(new SuggerimentoIa(inc, doc, adesso(),
                AuditService.utenteCollegato(), motore.motore(), testo.testo(), testo.sostituzioni(),
                json.writeValueAsString(new ArrayList<>(valide.values()))));
        audit.registra("SUGGERIMENTO_IA", inc.getId(), doc.getId(), motore.motore() + ": "
                + valide.size() + " codici proposti, " + testo.sostituzioni() + " dati personali mascherati");
        return dto(s);
    }

    /**
     * La persona decide. Se accetta, i codici scelti (solo tra quelli proposti) vanno nei campi
     * del documento in bozza come nuova versione. Le fattispecie IS non si applicano da qui:
     * si decidono con la valutazione delle soglie.
     */
    public SuggerimentoDto decidi(Long id, boolean accetta, List<String> codici) {
        SuggerimentoIa s = suggerimenti.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Suggerimento " + id + " non trovato"));
        List<String> scelti = codici == null ? List.of() : codici.stream().distinct().toList();
        if (accetta) {
            Set<String> proposti = new HashSet<>(proposte(s).stream().map(Proposta::codice).toList());
            if (scelti.isEmpty()) {
                throw new IllegalArgumentException("Scegliere almeno un codice da applicare");
            }
            for (String c : scelti) {
                if (!proposti.contains(c)) {
                    throw new IllegalArgumentException("Il codice " + c + " non era tra quelli proposti");
                }
                if (c.startsWith("IS-")) {
                    throw new IllegalArgumentException("La fattispecie " + c
                            + " si decide con la valutazione delle soglie, non dall'assistente");
                }
            }
            Documento doc = s.getDocumento();
            if (doc.getStato() != Documento.Stato.BOZZA) {
                throw new IllegalStateException("Il documento e' gia' stato inviato: non si puo' modificare");
            }
            documenti.salvaBozza(doc.getId(), applica(doc, scelti));
        }
        s.decidi(accetta, String.join(",", scelti), AuditService.utenteCollegato(), adesso());
        audit.registra(accetta ? "SUGGERIMENTO_IA_ACCETTATO" : "SUGGERIMENTO_IA_RIFIUTATO",
                s.getIncidente().getId(), s.getDocumento().getId(),
                accetta ? "Codici applicati: " + String.join(", ", scelti) : "Nessun codice applicato");
        return dto(s);
    }

    @Transactional(readOnly = true)
    public List<SuggerimentoDto> elenco(Long incidenteId) {
        trova(incidenteId);
        return suggerimenti.findByIncidenteIdOrderById(incidenteId).stream().map(this::dto).toList();
    }

    /** Ogni codice va nel campo con il suo prefisso (es. BC:SE_ -> gravita); gli altri in "classificazione". */
    private ObjectNode applica(Documento doc, List<String> codici) {
        ObjectNode c = (ObjectNode) json.readTree(doc.ultimaVersione().getContenutoJson());
        List<CampoDocumento> campi = MatriceCampi.campiPer(doc.getTipo());
        for (String codice : codici) {
            CampoDocumento campo = campi.stream()
                    .filter(x -> !x.prefissoTc().isEmpty() && codice.startsWith(x.prefissoTc()))
                    .findFirst()
                    .orElse(campi.stream().filter(x -> x.nome().equals("classificazione")).findFirst().orElseThrow());
            if (campo.tipo() == CampoDocumento.Tipo.CODICE_TC) {
                c.put(campo.nome(), codice);
            } else {
                ArrayNode lista = c.withArray(campo.nome());
                boolean presente = false;
                for (JsonNode n : lista) {
                    presente |= codice.equals(n.asString());
                }
                if (!presente) {
                    lista.add(codice);
                }
            }
        }
        return c;
    }

    private static Documento documentoDaClassificare(Incidente inc) {
        return Stream.of(Documento.Tipo.NOTIFICA, Documento.Tipo.RELAZIONE_FINALE)
                .map(inc::documento)
                .filter(d -> d != null && d.getStato() == Documento.Stato.BOZZA)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Nessun documento da classificare in bozza"));
    }

    /** Il testo da analizzare: titolo e descrizione dell'incidente piu' i campi descrittivi della bozza. */
    private String testoDa(Incidente inc, Documento doc) {
        StringBuilder sb = new StringBuilder(inc.getTitolo()).append(". ").append(inc.getDescrizione());
        JsonNode c = json.readTree(doc.ultimaVersione().getContenutoJson());
        for (String campo : List.of("descrizione", "descrizioneDettagliata", "indicatoriCompromissione")) {
            String valore = c.path(campo).asString("");
            if (!valore.isBlank() && !valore.equals(inc.getDescrizione())) {
                sb.append("\n").append(valore);
            }
        }
        return sb.toString();
    }

    private List<Proposta> proposte(SuggerimentoIa s) {
        return json.readValue(s.getProposteJson(), new TypeReference<List<Proposta>>() { });
    }

    private SuggerimentoDto dto(SuggerimentoIa s) {
        List<String> accettati = s.getCodiciAccettati() == null || s.getCodiciAccettati().isBlank()
                ? List.of() : List.of(s.getCodiciAccettati().split(","));
        return new SuggerimentoDto(s.getId(), s.getIncidente().getId(), s.getDocumento().getId(),
                s.getDocumento().getTipo().name(), s.getCreatoIl(), s.getRichiestoDa(), s.getMotore(),
                s.getTestoAnalizzato(), s.getDatiMascherati(), proposte(s), s.getStato().name(),
                s.getDecisoDa(), s.getDecisoIl(), accettati);
    }

    private Incidente trova(Long id) {
        return incidenti.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Incidente " + id + " non trovato"));
    }

    private LocalDateTime adesso() {
        return LocalDateTime.now(orologio);
    }
}
