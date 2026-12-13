package it.pw29.notifiche.tassonomia;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

/** Logica di lettura della tassonomia: versione attiva, elenco dei valori, conteggio. */
@Service
@Transactional(readOnly = true)
public class TassonomiaService {

    private final TcVersioneRepository versioni;
    private final TcValoreRepository valori;

    public TassonomiaService(TcVersioneRepository versioni, TcValoreRepository valori) {
        this.versioni = versioni;
        this.valori = valori;
    }

    public TcVersione versioneAttiva() {
        return versioni.findByAttivaTrue()
                .orElseThrow(() -> new NoSuchElementException("Nessuna versione della tassonomia attiva"));
    }

    public ConteggioTassonomia conteggio(String versione) {
        return versioni.conteggio(versione)
                .orElseThrow(() -> new NoSuchElementException("Versione non trovata: " + versione));
    }

    public List<ValoreDto> valori(String versione) {
        return valori.findByVersioneCodiceOrderById(versione).stream().map(ValoreDto::da).toList();
    }
    public List<ValoreDto> cerca(String testo) {
        return valori.findByNomeContainingIgnoreCase(testo).stream().map(ValoreDto::da).toList();
    }
    /** Vista semplificata di un valore, pronta per il JSON dell'API. */
    public record ValoreDto(String codice, String nome, String macrocategoria, String predicato,
                            String sottoPredicato, String sezione, String descrizione) {
        static ValoreDto da(TcValore v) {
            return new ValoreDto(v.getCodice(), v.getNome(),
                    v.getPredicato().getMacrocategoria().getNome(),
                    v.getPredicato().getNome(),
                    v.getSottoPredicato() == null ? null : v.getSottoPredicato().getNome(),
                    v.getSezione(), v.getDescrizione());
        }
    }
}
