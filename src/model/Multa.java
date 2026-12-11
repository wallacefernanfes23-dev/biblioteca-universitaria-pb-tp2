package model;

public class Multa {
    private Membro membro;
    private Emprestimo emprestimo;
    private double valor;
    private boolean paga;

    public Multa(Membro membro, Emprestimo emprestimo, double valor) {
        this.membro = membro;
        this.emprestimo = emprestimo;
        this.valor = valor;
        this.paga = false;
    }

    public void quitar() {
        this.paga = true;
    }

    public Membro getMembro() {
        return membro;
    }

    public Emprestimo getEmprestimo() {
        return emprestimo;
    }

    public double getValor() {
        return valor;
    }

    public boolean isPaga() {
        return paga;
    }
}