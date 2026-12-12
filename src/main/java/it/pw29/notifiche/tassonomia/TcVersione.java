package it.pw29.notifiche.tassonomia;

import jakarta.persistence.*;

import java.time.LocalDate;

/** Una versione della Tassonomia Cyber ACN caricata nel database. */
@Entity
@Table(name = "tc_versione")
public class TcVersione {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String codice;
    private String dataPubblicazione;
    private LocalDate dataAcquisizione;
    private String fonte;
    private boolean attiva;

    protected TcVersione() {
    }

    public Long getId() { return id; }
    public String getCodice() { return codice; }
    public String getDataPubblicazione() { return dataPubblicazione; }
    public LocalDate getDataAcquisizione() { return dataAcquisizione; }
    public String getFonte() { return fonte; }
    public boolean isAttiva() { return attiva; }
}
