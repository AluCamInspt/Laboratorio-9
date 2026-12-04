package com.mycompany.laboratorio9.bd;

import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;

public class HibernateUtil {

    private static final SessionFactory sessionFactory;

    static {

        StandardServiceRegistry ssr = null;
        try {
            ssr = new StandardServiceRegistryBuilder().configure("hibernate.cfg.xml").build();
            Metadata meta = new MetadataSources(ssr).getMetadataBuilder().build();
            sessionFactory = meta.getSessionFactoryBuilder().build();
        } catch (HibernateException ex) {
            if (ssr != null) {
                StandardServiceRegistryBuilder.destroy(ssr);
            }
            System.err.println("Error al crear el hibernate: " + ex.getMessage());
            throw new ExceptionInInitializerError(ex);
        }
    }

    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }

    public static void cerrar() {
        sessionFactory.close();
    }

    public static void deshacer(Session session) {
        if (session.getTransaction().isActive()) {
            session.getTransaction().rollback();
        }
    }
}
