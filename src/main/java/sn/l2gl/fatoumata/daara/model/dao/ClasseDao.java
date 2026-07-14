package sn.l2gl.fatoumata.daara.model.dao;


import org.hibernate.Session;
import sn.l2gl.fatoumata.daara.exception.*;
import sn.l2gl.fatoumata.daara.model.models.Classe;
import sn.l2gl.fatoumata.daara.model.dao.Dao;
import sn.l2gl.fatoumata.daara.util.HibernateUtil;

import java.util.List;
import java.util.Optional;

public class ClasseDao implements Dao<Classe, String> {

    private Session ouvrir() {
        return HibernateUtil.getSessionFactory().openSession();
    }

    @Override
    public Classe inserer(Classe classe) {
        if (trouver(classe.getCode()).isPresent()) {
            throw new ClasseDejaExistantException(classe.getCode());
        }
        try (Session s = ouvrir()) {
            s.beginTransaction();
            s.persist(classe);
            s.getTransaction().commit();
        }
        return classe;
    }

    @Override
    public Optional<Classe> trouver(String code) {
        try (Session s = ouvrir()) {
            return Optional.ofNullable(s.get(Classe.class, code));
        }
    }

    @Override
    public List<Classe> listerTous() {
        try (Session s = ouvrir()) {
            return s.createQuery("from Classe", Classe.class).list();
        }
    }

    @Override
    public Optional<Classe> modifier(Classe classe) {
        trouverObligatoire(classe.getCode());
        try (Session s = ouvrir()) {
            s.beginTransaction();
            s.merge(classe);
            s.getTransaction().commit();
        }
        return Optional.of(classe);
    }

    @Override
    public boolean supprimer(String code) {
        Classe classe = trouverObligatoire(code);
        try (Session s = ouvrir()) {
            s.beginTransaction();
            s.remove(s.merge(classe));
            s.getTransaction().commit();
        }
        return true;
    }

    public Classe trouverObligatoire(String code) {
        return trouver(code)
                .orElseThrow(() -> new ClasseIntrouvableException(code));
    }

    public List<Classe> rechercherParLibelle(String libelle) {
        try (Session s = ouvrir()) {
            return s.createQuery(
                            "from Classe c where lower(c.libelle) like lower(:l)",
                            Classe.class)
                    .setParameter("l", "%" + libelle + "%")
                    .list();
        }
    }
}