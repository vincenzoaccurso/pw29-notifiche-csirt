package it.pw29.notifiche.incidente;

import it.pw29.notifiche.audit.AuditService;
import it.pw29.notifiche.soglie.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.*;

/** Apertura e consultazione dei fascicoli di incidente. */
@Service
@Transactional
public class IncidenteService {

    private final IncidenteRepository incidenti;
    private final EnteRepository enti;
    private final ServizioCriticoRepository servizi;
    private final FattispecieRepository fattispecie;
    private final ValutazioneService valutazione;
    private final DocumentoService bozze;
    private final AuditService audit;
    private final Clock orologio;

    public IncidenteService(IncidenteRepository incidenti, EnteRepository enti, ServizioCriticoRepository servizi,
                            FattispecieRepository fattispecie, ValutazioneService valutazione,
                            DocumentoService bozze, AuditService audit, Clock orologio) {
        this.incidenti = incidenti;
        this.enti = enti;
        this.servizi = servizi;
        this.fattispecie = fattispecie;
        this.valutazione = valutazione;
        this.bozze = bozze;
        this.audit = audit;
        this.orologio = orologio;
    }

    /**
     * Registra un evento, lo valuta con le regole di soglia e, se e' significativo,
     * apre i tre adempimenti con le rispettive scadenze.
     */
    public Incidente apri(String codiceServizio, String titolo, String descrizione,
                          LocalDateTime dataEvidenza, Map<String, BigDecimal> misure) {
        Ente ente = enti.findByNome("Comune di Mediolano").orElseThrow();
        ServizioCritico servizio = servizi.findByEnteAndCodice(ente, codiceServizio)
                .orElseThrow(() -> new IllegalArgumentException("Servizio sconosciuto: " + codiceServizio));
        LocalDateTime adesso = LocalDateTime.now(orologio);
        if (dataEvidenza.isAfter(adesso)) {
            throw new IllegalArgumentException("La data di evidenza non puo' essere nel futuro");
        }

        Incidente inc = new Incidente(ente, servizio, titolo, descrizione, dataEvidenza, adesso);
        misure.forEach((p, v) -> inc.aggiungiMisura(new MisuraIncidente(inc, p, v)));

        ValutazioneService.Esito esito = valutazione.valuta(ente.getTipoSoggetto(), codiceServizio, misure);
        if (esito.significativo()) {
            inc.avviaNotifica();
            int numero = 1;
            Set<String> giaQualificate = new HashSet<>();
            for (ValutazioneService.RegolaAttivata r : esito.regoleAttivate()) {
                if (giaQualificate.add(r.fattispecie())) {
                    inc.aggiungiQualificazione(new Qualificazione(inc, numero++,
                            fattispecie.findById(r.fattispecie()).orElseThrow(), r.regola(), adesso,
                            "Qualificazione automatica: " + r.descrizione()));
                }
            }
            inc.aggiungiDocumento(new Documento(inc, Documento.Tipo.PRE_NOTIFICA, Scadenze.preNotifica(dataEvidenza)));
            inc.aggiungiDocumento(new Documento(inc, Documento.Tipo.NOTIFICA, Scadenze.notifica(dataEvidenza)));
            inc.aggiungiDocumento(new Documento(inc, Documento.Tipo.RELAZIONE_FINALE, null));
            bozze.precompila(inc);
        }
        Incidente salvato = incidenti.save(inc);
        audit.registra("APERTURA", salvato.getId(), null, "Servizio " + codiceServizio + ", misure " + misure
                + (esito.significativo() ? ", significativo: " + salvato.fattispecieCorrenti() : ", sotto soglia"));
        return salvato;
    }

    /**
     * Riclassificazione (RF7): dopo la notifica l'incidente puo' cambiare fattispecie.
     * Le qualificazioni precedenti restano nello storico; i documenti gia' inviati NON cambiano;
     * la relazione finale, se ancora in bozza, riceve le nuove fattispecie.
     */
    public Incidente riclassifica(Long id, List<String> nuoveFattispecie, String motivo) {
        Incidente inc = incidenti.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Incidente non trovato: " + id));
        Documento notifica = inc.documento(Documento.Tipo.NOTIFICA);
        if (notifica == null || notifica.getStato() != Documento.Stato.INVIATO) {
            throw new IllegalStateException("La riclassificazione e' prevista dopo l'invio della notifica");
        }
        if (inc.getStato() == Incidente.Stato.CHIUSO) {
            throw new IllegalStateException("L'incidente e' chiuso: la relazione finale e' gia' stata inviata");
        }
        if (nuoveFattispecie == null || nuoveFattispecie.isEmpty()) {
            throw new IllegalArgumentException("Indicare almeno una fattispecie");
        }
        LocalDateTime adesso = LocalDateTime.now(orologio);
        List<String> prima = inc.fattispecieCorrenti();
        inc.getQualificazioni().forEach(Qualificazione::superata);
        int numero = inc.getQualificazioni().size() + 1;
        for (String codice : new LinkedHashSet<>(nuoveFattispecie)) {
            Fattispecie f = fattispecie.findById(codice)
                    .orElseThrow(() -> new IllegalArgumentException("Fattispecie sconosciuta: " + codice));
            if (f.isSoloEssenziali() && inc.getEnte().getTipoSoggetto() != Ente.TipoSoggetto.ESSENZIALE) {
                throw new IllegalArgumentException(codice + " vale solo per i soggetti essenziali");
            }
            inc.aggiungiQualificazione(new Qualificazione(inc, numero++, f, null, adesso, "Riclassificazione: " + motivo));
        }
        bozze.aggiornaFattispecie(inc);
        audit.registra("RICLASSIFICAZIONE", id, null, prima + " -> " + inc.fattispecieCorrenti() + ". Motivo: " + motivo);
        return inc;
    }

    @Transactional(readOnly = true)
    public FascicoloDto fascicolo(Long id) {
        LocalDateTime adesso = LocalDateTime.now(orologio);
        return incidenti.findById(id).map(i -> FascicoloDto.da(i, adesso))
                .orElseThrow(() -> new NoSuchElementException("Incidente non trovato: " + id));
    }

    @Transactional(readOnly = true)
    public List<FascicoloDto> elenco() {
        LocalDateTime adesso = LocalDateTime.now(orologio);
        return incidenti.findAllByOrderByDataEvidenzaDesc().stream().map(i -> FascicoloDto.da(i, adesso)).toList();
    }
}
