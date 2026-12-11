package model;

import java.util.ArrayList;
import java.util.List;

public class Livro {
    private String titulo;
    private String autor;
    private String isbn;
    private List<Exemplar> exemplares;

    public Livro(String titulo, String autor, String isbn) {
        this.titulo = titulo;
        this.autor = autor;
        this.isbn = isbn;
        this.exemplares = new ArrayList<>();
    }

    public Exemplar adicionarExemplar(String codigoPatrimonio, boolean bomEstado) {
        Exemplar exemplar = new Exemplar(codigoPatrimonio, bomEstado, this);
        this.exemplares.add(exemplar);
        return exemplar;
    }

    public int getQuantidadeDisponiveis() {
        int count = 0;
        for (Exemplar ex : exemplares) {
            if (ex.podeSerEmprestado()) {
                count++;
            }
        }
        return count;
    }

    public int getQuantidadeEmprestados() {
        int count = 0;
        for (Exemplar ex : exemplares) {
            if (!ex.isDisponivel()) {
                count++;
            }
        }
        return count;
    }

    public Exemplar buscarPrimeiroExemplarDisponivel() {
        for (Exemplar ex : exemplares) {
            if (ex.podeSerEmprestado()) {
                return ex;
            }
        }
        return null;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getAutor() {
        return autor;
    }

    public String getIsbn() {
        return isbn;
    }

    public List<Exemplar> getExemplares() {
        return exemplares;
    }
}