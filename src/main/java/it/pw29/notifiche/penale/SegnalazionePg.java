package it.pw29.notifiche.penale;

import it.pw29.notifiche.incidente.Incidente;
import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Traccia della segnalazione all'autorita' (es. art. 331 c.p.p., obbligo di denuncia del pubblico ufficiale).
 * L'applicazione non scrive l'atto: ne registra gli estremi (quando, a chi, con quale protocollo).
 */
@Entity
@Table(name = "segnalazione_pg")
public class SegnalazionePg {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "incidente_id")
    private Incidente incidente;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "valutazione_id")
    private ValutazionePenale valutazione;

    private LocalDateTime dataInvio;
    private String destinatario;
    private String riferimento;
    private String note;
    private String utente;
    private LocalDateTime registrataIl;

    protected SegnalazionePg() {
    }

    public SegnalazionePg(Incidente incidente, ValutazionePenale valutazione, LocalDateTime dataInvio,
                          String destinatario, String riferimento, String note, String utente,
                          LocalDateTime registrataIl) {
        this.incidente = incidente;
        this.valutazione = valutazione;
        this.dataInvio = dataInvio;
        this.destinatario = destinatario;
        this.riferimento = riferimento;
        this.note = note;
        this.utente = utente;
        this.registrataIl = registrataIl;
    }

    public Long getId() { return id; }
    public ValutazionePenale getValutazione() { return valutazione; }
    public LocalDateTime getDataInvio() { return dataInvio; }
    public String getDestinatario() { return destinatario; }
    public String getRiferimento() { return riferimento; }
    public String getNote() { return note; }
    public String getUtente() { return utente; }
    public LocalDateTime getRegistrataIl() { return registrataIl; }
}
