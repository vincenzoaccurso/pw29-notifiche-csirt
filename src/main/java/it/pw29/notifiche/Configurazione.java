package it.pw29.notifiche;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
public class Configurazione {

    /** Orologio dell'applicazione (ora italiana). Nei test si sostituisce con un orologio fisso. */
    @Bean
    public Clock orologio() {
        return Clock.system(ZoneId.of("Europe/Rome"));
    }
}
