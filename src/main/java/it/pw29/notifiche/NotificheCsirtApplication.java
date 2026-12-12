package it.pw29.notifiche;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto di avvio dell'applicazione.
 * Spring Boot avvia un server web integrato (Tomcat) sulla porta 8080.
 */
@SpringBootApplication
public class NotificheCsirtApplication {

    public static void main(String[] args) {
        SpringApplication.run(NotificheCsirtApplication.class, args);
    }
}
