package com.mycompany.laboratorio9.consultas;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.exception.ConstraintViolationException;

import com.mycompany.laboratorio9.bd.HibernateUtil;
import com.mycompany.laboratorio9.datos.Libro;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;

public class LibroDAO {

    public static boolean insertar(Libro l) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            session.beginTransaction();
            if (session.get(Libro.class, l.getIsbn()) != null) {
                System.out.println("Ya existe un libro con ese ISBN.");
                session.getTransaction().rollback();
                return false;
            }
            session.persist(l);
            session.getTransaction().commit();
            return true;
        } catch (RuntimeException e) {
            HibernateUtil.deshacer(session);
            throw e;
        } finally {
            session.close();
        }
    }

    public static void listar() {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            CriteriaBuilder builder = session.getCriteriaBuilder();
            CriteriaQuery<Libro> query = builder.createQuery(Libro.class);
            Root<Libro> root = query.from(Libro.class);
            query.select(root);
            query.orderBy(builder.asc(root.get("titulo")));
            List<Libro> libros = session.createQuery(query).getResultList();

            System.out.printf("%-15s %-30s %-30s%n", "ISBN", "TÍTULO", "AUTOR");
            System.out.println("-".repeat(77));
            mostrarTabla(libros);
        } finally {
            session.close();
        }
    }

    private static void mostrarTabla(List<Libro> libros) {
        for (Libro l : libros) {
            System.out.printf("%-15s %-30s %-30s%n",
                    l.getIsbn(), recortar(l.getTitulo(), 30), recortar(l.getAutor(), 30));
        }
        if (libros.isEmpty()) {
            System.out.println("No hay libros para mostrar.");
        }
    }

    public static Libro buscar(String isbn) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            return session.get(Libro.class, isbn);
        } finally {
            session.close();
        }
    }

    public static void actualizar(Libro nuevo) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            session.beginTransaction();
            Libro libro = session.get(Libro.class, nuevo.getIsbn());
            if (libro != null) {
                libro.setTitulo(nuevo.getTitulo());
                libro.setAutor(nuevo.getAutor());
                libro.setEditorial(nuevo.getEditorial());
                libro.setAnioPublicacion(nuevo.getAnioPublicacion());
                session.merge(libro);
            }
            session.getTransaction().commit();
        } catch (RuntimeException e) {
            HibernateUtil.deshacer(session);
            throw e;
        } finally {
            session.close();
        }
    }

    public static int contarPrestamos(String isbn) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            Libro libro = session.get(Libro.class, isbn);
            return libro.getEjemplares().stream() //Toma los ejemplares del libro y los pone en fila para procesarlos uno por uno (stream)
                    .mapToInt(e -> e.getPrestamos().size()) //Por cada ejemplar "e", cuenta cuántos préstamos tiene y se queda solo con ese número
                    .sum();                                  //Suma todos esos números y devuelve el total
        } finally {
            session.close();
        }
    }

    public static int contarEjemplares(String isbn) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            Long cantidad = session
                    .createQuery("select count(e) from Ejemplar e where e.isbn = :isbn", Long.class)
                    .setParameter("isbn", isbn)
                    .getSingleResult();
            return cantidad.intValue();
        } finally {
            session.close();
        }
    }

    public static boolean eliminar(String isbn) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            session.beginTransaction();
            Libro libro = session.get(Libro.class, isbn);
            if (libro != null) {
                session.remove(libro);
            }
            session.getTransaction().commit();
            return true;
        } catch (ConstraintViolationException cve) {
            HibernateUtil.deshacer(session);
            System.out.println("Ocurrió un error de integridad referencial: el libro todavía está referenciado.");
            return false;
        } catch (RuntimeException e) {
            HibernateUtil.deshacer(session);
            throw e;
        } finally {
            session.close();
        }
    }

    private static String recortar(String s, int max) {
        if (s == null) {
            return "";
        }
        return s.length() <= max ? s : s.substring(0, max - 1) + "…";
    }
}
