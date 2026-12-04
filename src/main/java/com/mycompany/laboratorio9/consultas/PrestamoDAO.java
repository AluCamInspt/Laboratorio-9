package com.mycompany.laboratorio9.consultas;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.hibernate.LockMode;
import org.hibernate.Session;

import com.mycompany.laboratorio9.bd.HibernateUtil;
import com.mycompany.laboratorio9.datos.Ejemplar;
import com.mycompany.laboratorio9.datos.EjemplarId;
import com.mycompany.laboratorio9.datos.EstadoEjemplar;
import com.mycompany.laboratorio9.datos.Libro;
import com.mycompany.laboratorio9.datos.Prestamo;
import com.mycompany.laboratorio9.datos.Socio;

public class PrestamoDAO {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static boolean registrar(int idSocio, String isbn, int nro, LocalDate fechaPrestamo, LocalDate fechaPrevista) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            session.beginTransaction();
            if (session.get(Socio.class, idSocio) == null) {
                System.out.println("No existe un socio con ese ID.");
                session.getTransaction().rollback();
                return false;
            }
            if (session.get(Libro.class, isbn) == null) {
                System.out.println("No se encontró un libro con ese ISBN.");
                session.getTransaction().rollback();
                return false;
            }

            Ejemplar ejemplar = session.get(Ejemplar.class, new EjemplarId(isbn, nro), LockMode.PESSIMISTIC_WRITE);
            if (ejemplar == null) {
                System.out.println("No existe ese ejemplar para el libro indicado.");
                session.getTransaction().rollback();
                return false;
            }
            if (ejemplar.getEstado() != EstadoEjemplar.Disponible) {
                System.out.println("El ejemplar ya se encuentra prestado.");
                session.getTransaction().rollback();
                return false;
            }
            session.persist(new Prestamo(null, idSocio, isbn, nro, fechaPrestamo, fechaPrevista, null));
            ejemplar.setEstado(EstadoEjemplar.Prestado);
            session.merge(ejemplar);
            session.getTransaction().commit();
            return true;
        } catch (RuntimeException e) {
            HibernateUtil.deshacer(session);
            throw e;
        } finally {
            session.close();
        }
    }

    public static boolean registrarDevolucion(int idPrestamo) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            session.beginTransaction();
            Prestamo prestamo = session.get(Prestamo.class, idPrestamo, LockMode.PESSIMISTIC_WRITE);
            if (prestamo == null) {
                System.out.println("No existe un préstamo con ese ID.");
                session.getTransaction().rollback();
                return false;
            }
            if (prestamo.getFechaDevolucionReal() != null) {
                System.out.println("Ese préstamo ya fue devuelto anteriormente.");
                session.getTransaction().rollback();
                return false;
            }
            prestamo.setFechaDevolucionReal(LocalDate.now());
            session.merge(prestamo);
            Ejemplar ejemplar = session.get(Ejemplar.class,
                    new EjemplarId(prestamo.getIsbn(), prestamo.getNroEjemplar()));
            if (ejemplar != null) {
                ejemplar.setEstado(EstadoEjemplar.Disponible);
                session.merge(ejemplar);
            }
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
            List<Object[]> filas = session.createQuery(
                    "SELECT p.idPrestamo, s.nombre, l.titulo, p.nroEjemplar, "
                    + "p.fechaPrestamo, p.fechaDevolucionPrevista, p.fechaDevolucionReal "
                    + "FROM Prestamo p JOIN p.socio s JOIN p.ejemplar e JOIN e.libro l "
                    + "ORDER BY p.idPrestamo", Object[].class).getResultList();

            System.out.printf("%-5s %-20s %-26s %-5s %-12s %-12s %-12s%n",
                    "ID", "SOCIO", "LIBRO", "EJ.", "F. PRÉSTAMO", "F. PREVISTA", "F. DEVOL.");
            System.out.println("-".repeat(98));

            for (Object[] f : filas) {
                LocalDate real = (LocalDate) f[6];
                System.out.printf("%-5d %-20s %-26s %-5d %-12s %-12s %-12s%n",
                        ((Number) f[0]).intValue(),
                        recortar((String) f[1], 20),
                        recortar((String) f[2], 26),
                        ((Number) f[3]).intValue(),
                        ((LocalDate) f[4]).format(FORMATO),
                        ((LocalDate) f[5]).format(FORMATO),
                        real == null ? "Pendiente" : real.format(FORMATO));
            }
            if (filas.isEmpty()) {
                System.out.println("No hay préstamos registrados.");
            }
        } finally {
            session.close();
        }
    }

    private static String recortar(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max - 1) + "…";
    }
}
