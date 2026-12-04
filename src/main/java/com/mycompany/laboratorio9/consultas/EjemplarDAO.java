package com.mycompany.laboratorio9.consultas;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.hibernate.Session;
import org.hibernate.exception.ConstraintViolationException;
import com.mycompany.laboratorio9.bd.HibernateUtil;
import com.mycompany.laboratorio9.datos.Ejemplar;
import com.mycompany.laboratorio9.datos.EjemplarId;
import com.mycompany.laboratorio9.datos.EstadoEjemplar;
import com.mycompany.laboratorio9.datos.Libro;
import org.hibernate.LockMode;

public class EjemplarDAO {

    public static Ejemplar buscar(String isbn, int nro) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            return session.get(Ejemplar.class, new EjemplarId(isbn, nro));
        } finally {
            session.close();
        }
    }

public static int insertar(String isbn) {
    Session session = HibernateUtil.getSessionFactory().openSession();
    try {
        session.beginTransaction();
        // bloquea el libro para que dos altas simultáneas no calculen el mismo número
        Libro libro = session.get(Libro.class, isbn, LockMode.PESSIMISTIC_WRITE);
        // mayor número entre los ejemplares del libro (0 si no tiene ninguno) + 1
        int nro = libro.getEjemplares().stream()
                .mapToInt(Ejemplar::getNroEjemplar)
                .max()
                .orElse(0) + 1;
        session.persist(new Ejemplar(isbn, nro, EstadoEjemplar.Disponible));
        session.getTransaction().commit();
        return nro;
    } catch (RuntimeException e) {
        HibernateUtil.deshacer(session);
        throw e;
    } finally {
        session.close();
    }
}

    public static void listarPorLibro(Libro libroBuscado) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            // lazy: la consulta a la base se hace recién en este momento, con la sesión abierta.
            Libro libro = session.get(Libro.class, libroBuscado.getIsbn());
            List<Ejemplar> ejemplares = new ArrayList<>(libro.getEjemplares());
            ejemplares.sort(Comparator.comparingInt(Ejemplar::getNroEjemplar));

            System.out.println("Libro: " + libro.getTitulo());
            System.out.println();
            System.out.printf("%-12s %-12s%n", "Ejemplar", "Estado");
            System.out.println("-".repeat(25));

            for (Ejemplar e : ejemplares) {
                System.out.printf("%-12d %-12s%n", e.getNroEjemplar(), e.getEstado());
            }
            if (ejemplares.isEmpty()) {
                System.out.println("Este libro todavía no tiene ejemplares.");
            }
        } finally {
            session.close();
        }
    }

    public static void actualizarEstado(String isbn, int nro, EstadoEjemplar nuevoEstado) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            session.beginTransaction();
            Ejemplar e = session.get(Ejemplar.class, new EjemplarId(isbn, nro));
            if (e != null) {
                e.setEstado(nuevoEstado);
                session.merge(e);
            }
            session.getTransaction().commit();
        } catch (RuntimeException ex) {
            HibernateUtil.deshacer(session);
            throw ex;
        } finally {
            session.close();
        }
    }

public static int contarPrestamos(String isbn, int nro) {
    Session session = HibernateUtil.getSessionFactory().openSession();
    try {
        Ejemplar e = session.get(Ejemplar.class, new EjemplarId(isbn, nro));
        return e.getPrestamos().size();
    } finally {
        session.close();
    }
}
    public static boolean eliminar(String isbn, int nro) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            session.beginTransaction();
            Ejemplar e = session.get(Ejemplar.class, new EjemplarId(isbn, nro));
            if (e != null) {
                session.remove(e);
            }
            session.getTransaction().commit();
            return true;
        } catch (ConstraintViolationException cve) {
            HibernateUtil.deshacer(session);
            System.out.println("Ocurrió un error de integridad referencial: el ejemplar todavía tiene préstamos.");
            return false;
        } catch (RuntimeException ex) {
            HibernateUtil.deshacer(session);
            throw ex;
        } finally {
            session.close();
        }
    }
}
