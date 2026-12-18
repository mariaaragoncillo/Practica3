package es.unican.ps.exceptions;

import jakarta.ejb.ApplicationException;

@SuppressWarnings("serial")
@ApplicationException(rollback = true)
public class HotelException extends Exception {

    public HotelException() {
        super();
    }

    public HotelException(String message) {
        super(message);
    }

    public HotelException(String message, Throwable cause) {
        super(message, cause);
    }

}
