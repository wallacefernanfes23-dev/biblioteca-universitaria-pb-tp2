package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Emprestimo {
    public static final int PRAZO_DEVOLUCAO_DIAS = 14;

    private Exemplar exemplar;
    private Membro membro;
    private LocalDate dataRetirada;
    private LocalDate prazoDevolucao;
    private LocalDate dataEfetivaDevolucao;
    private boolean ativo;

    public Emprestimo(Exemplar exemplar, Membro membro, LocalDate dataRetirada) {
        this.exemplar = exemplar;
        this.membro = membro;
        this.dataRetirada = dataRetirada;
        this.prazoDevolucao = dataRetirada.plusDays(PRAZO_DEVOLUCAO_DIAS);
        this.ativo = true;
    }

    public long encerrar(LocalDate dataDevolucao) {
        this.dataEfetivaDevolucao = dataDevolucao;
        this.ativo = false;
        if (dataDevolucao.isAfter(prazoDevolucao)) {
            return ChronoUnit.DAYS.between(prazoDevolucao, dataDevolucao);
        }
        return 0;
    }

    public Exemplar getExemplar() {
        return exemplar;
    }

    public Membro getMembro() {
        return membro;
    }

    public LocalDate getDataRetirada() {
        return dataRetirada;
    }

    public LocalDate getPrazoDevolucao() {
        return prazoDevolucao;
    }

    public LocalDate getDataEfetivaDevolucao() {
        return dataEfetivaDevolucao;
    }

    public boolean isAtivo() {
        return ativo;
    }
}