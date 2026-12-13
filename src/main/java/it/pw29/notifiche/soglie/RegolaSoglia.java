package it.pw29.notifiche.soglie;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Regola di significativita' (R1 ... R6).
 * E' vera se almeno un gruppo di condizioni e' interamente vero (OR tra gruppi, AND dentro il gruppo).
 */
@Entity
@Table(name = "regola_soglia")
public class RegolaSoglia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String codice;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "fattispecie_codice")
    private Fattispecie fattispecie;

    /** Servizio a cui si applica; null = tutti i servizi. */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "servizio_id")
    private ServizioCritico servizio;

    private String descrizione;
    private String motivazione;
    private boolean attiva;

    @OneToMany(mappedBy = "regola", fetch = FetchType.EAGER)
    @OrderBy("gruppo, id")
    private List<CondizioneSoglia> condizioni = new ArrayList<>();

    protected RegolaSoglia() {
    }

    public boolean siApplicaA(String codiceServizio) {
        return servizio == null || servizio.getCodice().equals(codiceServizio);
    }

    public boolean verificata(Map<String, BigDecimal> misure) {
        Map<Integer, List<CondizioneSoglia>> gruppi = condizioni.stream()
                .collect(Collectors.groupingBy(CondizioneSoglia::getGruppo));
        return gruppi.values().stream().anyMatch(gruppo ->
                gruppo.stream().allMatch(c -> c.verificata(misure.get(c.getParametro()))));
    }

    public Long getId() { return id; }
    public String getCodice() { return codice; }
    public Fattispecie getFattispecie() { return fattispecie; }
    public ServizioCritico getServizio() { return servizio; }
    public String getDescrizione() { return descrizione; }
    public String getMotivazione() { return motivazione; }
    public boolean isAttiva() { return attiva; }
    public List<CondizioneSoglia> getCondizioni() { return condizioni; }
}
