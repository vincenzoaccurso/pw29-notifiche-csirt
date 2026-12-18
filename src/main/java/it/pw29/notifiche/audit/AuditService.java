package it.pw29.notifiche.audit;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/** Scrive e legge il registro delle operazioni (chi, cosa, quando). */
@Service
public class AuditService {

    /** Nome usato quando l'operazione non viene da un utente collegato (es. un test o un processo interno). */
    public static final String SISTEMA = "sistema";

    private final AuditRepository registro;
    private final Clock orologio;

    public AuditService(AuditRepository registro, Clock orologio) {
        this.registro = registro;
        this.orologio = orologio;
    }

    public void registra(String azione, Long incidenteId, Long documentoId, String dettagli) {
        registro.save(new VoceAudit(LocalDateTime.now(orologio), utenteCollegato(), azione,
                incidenteId, documentoId, dettagli));
    }

    private static String utenteCollegato() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        return a != null && a.isAuthenticated() ? a.getName() : SISTEMA;
    }

    public List<VoceAudit> perIncidente(Long incidenteId) {
        return registro.findByIncidenteIdOrderById(incidenteId);
    }
}
