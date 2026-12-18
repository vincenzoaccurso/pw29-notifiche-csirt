package it.pw29.notifiche.ia;

import it.pw29.notifiche.soglie.Ente;
import it.pw29.notifiche.soglie.Fattispecie;
import it.pw29.notifiche.soglie.FattispecieRepository;
import it.pw29.notifiche.tassonomia.TcValore;
import it.pw29.notifiche.tassonomia.TcValoreRepository;
import it.pw29.notifiche.tassonomia.TcVersioneRepository;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * I codici che l'assistente puo' proporre: i valori della tassonomia ACN della versione attiva
 * e le fattispecie previste per il tipo di soggetto (IS-4 solo per i soggetti essenziali).
 * Qualsiasi proposta fuori da questo elenco viene scartata.
 */
@Component
public class CatalogoCodici {

    private final TcVersioneRepository versioni;
    private final TcValoreRepository valori;
    private final FattispecieRepository fattispecie;

    public CatalogoCodici(TcVersioneRepository versioni, TcValoreRepository valori,
                          FattispecieRepository fattispecie) {
        this.versioni = versioni;
        this.valori = valori;
        this.fattispecie = fattispecie;
    }

    public Map<String, String> per(Ente ente) {
        Map<String, String> catalogo = new LinkedHashMap<>();
        boolean essenziale = ente.getTipoSoggetto() == Ente.TipoSoggetto.ESSENZIALE;
        for (Fattispecie f : fattispecie.findAll()) {
            if (!f.isSoloEssenziali() || essenziale) {
                catalogo.put(f.getCodice(), f.getDescrizione());
            }
        }
        versioni.findByAttivaTrue().ifPresent(v -> {
            for (TcValore x : valori.findByVersioneCodiceOrderById(v.getCodice())) {
                catalogo.put(x.getCodice(), x.getPredicato().getNome() + ": " + x.getNome());
            }
        });
        return catalogo;
    }
}
