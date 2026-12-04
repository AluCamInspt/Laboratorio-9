package com.mycompany.laboratorio9.consultas;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.exception.ConstraintViolationException;

import com.mycompany.laboratorio9.bd.HibernateUtil;
import com.mycompany.laboratorio9.datos.Socio;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;

public class SocioDAO {

    public static int insertar(Socio s) {
        if (buscarPorDni(s.getDni()) != null) {
            System.out.println("Ya existe un socio con ese DNI.");
            return -1;
        }
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            session.beginTransaction();
            session.persist(s);
            session.getTransaction().commit();
            return s.getIdSocio();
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
            List<Socio> socios = session
                    .createQuery("FROM Socio ORDER BY idSocio", Socio.class)
                    .getResultList();

            System.out.printf("%-5s %-25s %-12s %-15s%n", "ID", "NOMBRE", "DNI", "TELÉFONO");
            System.out.println("-".repeat(60));

            for (Socio s : socios) {
                String tel = s.getTelefono();
                System.out.printf("%-5d %-25s %-12s %-15s%n",
                        s.getIdSocio(), s.getNombre(), s.getDni(), tel == null ? "" : tel);
            }
            if (socios.isEmpty()) {
                System.out.println("No hay socios registrados.");
            }
        } finally {
            session.close();
        }
    }

    public static Socio buscarPorDni(String dni) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            CriteriaBuilder builder = session.getCriteriaBuilder();
            CriteriaQuery<Socio> query = builder.createQuery(Socio.class);
            Root<Socio> root = query.from(Socio.class);
            query.select(root);
            query.where(builder.equal(root.get("dni"), dni));
            List<Socio> encontrados = session.createQuery(query).getResultList();
            return encontrados.isEmpty() ? null : encontrados.get(0);
        } finally {
            session.close();
        }
    }

    public static Socio buscarPorId(int id) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            return session.get(Socio.class, id);
        } finally {
            session.close();
        }
    }

    public static void actualizar(Socio nuevo) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            session.beginTransaction();
            Socio socio = session.get(Socio.class, nuevo.getIdSocio());
            if (socio != null) {
                socio.setNombre(nuevo.getNombre());
                socio.setTelefono(nuevo.getTelefono());
                session.merge(socio);
            }
            session.getTransaction().commit();
        } catch (RuntimeException e) {
            HibernateUtil.deshacer(session);
            throw e;
        } finally {
            session.close();
        }
    }

    public static int contarPrestamos(int idSocio) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            Long cantidad = session
                    .createQuery("select count(p) from Prestamo p where p.idSocio = :id", Long.class)
                    .setParameter("id", idSocio)
                    .getSingleResult();
            return cantidad.intValue();
        } finally {
            session.close();
        }
    }

    public static boolean eliminar(int idSocio) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            session.beginTransaction();
            Socio socio = session.get(Socio.class, idSocio);
            if (socio != null) {
                session.remove(socio);
            }
            session.getTransaction().commit();
            return true;
        } catch (ConstraintViolationException cve) {
            HibernateUtil.deshacer(session);
            System.out.println("Ocurrió un error de integridad referencial: el socio todavía tiene datos asociados.");
            return false;
        } catch (RuntimeException e) {
            HibernateUtil.deshacer(session);
            throw e;
        } finally {
            session.close();
        }
    }
}
