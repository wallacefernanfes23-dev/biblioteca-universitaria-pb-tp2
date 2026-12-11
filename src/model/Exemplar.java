package model;

public class Exemplar {
    private String codigoPatrimonio;
    private boolean bomEstado;
    private boolean disponivel;
    private Livro livro;

    public Exemplar(String codigoPatrimonio, boolean bomEstado, Livro livro) {
        this.codigoPatrimonio = codigoPatrimonio;
        this.bomEstado = bomEstado;
        this.livro = livro;
        this.disponivel = true;
    }

    public boolean podeSerEmprestado() {
        return disponivel && bomEstado;
    }

    public String getCodigoPatrimonio() {
        return codigoPatrimonio;
    }

    public boolean isBomEstado() {
        return bomEstado;
    }

    public void setBomEstado(boolean bomEstado) {
        this.bomEstado = bomEstado;
    }

    public boolean isDisponivel() {
        return disponivel;
    }

    public void setDisponivel(boolean disponivel) {
        this.disponivel = disponivel;
    }

    public Livro getLivro() {
        return livro;
    }
}