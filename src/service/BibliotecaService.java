package service;

import exception.RegraBibliotecaException;
import model.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BibliotecaService {
    public static final double VALOR_MULTA_DIARIA = 2.50;

    private List<Livro> acervo;
    private List<Usuario> usuarios;
    private List<Emprestimo> emprestimos;
    private List<Reserva> reservas;
    private List<Multa> multas;

    private Membro membroAtivo;

    public BibliotecaService() {
        this.acervo = new ArrayList<>();
        this.usuarios = new ArrayList<>();
        this.emprestimos = new ArrayList<>();
        this.reservas = new ArrayList<>();
        this.multas = new ArrayList<>();
        carregarDadosIniciais();
    }

    private void carregarDadosIniciais() {
        Membro membroPadrao = new Membro("Fernando Santos", "2026100", "Aluno");
        this.usuarios.add(membroPadrao);
        this.membroAtivo = membroPadrao;

        Livro l1 = new Livro("Engenharia de Software Moderna", "Marco Tulio Valente", "978-65-00-12345-6");
        l1.adicionarExemplar("PAT-001-A", true);
        l1.adicionarExemplar("PAT-001-B", true);
        Exemplar ex1C = l1.adicionarExemplar("PAT-001-C", true);
        ex1C.setDisponivel(false);
        acervo.add(l1);

        Livro l2 = new Livro("Código Limpo (Clean Code)", "Robert C. Martin", "978-85-7608-267-5");
        l2.adicionarExemplar("PAT-002-A", true);
        l2.adicionarExemplar("PAT-002-B", true);
        acervo.add(l2);

        Livro l3 = new Livro("Java Efetivo", "Joshua Bloch", "978-85-508-0462-0");
        Exemplar ex3A = l3.adicionarExemplar("PAT-003-A", true);
        ex3A.setDisponivel(false);
        acervo.add(l3);
    }

    public void cadastrarLivroComExemplares(Usuario operador, String titulo, String autor, String isbn, String prefixoPatrimonio, int qtd)
            throws RegraBibliotecaException {
        validarBibliotecario(operador);
        if (qtd <= 0) {
            throw new RegraBibliotecaException("A quantidade de exemplares precisa ser maior que zero.");
        }
        Livro novoLivro = new Livro(titulo, autor, isbn);
        for (int i = 1; i <= qtd; i++) {
            novoLivro.adicionarExemplar(prefixoPatrimonio + "-" + i, true);
        }
        acervo.add(novoLivro);
    }

    public void cadastrarMembro(Usuario operador, String nome, String matricula, String tipo)
            throws RegraBibliotecaException {
        validarBibliotecario(operador);
        Membro novo = new Membro(nome, matricula, tipo);
        usuarios.add(novo);
        this.membroAtivo = novo;
    }

    public Emprestimo realizarEmprestimo(Livro livro) throws RegraBibliotecaException {
        if (!membroAtivo.isCadastroValido()) {
            throw new RegraBibliotecaException("Empréstimo negado: cadastro inválido.");
        }
        if (membroAtivo.jaPossuiLivroEmprestado(livro)) {
            throw new RegraBibliotecaException("Empréstimo negado: já existe um exemplar deste livro emprestado para este membro.");
        }
        if (membroAtivo.getEmprestimosAtivos().size() >= membroAtivo.getLimiteEmprestimos()) {
            throw new RegraBibliotecaException("Empréstimo negado: limite de " + membroAtivo.getLimiteEmprestimos() + " livros atingido.");
        }

        Exemplar exemplarLivre = livro.buscarPrimeiroExemplarDisponivel();
        if (exemplarLivre == null) {
            throw new RegraBibliotecaException("Empréstimo negado: nenhum exemplar disponível ou em bom estado.");
        }

        Emprestimo emp = new Emprestimo(exemplarLivre, membroAtivo, LocalDate.now());
        exemplarLivre.setDisponivel(false);
        membroAtivo.adicionarEmprestimo(emp);
        emprestimos.add(emp);

        Reserva res = buscarReservaAtiva(livro);
        if (res != null) {
            res.encerrar();
        }
        return emp;
    }

    public Multa processarDevolucao(Livro livro, int diasCorridos, boolean voltouIntacto) throws RegraBibliotecaException {
        if (diasCorridos < 0) {
            throw new RegraBibliotecaException("A quantidade de dias não pode ser negativa.");
        }

        Emprestimo empAlvo = null;
        for (Emprestimo emp : emprestimos) {
            if (emp.isAtivo() && emp.getExemplar().getLivro().equals(livro)) {
                empAlvo = emp;
                break;
            }
        }

        if (empAlvo == null) {
            Exemplar exEmprestado = null;
            for (Exemplar ex : livro.getExemplares()) {
                if (!ex.isDisponivel()) {
                    exEmprestado = ex;
                    break;
                }
            }
            if (exEmprestado == null) {
                throw new RegraBibliotecaException("Não há exemplares emprestados deste livro.");
            }
            exEmprestado.setDisponivel(true);
            exEmprestado.setBomEstado(voltouIntacto);
            if (diasCorridos > Emprestimo.PRAZO_DEVOLUCAO_DIAS) {
                long atraso = diasCorridos - Emprestimo.PRAZO_DEVOLUCAO_DIAS;
                Multa m = new Multa(membroAtivo, null, atraso * VALOR_MULTA_DIARIA);
                membroAtivo.adicionarMulta(m);
                multas.add(m);
                return m;
            }
            return null;
        }

        LocalDate dataDevolucaoSimulada = empAlvo.getDataRetirada().plusDays(diasCorridos);
        long diasAtraso = empAlvo.encerrar(dataDevolucaoSimulada);

        Exemplar ex = empAlvo.getExemplar();
        ex.setDisponivel(true);
        ex.setBomEstado(voltouIntacto);
        empAlvo.getMembro().removerEmprestimo(empAlvo);

        if (diasAtraso > 0) {
            double valor = diasAtraso * VALOR_MULTA_DIARIA;
            Multa multa = new Multa(empAlvo.getMembro(), empAlvo, valor);
            empAlvo.getMembro().adicionarMulta(multa);
            multas.add(multa);
            return multa;
        }
        return null;
    }

    public Reserva realizarReserva(Livro livro, String dataReserva) throws RegraBibliotecaException {
        if (!membroAtivo.isCadastroValido()) {
            throw new RegraBibliotecaException("Reserva bloqueada: cadastro inválido.");
        }
        if (membroAtivo.jaPossuiLivroEmprestado(livro)) {
            throw new RegraBibliotecaException("Reserva bloqueada: você já está com este livro emprestado.");
        }
        if (livro.getQuantidadeEmprestados() == 0) {
            throw new RegraBibliotecaException("Reserva bloqueada: todos os exemplares estão disponíveis. Solicite o empréstimo diretamente.");
        }
        Reserva existente = buscarReservaAtiva(livro);
        if (existente != null) {
            throw new RegraBibliotecaException("Já existe uma reserva ativa para este livro em " + existente.getDataReserva() + ".");
        }

        Reserva nova = new Reserva(livro, membroAtivo, dataReserva);
        reservas.add(nova);
        return nova;
    }

    public void alterarConservacaoExemplar(Usuario operador, Exemplar exemplar) throws RegraBibliotecaException {
        validarBibliotecario(operador);
        exemplar.setBomEstado(!exemplar.isBomEstado());
    }

    public void quitarMultasMembro(Usuario operador) throws RegraBibliotecaException {
        validarBibliotecario(operador);
        membroAtivo.quitarTodasMultas();
    }

    private void validarBibliotecario(Usuario operador) throws RegraBibliotecaException {
        if (!(operador instanceof Bibliotecario)) {
            throw new RegraBibliotecaException("Acesso negado: operação exclusiva do Bibliotecário/Administrador.");
        }
    }

    private Reserva buscarReservaAtiva(Livro livro) {
        for (Reserva r : reservas) {
            if (r.isAtiva() && r.getLivro().equals(livro)) {
                return r;
            }
        }
        return null;
    }

    public List<Livro> getAcervo() {
        return acervo;
    }

    public Membro getMembroAtivo() {
        return membroAtivo;
    }
}