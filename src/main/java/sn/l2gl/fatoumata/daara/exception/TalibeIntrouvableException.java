package sn.l2gl.fatoumata.daara.exception;

public class TalibeIntrouvableException extends DaaraException {
    public TalibeIntrouvableException(String matricule) {
        super("Aucun talibé trouvé avec ce matricule : " + matricule);
    }
}