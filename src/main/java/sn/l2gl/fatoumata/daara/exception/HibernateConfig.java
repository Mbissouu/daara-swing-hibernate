package sn.l2gl.fatoumata.daara.exception;

public class HibernateConfig extends RuntimeException {

    public HibernateConfig(String message) {
        super(message);
    }

    public HibernateConfig(Throwable cause) {
        super("Erreur de configuration Hibernate", cause);
    }

    public HibernateConfig(String message, Throwable cause) {
        super(message, cause);
    }
}