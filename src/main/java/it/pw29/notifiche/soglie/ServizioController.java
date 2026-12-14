package it.pw29.notifiche.soglie;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.TreeSet;

/**
 * Servizi critici del Comune, ciascuno con i parametri che le sue regole controllano.
 * La pagina web usa questo elenco per mostrare i campi giusti: se cambia una regola nel
 * database, cambia anche il modulo, senza toccare l'HTML.
 */
@RestController
public class ServizioController {

    private final EnteRepository enti;
    private final ServizioCriticoRepository servizi;
    private final RegolaSogliaRepository regole;

    public ServizioController(EnteRepository enti, ServizioCriticoRepository servizi, RegolaSogliaRepository regole) {
        this.enti = enti;
        this.servizi = servizi;
        this.regole = regole;
    }

    public record ServizioDto(String codice, String nome, List<String> parametri) {
    }

    @GetMapping("/api/servizi")
    @Transactional(readOnly = true)
    public List<ServizioDto> elenco() {
        Ente ente = enti.findByNome("Comune di Mediolano").orElseThrow();
        // Come nel motore di valutazione: IS-4 conta solo per i soggetti essenziali
        List<RegolaSoglia> attive = regole.findByAttivaTrueOrderByCodice().stream()
                .filter(r -> !r.getFattispecie().isSoloEssenziali()
                        || ente.getTipoSoggetto() == Ente.TipoSoggetto.ESSENZIALE)
                .toList();
        return servizi.findByEnteOrderByCodice(ente).stream().map(s -> {
            TreeSet<String> parametri = new TreeSet<>();
            attive.stream().filter(r -> r.siApplicaA(s.getCodice()))
                    .forEach(r -> r.getCondizioni().forEach(c -> parametri.add(c.getParametro())));
            return new ServizioDto(s.getCodice(), s.getNome(), List.copyOf(parametri));
        }).toList();
    }
}
