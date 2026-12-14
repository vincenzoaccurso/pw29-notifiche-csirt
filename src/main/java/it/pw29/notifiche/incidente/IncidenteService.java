package it.pw29.notifiche.incidente;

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
    private final Clock orologio;

    public IncidenteService(IncidenteRepository incidenti, EnteRepository enti, ServizioCriticoRepository servizi,
                            FattispecieRepository fattispecie, ValutazioneService valutazione,
                            DocumentoService bozze, Clock orologio) {
        this.incidenti = incidenti;
        this.enti = enti;
        this.servizi = servizi;
        this.fattispecie = fattispecie;
        this.valutazione = valutazione;
        this.bozze = bozze;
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
        return incidenti.save(inc);
    }

    @Transactional(readOnly = true)
    public FascicoloDto fascicolo(Long id) {
        return incidenti.findById(id).map(FascicoloDto::da)
                .orElseThrow(() -> new NoSuchElementException("Incidente non trovato: " + id));
    }

    @Transactional(readOnly = true)
    public List<FascicoloDto> elenco() {
        return incidenti.findAllByOrderByDataEvidenzaDesc().stream().map(FascicoloDto::da).toList();
    }
}
