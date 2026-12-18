package es.unican.ps.exceptions;

import jakarta.ejb.ApplicationException;

@SuppressWarnings("serial")
@ApplicationException(rollback = true)
public class ReservaException extends Exception {

    public ReservaException() {
        super();
    }

    public ReservaException(String message) {
        super(message);
    }

    public ReservaException(String message, Throwable cause) {
        super(message, cause);
    }

}
