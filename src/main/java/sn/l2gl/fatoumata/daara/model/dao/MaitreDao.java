package sn.l2gl.fatoumata.daara.model.dao;

import org.hibernate.Session;
import sn.l2gl.fatoumata.daara.exception.*;
import sn.l2gl.fatoumata.daara.model.models.Maitre;
import sn.l2gl.fatoumata.daara.model.dao.Dao;
import sn.l2gl.fatoumata.daara.util.HibernateUtil;

import java.util.List;
import java.util.Optional;

public class MaitreDao implements Dao<Maitre, String> {

    // Ouvre une session Hibernate
    private Session ouvrir() {
        return HibernateUtil.getSessionFactory().openSession();
    }

    @Override
    public Maitre inserer(Maitre maitre) {
        // Vérifier si le matricule existe déjà
        if (trouver(maitre.getMatricule()).isPresent()) {
            throw new MaitreDejaExistantException(maitre.getMatricule());
        }
        try (Session s = ouvrir()) {
            s.beginTransaction();
            s.persist(maitre);
            s.getTransaction().commit();
        }
        return maitre;
    }

    @Override
    public Optional<Maitre> trouver(String matricule) {
        try (Session s = ouvrir()) {
            return Optional.ofNullable(s.get(Maitre.class, matricule));
        }
    }

    @Override
    public List<Maitre> listerTous() {
        try (Session s = ouvrir()) {
            return s.createQuery("from Maitre", Maitre.class).list();
        }
    }

    @Override
    public Optional<Maitre> modifier(Maitre maitre) {
        // Vérifier que le maître existe avant de modifier
        trouverObligatoire(maitre.getMatricule());
        try (Session s = ouvrir()) {
            s.beginTransaction();
            s.merge(maitre);
            s.getTransaction().commit();
        }
        return Optional.of(maitre);
    }

    @Override
    public boolean supprimer(String matricule) {
        Maitre maitre = trouverObligatoire(matricule);
        try (Session s = ouvrir()) {
            s.beginTransaction();
            s.remove(s.merge(maitre));
            s.getTransaction().commit();
        }
        return true;
    }

    // Retourne le maître ou lève une exception s'il n'existe pas
    public Maitre trouverObligatoire(String matricule) {
        return trouver(matricule)
                .orElseThrow(() -> new MaitreIntrouvableException(matricule));
    }

    // Recherche par nom (plusieurs résultats possibles)
    public List<Maitre> rechercherParNom(String nom) {
        try (Session s = ouvrir()) {
            return s.createQuery(
                            "from Maitre m where lower(m.nom) like lower(:n) or lower(m.prenom) like lower(:n)",
                            Maitre.class)
                    .setParameter("n", "%" + nom + "%")
                    .list();
        }
    }
}