package sn.l2gl.fatoumata.daara.exception;

public class SuppressionImpossibleException extends DaaraException {
    public SuppressionImpossibleException(String message) {
        super("Suppression impossible : " + message);
    }
}