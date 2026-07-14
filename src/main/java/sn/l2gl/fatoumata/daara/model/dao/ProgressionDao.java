package sn.l2gl.fatoumata.daara.model.dao;



import org.hibernate.Session;
import sn.l2gl.fatoumata.daara.exception.*;
import sn.l2gl.fatoumata.daara.model.models.Progression;
import sn.l2gl.fatoumata.daara.model.dao.Dao;
import sn.l2gl.fatoumata.daara.util.HibernateUtil;

import java.util.List;
import java.util.Optional;

public class ProgressionDao implements Dao<Progression, Long> {

    private Session ouvrir() {
        return HibernateUtil.getSessionFactory().openSession();
    }

    @Override
    public Progression inserer(Progression progression) {
        // Validation : nombreVersets doit être >= 0
        if (progression.getNombreVersets() < 0) {
            throw new ProgressionInvalideException("Le nombre de versets ne peut pas être négatif.");
        }
        try (Session s = ouvrir()) {
            s.beginTransaction();
            s.persist(progression);
            s.getTransaction().commit();
        }
        return progression;
    }

    @Override
    public Optional<Progression> trouver(Long id) {
        try (Session s = ouvrir()) {
            return Optional.ofNullable(s.get(Progression.class, id));
        }
    }

    @Override
    public List<Progression> listerTous() {
        try (Session s = ouvrir()) {
            return s.createQuery("from Progression", Progression.class).list();
        }
    }

    @Override
    public Optional<Progression> modifier(Progression progression) {
        trouverObligatoire(progression.getId());
        if (progression.getNombreVersets() < 0) {
            throw new ProgressionInvalideException("Le nombre de versets ne peut pas être négatif.");
        }
        try (Session s = ouvrir()) {
            s.beginTransaction();
            s.merge(progression);
            s.getTransaction().commit();
        }
        return Optional.of(progression);
    }

    @Override
    public boolean supprimer(Long id) {
        Progression progression = trouverObligatoire(id);
        try (Session s = ouvrir()) {
            s.beginTransaction();
            s.remove(s.merge(progression));
            s.getTransaction().commit();
        }
        return true;
    }

    public Progression trouverObligatoire(Long id) {
        return trouver(id)
                .orElseThrow(() -> new ProgressionIntrouvableException(id));
    }

    public List<Progression> listerParTalibe(String matricule) {
        try (Session s = ouvrir()) {
            return s.createQuery(
                            "from Progression p where p.talibe.matricule = :matricule",
                            Progression.class)
                    .setParameter("matricule", matricule)
                    .list();
        }
    }
}