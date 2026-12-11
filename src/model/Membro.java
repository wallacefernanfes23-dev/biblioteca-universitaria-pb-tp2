package model;

import java.util.ArrayList;
import java.util.List;

public class Membro extends Usuario {
    private String tipo;
    private boolean cadastroValido;
    private List<Emprestimo> emprestimosAtivos;
    private List<Multa> multas;

    public Membro(String nome, String matricula, String tipo) {
        super(nome, matricula);
        this.tipo = tipo;
        this.cadastroValido = true;
        this.emprestimosAtivos = new ArrayList<>();
        this.multas = new ArrayList<>();
    }

    @Override
    public int getLimiteEmprestimos() {
        return 3;
    }

    @Override
    public String getPerfilDescricao() {
        return "Membro (" + tipo + ")";
    }

    public boolean jaPossuiLivroEmprestado(Livro livro) {
        for (Emprestimo emp : emprestimosAtivos) {
            if (emp.getExemplar().getLivro().equals(livro)) {
                return true;
            }
        }
        return false;
    }

    public double getTotalMultasPendentes() {
        double total = 0.0;
        for (Multa m : multas) {
            if (!m.isPaga()) {
                total += m.getValor();
            }
        }
        return total;
    }

    public void quitarTodasMultas() {
        for (Multa m : multas) {
            if (!m.isPaga()) {
                m.quitar();
            }
        }
    }

    public void adicionarEmprestimo(Emprestimo emp) {
        this.emprestimosAtivos.add(emp);
    }

    public void removerEmprestimo(Emprestimo emp) {
        this.emprestimosAtivos.remove(emp);
    }

    public void adicionarMulta(Multa multa) {
        this.multas.add(multa);
    }

    public String getTipo() {
        return tipo;
    }

    public boolean isCadastroValido() {
        return cadastroValido;
    }

    public List<Emprestimo> getEmprestimosAtivos() {
        return emprestimosAtivos;
    }

    public List<Multa> getMultas() {
        return multas;
    }
}