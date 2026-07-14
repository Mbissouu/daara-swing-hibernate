package sn.l2gl.fatoumata.daara.exception;

public class DaaraException extends RuntimeException {
    public DaaraException(String message) {
        super(message);
    }
    public DaaraException(String message, Throwable cause) {
        super(message, cause);
    }
}