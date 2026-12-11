package model;

public abstract class Usuario {
    private String nome;
    private String matricula;

    public Usuario(String nome, String matricula) {
        this.nome = nome;
        this.matricula = matricula;
    }

    public abstract int getLimiteEmprestimos();

    public abstract String getPerfilDescricao();

    public String getNome() { return nome; }
    public String getMatricula() { return matricula; }
}