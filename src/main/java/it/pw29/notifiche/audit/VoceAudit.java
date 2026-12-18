package it.pw29.notifiche.audit;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/** Una riga del registro delle operazioni. Non ha setter: una volta scritta non si cambia. */
@Entity
@Table(name = "audit_log")
public class VoceAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime quando;
    private String utente;
    private String azione;

    @Column(name = "incidente_id")
    private Long incidenteId;

    @Column(name = "documento_id")
    private Long documentoId;

    private String dettagli;

    protected VoceAudit() {
    }

    public VoceAudit(LocalDateTime quando, String utente, String azione, Long incidenteId, Long documentoId,
                     String dettagli) {
        this.quando = quando;
        this.utente = utente;
        this.azione = azione;
        this.incidenteId = incidenteId;
        this.documentoId = documentoId;
        this.dettagli = dettagli;
    }

    public Long getId() { return id; }
    public LocalDateTime getQuando() { return quando; }
    public String getUtente() { return utente; }
    public String getAzione() { return azione; }
    public Long getIncidenteId() { return incidenteId; }
    public Long getDocumentoId() { return documentoId; }
    public String getDettagli() { return dettagli; }
}
