package model;

public class Bibliotecario extends Usuario {
    public Bibliotecario(String nome, String matricula) {
        super(nome, matricula);
    }

    @Override
    public int getLimiteEmprestimos() {
        return 0;
    }

    @Override
    public String getPerfilDescricao() {
        return "Bibliotecário / Administrador";
    }
}