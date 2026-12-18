package it.pw29.notifiche.penale;

import it.pw29.notifiche.audit.AuditService;
import it.pw29.notifiche.incidente.Incidente;
import it.pw29.notifiche.incidente.IncidenteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

/** RF9: valutazione della rilevanza penale e traccia della segnalazione. */
@Service
@Transactional
public class PenaleService {

    private final IncidenteRepository incidenti;
    private final ValutazionePenaleRepository valutazioni;
    private final SegnalazionePgRepository segnalazioni;
    private final AuditService audit;
    private final Clock orologio;

    public PenaleService(IncidenteRepository incidenti, ValutazionePenaleRepository valutazioni,
                         SegnalazionePgRepository segnalazioni, AuditService audit, Clock orologio) {
        this.incidenti = incidenti;
        this.valutazioni = valutazioni;
        this.segnalazioni = segnalazioni;
        this.audit = audit;
        this.orologio = orologio;
    }

    /**
     * Registra una valutazione. Le ipotesi di reato le calcola l'applicazione dagli indicatori;
     * l'esito lo decide la persona e va sempre motivato.
     */
    public ValutazionePenale valuta(Long incidenteId, List<Indicatore> indicatori, boolean interessePubblico,
                                    ValutazionePenale.Esito esito, String motivazione) {
        Incidente inc = trova(incidenteId);
        if (motivazione == null || motivazione.isBlank()) {
            throw new IllegalArgumentException("La motivazione e' obbligatoria");
        }
        List<Indicatore> presenti = indicatori == null ? List.of() : indicatori.stream().distinct().toList();
        if (esito == ValutazionePenale.Esito.DA_SEGNALARE && presenti.isEmpty()) {
            throw new IllegalArgumentException("Per segnalare serve almeno un indicatore di rilevanza penale");
        }
        List<String> ipotesi = Indicatore.ipotesi(presenti, interessePubblico);
        int numero = valutazioni.findByIncidenteIdOrderByNumero(incidenteId).size() + 1;
        ValutazionePenale v = valutazioni.save(new ValutazionePenale(inc, numero, LocalDateTime.now(orologio),
                AuditService.utenteCollegato(),
                presenti.stream().map(Enum::name).collect(Collectors.joining(",")),
                interessePubblico, String.join("; ", ipotesi), esito, motivazione));
        audit.registra("VALUTAZIONE_PENALE", incidenteId, null, "n. " + numero + ": " + esito + " - " + ipotesi);
        return v;
    }

    /** Registra gli estremi della segnalazione: e' possibile solo se l'ultima valutazione dice di segnalare. */
    public SegnalazionePg registraSegnalazione(Long incidenteId, LocalDateTime dataInvio, String destinatario,
                                               String riferimento, String note) {
        Incidente inc = trova(incidenteId);
        List<ValutazionePenale> storico = valutazioni.findByIncidenteIdOrderByNumero(incidenteId);
        if (storico.isEmpty() || storico.getLast().getEsito() != ValutazionePenale.Esito.DA_SEGNALARE) {
            throw new IllegalStateException("Prima serve una valutazione con esito DA_SEGNALARE");
        }
        LocalDateTime adesso = LocalDateTime.now(orologio);
        if (dataInvio.isAfter(adesso)) {
            throw new IllegalArgumentException("La data di invio non puo' essere nel futuro");
        }
        SegnalazionePg s = segnalazioni.save(new SegnalazionePg(inc, storico.getLast(), dataInvio, destinatario,
                riferimento, note, AuditService.utenteCollegato(), adesso));
        audit.registra("SEGNALAZIONE_PG", incidenteId, null, "A " + destinatario + ", prot. " + riferimento);
        return s;
    }

    @Transactional(readOnly = true)
    public Quadro quadro(Long incidenteId) {
        trova(incidenteId);
        return new Quadro(
                Arrays.stream(Indicatore.values()).map(i -> new Quadro.Domanda(i.name(), i.getDomanda(),
                        i.articolo(false), i.articolo(true))).toList(),
                valutazioni.findByIncidenteIdOrderByNumero(incidenteId).stream().map(v -> new Quadro.Valutazione(
                        v.getId(), v.getNumero(), v.getData(), v.getUtente(),
                        v.getIndicatori().isEmpty() ? List.of() : List.of(v.getIndicatori().split(",")),
                        v.isInteressePubblico(), v.getIpotesi(), v.getEsito().name(), v.getMotivazione())).toList(),
                segnalazioni.findByIncidenteIdOrderById(incidenteId).stream().map(s -> new Quadro.Segnalazione(
                        s.getDataInvio(), s.getDestinatario(), s.getRiferimento(), s.getNote(), s.getUtente(),
                        s.getValutazione().getNumero())).toList());
    }

    private Incidente trova(Long id) {
        return incidenti.findById(id).orElseThrow(() -> new NoSuchElementException("Incidente non trovato: " + id));
    }

    /** Tutto quello che la pagina mostra nella sezione "Rilevanza penale". */
    public record Quadro(List<Domanda> domande, List<Valutazione> valutazioni, List<Segnalazione> segnalazioni) {

        public record Domanda(String codice, String domanda, String articolo, String articoloInteressePubblico) {
        }

        public record Valutazione(Long id, int numero, LocalDateTime data, String utente, List<String> indicatori,
                                  boolean interessePubblico, String ipotesi, String esito, String motivazione) {
        }

        public record Segnalazione(LocalDateTime dataInvio, String destinatario, String riferimento, String note,
                                   String utente, int valutazione) {
        }
    }
}
