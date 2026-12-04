package com.mycompany.laboratorio9;

import org.hibernate.Session;

import com.mycompany.laboratorio9.bd.HibernateUtil;
import com.mycompany.laboratorio9.menus.MenuPrincipal;

public class Main {

    public static void main(String[] args) {
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            session.createQuery("select count(l) from Libro l", Long.class).getSingleResult();
            System.out.println("Conexión exitosa a la base de datos Biblioteca_DB (Hibernate).");
        } catch (Exception | ExceptionInInitializerError e) {
            Throwable causa = e instanceof ExceptionInInitializerError && e.getCause() != null ? e.getCause() : e;
            System.out.println("No se pudo conectar a la base de datos: " + causa.getMessage());
            if (causa.getCause() != null) {
                System.out.println("Causa: " + causa.getCause().getMessage());
            }
            System.out.println("Cerrando sistema..");
            return;
        } finally {
            if (session != null) {
                session.close();
            }
        }
        try {
            MenuPrincipal.ejecutar();
        } finally {
            HibernateUtil.cerrar();
        }
        System.out.println("Cerrando sistema..");
    }
}
