package sn.l2gl.fatoumata.daara.exception;

public class ClasseDejaExistantException extends DaaraException {
    public ClasseDejaExistantException(String code) {

        super("Une classe avec le code " + code + " existe déjà.");
    }
}