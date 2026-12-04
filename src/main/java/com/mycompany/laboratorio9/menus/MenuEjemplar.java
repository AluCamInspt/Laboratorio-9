package com.mycompany.laboratorio9.menus;

import com.mycompany.laboratorio9.consultas.EjemplarDAO;
import com.mycompany.laboratorio9.consultas.LibroDAO;
import com.mycompany.laboratorio9.datos.EstadoEjemplar;
import com.mycompany.laboratorio9.datos.Libro;
import com.mycompany.laboratorio9.entrada.Entrada;

import jakarta.persistence.PersistenceException;

public class MenuEjemplar {

    public static void ejecutar() {
        int op;
        do {
            System.out.println();
            System.out.println("--- GESTIÓN DE EJEMPLARES ---");
            System.out.println("1. Agregar ejemplar");
            System.out.println("2. Listar ejemplares de un libro");
            System.out.println("3. Eliminar ejemplar");
            System.out.println("0. Volver");
            op = Entrada.leerOpcion("Seleccione una opción: ");
            try {
                switch (op) {
                    case 1 -> agregarEjemplar();
                    case 2 -> listarEjemplares();
                    case 3 -> eliminarEjemplar();
                    case 0 -> { }
                    default -> System.out.println("Opción inválida.");
                }
            } catch (PersistenceException e) {
                System.out.println("Error de base de datos: " + e.getMessage());
            }
        } while (op != 0);
    }

private static void agregarEjemplar() {
    String isbn = Entrada.leerISBN("ISBN del libro: ");
    Libro l = LibroDAO.buscar(isbn);
    if (l == null) {
        System.out.println("No se encontró un libro con ese ISBN.");
    } else {
        int nro = EjemplarDAO.insertar(isbn);
        System.out.println("Ejemplar " + nro + " de \"" + l.getTitulo() + "\" agregado correctamente (estado: "
                + EstadoEjemplar.Disponible + ").");
    }
}

    private static void listarEjemplares() {
        String isbn = Entrada.leerISBN("ISBN del libro: ");
        Libro l = LibroDAO.buscar(isbn);
        if (l == null) {
            System.out.println("No se encontró un libro con ese ISBN.");
        } else {
            EjemplarDAO.listarPorLibro(l);
        }
    }

    private static void eliminarEjemplar() {
        String isbn = Entrada.leerISBN("ISBN del libro: ");
        Libro libro = LibroDAO.buscar(isbn);
        if (libro == null) {
            System.out.println("No se encontró un libro con ese ISBN.");
            return;
        }
        int nro = Entrada.leerEnteroPositivo("Número de ejemplar a eliminar: ");
        if (EjemplarDAO.buscar(isbn, nro) == null) {
            System.out.println("No existe un ejemplar con ese número.");
            return;
        }
        int prestamos = EjemplarDAO.contarPrestamos(isbn, nro);
        if (prestamos > 0) {
            System.out.println("No se puede eliminar el ejemplar " + nro + " de \"" + libro.getTitulo()
                    + "\": tiene " + prestamos + " préstamo(s) registrado(s).");
            return;
        }
        if (Entrada.confirmar("¿Está seguro de eliminar el ejemplar " + nro + " de \"" + libro.getTitulo() + "\"? (S/N): ")) {
            if (EjemplarDAO.eliminar(isbn, nro)) {
                System.out.println("Ejemplar eliminado correctamente.");
            }
        } else {
            System.out.println("Operación cancelada.");
        }
    }
}
