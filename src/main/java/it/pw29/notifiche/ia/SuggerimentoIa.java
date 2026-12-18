package it.pw29.notifiche.ia;

import it.pw29.notifiche.incidente.Documento;
import it.pw29.notifiche.incidente.Incidente;
import jakarta.persistence.*;

import java.time.LocalDateTime;

/** Un suggerimento dell'assistente con la decisione della persona (RF11). */
@Entity
@Table(name = "suggerimento_ia")
public class SuggerimentoIa {

    public enum Stato { PROPOSTO, ACCETTATO, RIFIUTATO }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "incidente_id")
    private Incidente incidente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "documento_id")
    private Documento documento;

    private LocalDateTime creatoIl;
    private String richiestoDa;
    private String motore;

    @Lob
    @Column(updatable = false)
    private String testoAnalizzato;

    private int datiMascherati;

    @Lob
    @Column(updatable = false)
    private String proposteJson;

    @Enumerated(EnumType.STRING)
    private Stato stato;

    private String decisoDa;
    private LocalDateTime decisoIl;
    private String codiciAccettati;

    protected SuggerimentoIa() {
    }

    public SuggerimentoIa(Incidente incidente, Documento documento, LocalDateTime creatoIl, String richiestoDa,
                          String motore, String testoAnalizzato, int datiMascherati, String proposteJson) {
        this.incidente = incidente;
        this.documento = documento;
        this.creatoIl = creatoIl;
        this.richiestoDa = richiestoDa;
        this.motore = motore;
        this.testoAnalizzato = testoAnalizzato;
        this.datiMascherati = datiMascherati;
        this.proposteJson = proposteJson;
        this.stato = Stato.PROPOSTO;
    }

    /** La decisione si prende una volta sola. */
    public void decidi(boolean accetta, String codici, String utente, LocalDateTime adesso) {
        if (stato != Stato.PROPOSTO) {
            throw new IllegalStateException("Su questo suggerimento e' gia' stata presa una decisione");
        }
        this.stato = accetta ? Stato.ACCETTATO : Stato.RIFIUTATO;
        this.codiciAccettati = accetta ? codici : null;
        this.decisoDa = utente;
        this.decisoIl = adesso;
    }

    public Long getId() { return id; }
    public Incidente getIncidente() { return incidente; }
    public Documento getDocumento() { return documento; }
    public LocalDateTime getCreatoIl() { return creatoIl; }
    public String getRichiestoDa() { return richiestoDa; }
    public String getMotore() { return motore; }
    public String getTestoAnalizzato() { return testoAnalizzato; }
    public int getDatiMascherati() { return datiMascherati; }
    public String getProposteJson() { return proposteJson; }
    public Stato getStato() { return stato; }
    public String getDecisoDa() { return decisoDa; }
    public LocalDateTime getDecisoIl() { return decisoIl; }
    public String getCodiciAccettati() { return codiciAccettati; }
}
