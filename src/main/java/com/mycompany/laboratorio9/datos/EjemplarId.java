package com.mycompany.laboratorio9.datos;

import java.io.Serializable;
import java.util.Objects;

public class EjemplarId implements Serializable {

    private static final long serialVersionUID = 1L;

    private String isbn;
    private int nroEjemplar;

    public EjemplarId() {
    }

    public EjemplarId(String isbn, int nroEjemplar) {
        this.isbn = isbn;
        this.nroEjemplar = nroEjemplar;
    }

    // Hibernate necesita equals y hashCode para comparar claves compuestas.
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        EjemplarId other = (EjemplarId) obj;
        return nroEjemplar == other.nroEjemplar && Objects.equals(isbn, other.isbn);
    }

    @Override
    public int hashCode() {
        return Objects.hash(isbn, nroEjemplar);
    }
}
