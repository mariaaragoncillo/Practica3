package es.unican.ps.exceptions;

import jakarta.ejb.ApplicationException;

@SuppressWarnings("serial")
@ApplicationException(rollback = true)
public class AccesoDatosException extends Exception {

    public AccesoDatosException() {
        super();
    }

    public AccesoDatosException(String message) {
        super(message);
    }

    public AccesoDatosException(String message, Throwable cause) {
        super(message, cause);
    }

}
