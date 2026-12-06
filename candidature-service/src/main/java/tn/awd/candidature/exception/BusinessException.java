package tn.awd.candidature.exception;

import org.springframework.http.HttpStatus;

/** Exception metier portant le code HTTP a renvoyer. */
public class BusinessException extends RuntimeException {

    private final HttpStatus status;

    public BusinessException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
