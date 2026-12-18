package it.pw29.notifiche.sicurezza;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

/**
 * Chi puo' fare cosa.
 * <ul>
 *   <li>OPERATORE (polizia locale, sala operativa): apre gli incidenti e compila le bozze;</li>
 *   <li>REFERENTE (Referente CSIRT del Comune): come l'operatore, in piu' INVIA i documenti, RICLASSIFICA
 *       e registra la SEGNALAZIONE all'autorita';</li>
 *   <li>ADMIN (amministratore di sistema): gestione tecnica (console del database), ma NON invia notifiche.</li>
 * </ul>
 * Separare chi compila da chi invia evita che una notifica parta senza il controllo del Referente.
 */
@Configuration
public class ConfigurazioneSicurezza {

    @Bean
    public SecurityFilterChain regole(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(a -> a
                .requestMatchers(HttpMethod.POST, "/api/documenti/*/invio").hasRole("REFERENTE")
                .requestMatchers(HttpMethod.POST, "/api/incidenti/*/riclassificazione").hasRole("REFERENTE")
                .requestMatchers(HttpMethod.POST, "/api/incidenti/*/penale/segnalazioni").hasRole("REFERENTE")
                .requestMatchers("/h2-console/**").hasRole("ADMIN")
                .anyRequest().authenticated())
            .formLogin(f -> f.defaultSuccessUrl("/incidenti.html", false))
            .logout(l -> l.logoutSuccessUrl("/login?logout"))
            // Le API rispondono 401 (non autenticato) invece di mandare alla pagina di login
            .exceptionHandling(e -> e.defaultAuthenticationEntryPointFor(
                    new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                    PathPatternRequestMatcher.withDefaults().matcher("/api/**")))
            // Protezione CSRF: la pagina rimanda al server un codice letto da un cookie
            .csrf(c -> c.spa().ignoringRequestMatchers("/h2-console/**"))
            // La console H2 si apre dentro un riquadro della stessa origine
            .headers(h -> h.frameOptions(fo -> fo.sameOrigin()));
        return http.build();
    }

    @Bean
    public PasswordEncoder codificaPassword() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder(); // bcrypt
    }

    @Bean
    public UserDetailsService utenti(PasswordEncoder codifica,
                                     @Value("${app.utenti.operatore.password}") String pwOperatore,
                                     @Value("${app.utenti.referente.password}") String pwReferente,
                                     @Value("${app.utenti.admin.password}") String pwAdmin) {
        return new InMemoryUserDetailsManager(
                User.withUsername("operatore").password(codifica.encode(pwOperatore)).roles("OPERATORE").build(),
                User.withUsername("referente").password(codifica.encode(pwReferente)).roles("OPERATORE", "REFERENTE").build(),
                User.withUsername("admin").password(codifica.encode(pwAdmin)).roles("ADMIN").build());
    }
}
