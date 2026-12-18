package it.pw29.notifiche.sicurezza;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Chi e' collegato e con quali ruoli: la pagina lo usa per mostrare solo i pulsanti permessi. */
@RestController
public class UtenteController {

    public record Utente(String nome, List<String> ruoli) {
    }

    @GetMapping("/api/utente")
    public Utente utente(Authentication a) {
        return new Utente(a.getName(), a.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(r -> r.startsWith("ROLE_"))   // solo i ruoli, non altre informazioni tecniche
                .map(r -> r.substring(5)).toList());
    }
}
