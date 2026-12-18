package it.pw29.notifiche.audit;

import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/** Scrive e legge il registro delle operazioni (chi, cosa, quando). */
@Service
public class AuditService {

    /** Finche' non c'e' il login, le operazioni risultano fatte da questo utente. */
    public static final String UTENTE_PREDEFINITO = "operatore";

    private final AuditRepository registro;
    private final Clock orologio;

    public AuditService(AuditRepository registro, Clock orologio) {
        this.registro = registro;
        this.orologio = orologio;
    }

    public void registra(String azione, Long incidenteId, Long documentoId, String dettagli) {
        registro.save(new VoceAudit(LocalDateTime.now(orologio), UTENTE_PREDEFINITO, azione,
                incidenteId, documentoId, dettagli));
    }

    public List<VoceAudit> perIncidente(Long incidenteId) {
        return registro.findByIncidenteIdOrderById(incidenteId);
    }
}
