package com.mycompany.laboratorio9.datos;

import java.util.HashSet;
import java.util.Set;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "EJEMPLAR")
@IdClass(EjemplarId.class)
public class Ejemplar {

    @Id
    @Column(name = "ISBN", length = 20)
    private String isbn;

    @Id
    @Column(name = "nro_ejemplar")
    private int nroEjemplar;
    @Enumerated(EnumType.STRING)    
    @Column(name = "estado")
    private EstadoEjemplar estado;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ISBN", insertable = false, updatable = false)
    private Libro libro;

    @OneToMany(mappedBy = "ejemplar")
    private Set<Prestamo> prestamos = new HashSet<>();

    public Ejemplar() {
    }

    public Ejemplar(String isbn, int nroEjemplar, EstadoEjemplar estado) {
        this.isbn = isbn;
        this.nroEjemplar = nroEjemplar;
        this.estado = estado;
    }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public int getNroEjemplar() { return nroEjemplar; }
    public void setNroEjemplar(int nroEjemplar) { this.nroEjemplar = nroEjemplar; }

    public EstadoEjemplar getEstado() { return estado; }

    public void setEstado(EstadoEjemplar estado) { this.estado = estado; }

    public Libro getLibro() { return libro; }
    public void setLibro(Libro libro) { this.libro = libro; }

    public Set<Prestamo> getPrestamos() { return prestamos; }
    public void setPrestamos(Set<Prestamo> prestamos) { this.prestamos = prestamos; }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Ejemplar)) {
            return false;
        }
        Ejemplar otro = (Ejemplar) obj;
        return nroEjemplar == otro.getNroEjemplar() && isbn != null && isbn.equals(otro.getIsbn());
    }

    @Override
    public int hashCode() {
        return 31 * (isbn == null ? 0 : isbn.hashCode()) + nroEjemplar;
    }
}
