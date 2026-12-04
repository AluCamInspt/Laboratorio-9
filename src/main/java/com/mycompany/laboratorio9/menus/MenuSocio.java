package com.mycompany.laboratorio9.menus;

import java.time.LocalDate;

import com.mycompany.laboratorio9.consultas.SocioDAO;
import com.mycompany.laboratorio9.datos.Socio;
import com.mycompany.laboratorio9.entrada.Entrada;

import jakarta.persistence.PersistenceException;

public class MenuSocio {

    public static void ejecutar() {
        int op;
        do {
            System.out.println();
            System.out.println("--- GESTIÓN DE SOCIOS ---");
            System.out.println("1. Agregar socio");
            System.out.println("2. Listar socios");
            System.out.println("3. Buscar socio (por DNI)");
            System.out.println("4. Modificar socio");
            System.out.println("5. Eliminar socio");
            System.out.println("0. Volver");
            op = Entrada.leerOpcion("Seleccione una opción: ");
            try {
                switch (op) {
                    case 1 ->
                        agregarSocio();
                    case 2 ->
                        SocioDAO.listar();
                    case 3 ->
                        buscarSocio();
                    case 4 ->
                        modificarSocio();
                    case 5 ->
                        eliminarSocio();
                    case 0 -> {
                    }
                    default ->
                        System.out.println("Opción inválida.");
                }
            } catch (PersistenceException e) {
                System.out.println("Error de base de datos: " + e.getMessage());
            }
        } while (op != 0);
    }

    private static void agregarSocio() {
        String nombre = Entrada.leerNombre("Nombre: ", true);
        String dni = Entrada.leerDni("DNI: ");
        String telefono = Entrada.leerTexto("Teléfono (ENTER para omitir): ", false);
        LocalDate alta = Entrada.leerFecha("Fecha de alta (aaaa-mm-dd, ENTER = hoy): ", true);

        Socio socio = new Socio(null, nombre, dni, telefono.isEmpty() ? null : telefono, alta);

        int id = SocioDAO.insertar(socio);
        if (id >= 0) {
            System.out.println("Socio agregado correctamente con ID " + id + ".");
        }
    }

    private static void buscarSocio() {
        String dni = Entrada.leerDni("DNI: ");
        Socio s = SocioDAO.buscarPorDni(dni);
        if (s == null) {
            System.out.println("No se encontró un socio con ese DNI.");
            return;
        }
        mostrarSocio(s);
    }

    private static void modificarSocio() {
        String dni = Entrada.leerDni("DNI del socio a modificar: ");
        Socio actual = SocioDAO.buscarPorDni(dni);
        if (actual == null) {
            System.out.println("No se encontró un socio con ese DNI.");

        } else {
            mostrarSocio(actual);
            System.out.println("(ENTER mantiene el valor actual. El DNI y el ID no se pueden modificar.)");

            String nombre = Entrada.leerTexto("Nuevo nombre [" + actual.getNombre() + "]: ", false);
            String telefono = Entrada.leerTexto("Nuevo teléfono [" + Entrada.valor(actual.getTelefono()) + "]: ", false);

            Socio nuevo = new Socio(actual.getIdSocio(),
                    nombre.isEmpty() ? actual.getNombre() : nombre,
                    actual.getDni(),
                    telefono.isEmpty() ? actual.getTelefono() : telefono,
                    actual.getFechaAlta());

            SocioDAO.actualizar(nuevo);
            System.out.println("Socio modificado correctamente.");
        }
    }

    private static void eliminarSocio() {
        int id = Entrada.leerEntero("ID del socio a eliminar: ");
        Socio s = SocioDAO.buscarPorId(id);
        if (s == null) {
            System.out.println("No existe un socio con ese ID.");
        }
        else
        {
        int prestamos = SocioDAO.contarPrestamos(id);
        if (prestamos > 0) {
            System.out.println("No se puede eliminar a " + s.getNombre() + ": tiene " + prestamos
                    + " préstamo(s) asociado(s).");
            return;
        }
        if (Entrada.confirmar("¿Está seguro de eliminar al socio \"" + s.getNombre() + "\"? (S/N): ")) {
            if (SocioDAO.eliminar(id)) {
                System.out.println("Socio eliminado correctamente.");
            }
        } else {
            System.out.println("Operación cancelada.");
        }
        }
    }

    private static void mostrarSocio(Socio s) {
        System.out.println("ID:         " + s.getIdSocio());
        System.out.println("Nombre:     " + s.getNombre());
        System.out.println("DNI:        " + s.getDni());
        System.out.println("Teléfono:   " + Entrada.valor(s.getTelefono()));
        System.out.println("Fecha alta: " + s.getFechaAlta());
    }
}
