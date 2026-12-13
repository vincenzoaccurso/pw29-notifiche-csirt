package it.pw29.notifiche.soglie;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Motore di valutazione della significativita' (RF1).
 * Confronta le misure di un evento con le regole salvate nel database.
 */
@Service
@Transactional(readOnly = true)
public class ValutazioneService {

    private final RegolaSogliaRepository regole;

    public ValutazioneService(RegolaSogliaRepository regole) {
        this.regole = regole;
    }

    /**
     * @param tipoSoggetto  ESSENZIALE o IMPORTANTE: le fattispecie "solo essenziali" (IS-4) valgono solo per i primi
     * @param codiceServizio servizio colpito (S1, S2, S3)
     * @param misure        valori rilevati, es. {"fermo_min": 31}
     */
    public Esito valuta(Ente.TipoSoggetto tipoSoggetto, String codiceServizio, Map<String, BigDecimal> misure) {
        List<RegolaAttivata> attivate = regole.findByAttivaTrueOrderByCodice().stream()
                .filter(r -> r.siApplicaA(codiceServizio))
                .filter(r -> !r.getFattispecie().isSoloEssenziali() || tipoSoggetto == Ente.TipoSoggetto.ESSENZIALE)
                .filter(r -> r.verificata(misure))
                .map(r -> new RegolaAttivata(r.getCodice(), r.getFattispecie().getCodice(), r.getDescrizione()))
                .toList();
        return new Esito(!attivate.isEmpty(), attivate);
    }

    /** Risultato: se l'incidente e' significativo e quali regole lo rendono tale. */
    public record Esito(boolean significativo, List<RegolaAttivata> regoleAttivate) {
    }

    public record RegolaAttivata(String regola, String fattispecie, String descrizione) {
    }
}
