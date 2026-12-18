package it.pw29.notifiche.web;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/** Trasforma gli errori in risposte JSON leggibili, con messaggi in italiano. */
@RestControllerAdvice
public class GestoreErrori {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> datiNonValidi(MethodArgumentNotValidException e) {
        List<String> errori = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getDefaultMessage()).toList();
        return Map.of("errore", "Dati non validi", "dettagli", errori);
    }

    @ExceptionHandler(it.pw29.notifiche.incidente.DocumentoNonValidoException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_CONTENT)
    public Map<String, Object> documentoNonValido(it.pw29.notifiche.incidente.DocumentoNonValidoException e) {
        return Map.of("errore", e.getMessage(), "dettagli", e.getErrori());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> richiestaErrata(IllegalArgumentException e) {
        return Map.of("errore", e.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, Object> operazioneNonConsentita(IllegalStateException e) {
        return Map.of("errore", e.getMessage());
    }

    @ExceptionHandler(NoSuchElementException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, Object> nonTrovato(NoSuchElementException e) {
        return Map.of("errore", e.getMessage());
    }
}
