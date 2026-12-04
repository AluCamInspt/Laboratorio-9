package com.mycompany.laboratorio9.datos;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;


@Entity
@Table(name = "LIBRO")
public class Libro {

    @Id
    @Column(name = "ISBN", length = 20)
    private String isbn;

    @Column(name = "titulo", nullable = false)
    private String titulo;

    @Column(name = "autor", nullable = false)
    private String autor;

    @Column(name = "editorial")
    private String editorial;

    @Column(name = "anio_publicacion")
    private Integer anioPublicacion;

    @OneToMany(mappedBy = "libro", cascade = CascadeType.REMOVE)
    private Set<Ejemplar> ejemplares = new HashSet<>();

    public Libro() {
    }

    public Libro(String isbn, String titulo, String autor, String editorial, Integer anioPublicacion) {
        this.isbn = isbn;
        this.titulo = titulo;
        this.autor = autor;
        this.editorial = editorial;
        this.anioPublicacion = anioPublicacion;
    }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }

    public String getEditorial() { return editorial; }
    public void setEditorial(String editorial) { this.editorial = editorial; }

    public Integer getAnioPublicacion() { return anioPublicacion; }
    public void setAnioPublicacion(Integer anioPublicacion) { this.anioPublicacion = anioPublicacion; }

    public Set<Ejemplar> getEjemplares() { return ejemplares; }
    public void setEjemplares(Set<Ejemplar> ejemplares) { this.ejemplares = ejemplares; }


    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Libro)) {
            return false;
        }
        Libro otro = (Libro) obj;
        return isbn != null && isbn.equals(otro.getIsbn());
    }

    @Override
    public int hashCode() {
        return isbn == null ? 0 : isbn.hashCode();
    }
}
