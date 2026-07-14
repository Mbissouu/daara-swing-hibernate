package sn.l2gl.fatoumata.daara.util;

import org.hibernate.SessionFactory;
import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import sn.l2gl.fatoumata.daara.exception.HibernateConfig;

public class HibernateUtil {

    private HibernateUtil() {
        /* Utility class — ne pas instancier */
    }

    private static final SessionFactory sessionFactory = build();

    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }

    private static SessionFactory build() {
        try {
            StandardServiceRegistry registry =
                    new StandardServiceRegistryBuilder()
                            .configure("hibernate.cfg.xml")
                            .build();

            Metadata metadata = new MetadataSources(registry)
                    .getMetadataBuilder()
                    .build();

            return metadata.getSessionFactoryBuilder().build();

        } catch (Exception e) {
            throw new HibernateConfig(e);
        }
    }

    public static void shutdown() {
        sessionFactory.close();
    }
}