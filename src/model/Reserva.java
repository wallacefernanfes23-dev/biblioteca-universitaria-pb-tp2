package model;

public class Reserva {
    private Livro livro;
    private Membro membro;
    private String dataReserva;
    private boolean ativa;

    public Reserva(Livro livro, Membro membro, String dataReserva) {
        this.livro = livro;
        this.membro = membro;
        this.dataReserva = dataReserva;
        this.ativa = true;
    }

    public void encerrar() {
        this.ativa = false;
    }

    public Livro getLivro() {
        return livro;
    }

    public Membro getMembro() {
        return membro;
    }

    public String getDataReserva() {
        return dataReserva;
    }

    public boolean isAtiva() {
        return ativa;
    }
}