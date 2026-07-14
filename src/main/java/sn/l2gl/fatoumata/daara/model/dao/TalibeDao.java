package sn.l2gl.fatoumata.daara.model.dao;



import org.hibernate.Session;
import sn.l2gl.fatoumata.daara.exception.*;
import sn.l2gl.fatoumata.daara.model.models.Talibe;
import sn.l2gl.fatoumata.daara.model.dao.Dao;
import sn.l2gl.fatoumata.daara.util.HibernateUtil;

import java.util.List;
import java.util.Optional;

public class TalibeDao implements Dao<Talibe, String> {

    private Session ouvrir() {
        return HibernateUtil.getSessionFactory().openSession();
    }

    @Override
    public Talibe inserer(Talibe talibe) {
        if (trouver(talibe.getMatricule()).isPresent()) {
            throw new TalibeDejaExistantException(talibe.getMatricule());
        }
        try (Session s = ouvrir()) {
            s.beginTransaction();
            s.persist(talibe);
            s.getTransaction().commit();
        }
        return talibe;
    }

    @Override
    public Optional<Talibe> trouver(String matricule) {
        try (Session s = ouvrir()) {
            return Optional.ofNullable(s.get(Talibe.class, matricule));
        }
    }

    @Override
    public List<Talibe> listerTous() {
        try (Session s = ouvrir()) {
            return s.createQuery("from Talibe", Talibe.class).list();
        }
    }

    @Override
    public Optional<Talibe> modifier(Talibe talibe) {
        trouverObligatoire(talibe.getMatricule());
        try (Session s = ouvrir()) {
            s.beginTransaction();
            s.merge(talibe);
            s.getTransaction().commit();
        }
        return Optional.of(talibe);
    }

    @Override
    public boolean supprimer(String matricule) {
        Talibe talibe = trouverObligatoire(matricule);
        try (Session s = ouvrir()) {
            s.beginTransaction();
            s.remove(s.merge(talibe));
            s.getTransaction().commit();
        }
        return true;
    }

    public Talibe trouverObligatoire(String matricule) {
        return trouver(matricule)
                .orElseThrow(() -> new TalibeIntrouvableException(matricule));
    }

    public List<Talibe> rechercherParNom(String nom) {
        try (Session s = ouvrir()) {
            return s.createQuery(
                            "from Talibe t where lower(t.nom) like lower(:n) or lower(t.prenom) like lower(:n)",
                            Talibe.class)
                    .setParameter("n", "%" + nom + "%")
                    .list();
        }
    }

    public List<Talibe> listerParClasse(String codeClasse) {
        try (Session s = ouvrir()) {
            return s.createQuery(
                            "from Talibe t where t.classe.code = :code",
                            Talibe.class)
                    .setParameter("code", codeClasse)
                    .list();
        }
    }
}