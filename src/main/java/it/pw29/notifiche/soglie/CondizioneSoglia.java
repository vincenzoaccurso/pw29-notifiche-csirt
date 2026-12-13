package it.pw29.notifiche.soglie;

import jakarta.persistence.*;

import java.math.BigDecimal;

/** Una condizione elementare: "parametro operatore valore", per esempio fermo_min > 30. */
@Entity
@Table(name = "condizione_soglia")
public class CondizioneSoglia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "regola_id")
    private RegolaSoglia regola;

    private int gruppo;
    private String parametro;
    private String operatore;
    private BigDecimal valore;

    protected CondizioneSoglia() {
    }

    /** Vera se la misura rilevata rispetta la condizione. Una misura assente rende falsa la condizione. */
    public boolean verificata(BigDecimal misura) {
        if (misura == null) {
            return false;
        }
        int confronto = misura.compareTo(valore);
        return switch (operatore) {
            case ">" -> confronto > 0;
            case ">=" -> confronto >= 0;
            case "<" -> confronto < 0;
            case "<=" -> confronto <= 0;
            case "=" -> confronto == 0;
            default -> throw new IllegalStateException("Operatore sconosciuto: " + operatore);
        };
    }

    public Long getId() { return id; }
    public int getGruppo() { return gruppo; }
    public String getParametro() { return parametro; }
    public String getOperatore() { return operatore; }
    public BigDecimal getValore() { return valore; }
}
