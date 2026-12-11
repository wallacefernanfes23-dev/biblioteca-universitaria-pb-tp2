package app;

import exception.RegraBibliotecaException;
import model.*;
import service.BibliotecaService;

import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

public class Biblioteca {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        BibliotecaService service = new BibliotecaService();

        System.out.println("=======================================================");
        System.out.println("   SISTEMA DE GESTÃO DE BIBLIOTECA UNIVERSITÁRIA");
        System.out.println("=======================================================");

        System.out.print("Informe o seu nome: ");
        String nomeUsuarioSessao = scanner.nextLine();

        Usuario usuarioLogado = selecionarPerfil(scanner, nomeUsuarioSessao, service);

        while (true) {
            boolean isMembro = (usuarioLogado instanceof Membro);
            System.out.println("\n-------------------------------------------------------");
            if (isMembro) {
                System.out.println("MENU DO MEMBRO | Usuário: " + usuarioLogado.getNome() + " [" + usuarioLogado.getPerfilDescricao() + "]");
                System.out.println("1 - Consultar Acervo e Disponibilidade");
                System.out.println("2 - Solicitar Empréstimo");
                System.out.println("3 - Solicitar Devolução");
                System.out.println("4 - Realizar Reserva de Livro");
                System.out.println("9 - Trocar Perfil (Ir para Bibliotecário/Administrador)");
                System.out.println("0 - Sair do Sistema");
            } else {
                System.out.println("MENU DO BIBLIOTECÁRIO | Usuário: " + usuarioLogado.getNome() + " [" + usuarioLogado.getPerfilDescricao() + "]");
                System.out.println("1 - Cadastrar Novo Livro e Exemplares");
                System.out.println("2 - Cadastrar Membro");
                System.out.println("3 - Processar Empréstimo");
                System.out.println("4 - Processar Devolução e Multa");
                System.out.println("5 - Consultar e Quitar Multas");
                System.out.println("6 - Alterar Estado de Conservação do Exemplar");
                System.out.println("7 - Consultar Acervo Completo");
                System.out.println("9 - Trocar Perfil (Ir para Membro)");
                System.out.println("0 - Sair do Sistema");
            }
            System.out.println("-------------------------------------------------------");

            try {
                System.out.print("Digite a opção desejada (ex: 1): ");
                int opcao = lerInteiro(scanner);

                if (opcao == 0) {
                    System.out.println("\nEncerrando o sistema. Até logo, " + usuarioLogado.getNome() + "!");
                    break;
                }

                if (opcao == 9) {
                    if (isMembro) {
                        usuarioLogado = new Bibliotecario(nomeUsuarioSessao, "BIB-01");
                    } else {
                        usuarioLogado = service.getMembroAtivo();
                    }
                    continue;
                }

                if (isMembro) {
                    executarMenuMembro(scanner, service, opcao);
                } else {
                    executarMenuBibliotecario(scanner, service, usuarioLogado, opcao);
                }

            } catch (RegraBibliotecaException e) {
                System.out.println("Aviso: " + e.getMessage());
            } catch (InputMismatchException e) {
                System.out.println("Entrada inválida. Digite apenas números.");
                scanner.nextLine();
            } catch (IndexOutOfBoundsException e) {
                System.out.println("Item selecionado não encontrado.");
            }
        }

        scanner.close();
    }

    private static Usuario selecionarPerfil(Scanner scanner, String nome, BibliotecaService service) {
        while (true) {
            try {
                System.out.println("\nOlá, " + nome + "! Escolha seu perfil de acesso:");
                System.out.println("1 - Membro (Aluno, Professor ou Funcionário)");
                System.out.println("2 - Bibliotecário / Administrador");
                System.out.print("Opção (digite 1 ou 2): ");
                int perfil = lerInteiro(scanner);
                if (perfil == 1) return service.getMembroAtivo();
                if (perfil == 2) return new Bibliotecario(nome, "BIB-01");
                System.out.println("Opção inválida. Digite 1 ou 2.");
            } catch (InputMismatchException e) {
                System.out.println("Digite apenas números (1 ou 2).");
                scanner.nextLine();
            }
        }
    }

    private static void executarMenuMembro(Scanner scanner, BibliotecaService service, int opcao) {
        List<Livro> acervo = service.getAcervo();
        Membro membro = service.getMembroAtivo();

        switch (opcao) {
            case 1:
                System.out.println("\n--- ACERVO DA BIBLIOTECA ---");
                for (int i = 0; i < acervo.size(); i++) {
                    Livro l = acervo.get(i);
                    int disp = l.getQuantidadeDisponiveis();
                    String status = (disp > 0) ? "DISPONÍVEL" : "INDISPONÍVEL";
                    System.out.println((i + 1) + ". [" + status + "] " + l.getTitulo() + " | Autor: " + l.getAutor());
                    System.out.println("   Exemplares disponíveis: " + disp + " de " + l.getExemplares().size());
                }
                break;

            case 2:
                while (true) {
                    try {
                        System.out.println("\n--- SOLICITAR EMPRÉSTIMO (Ativos: " + membro.getEmprestimosAtivos().size() + "/" + membro.getLimiteEmprestimos() + ") ---");
                        listarLivrosSimples(acervo);
                        System.out.print("Escolha o número do livro (ex: 1, ou 0 para voltar): ");
                        int escEmp = lerInteiro(scanner);
                        if (escEmp == 0) break;

                        Livro livroEmp = acervo.get(escEmp - 1);
                        Emprestimo emp = service.realizarEmprestimo(livroEmp);
                        System.out.println("Sucesso! Você retirou '" + livroEmp.getTitulo() + "' (Patrimônio: "
                                + emp.getExemplar().getCodigoPatrimonio() + "). Prazo: " + emp.getPrazoDevolucao());
                    } catch (RegraBibliotecaException e) {
                        System.out.println("Aviso: " + e.getMessage());
                    } catch (InputMismatchException e) {
                        System.out.println("Entrada inválida. Digite apenas números.");
                        scanner.nextLine();
                    } catch (IndexOutOfBoundsException e) {
                        System.out.println("Item selecionado não encontrado.");
                    }
                }
                break;

            case 3:
                while (true) {
                    try {
                        System.out.println("\n--- SOLICITAR DEVOLUÇÃO ---");
                        for (int i = 0; i < acervo.size(); i++) {
                            Livro l = acervo.get(i);
                            System.out.println((i + 1) + " - " + l.getTitulo() + " (Emprestados: " + l.getQuantidadeEmprestados() + ")");
                        }
                        System.out.print("Escolha o número do livro para devolver (ex: 1, ou 0 para voltar): ");
                        int escDev = lerInteiro(scanner);
                        if (escDev == 0) break;

                        Livro livroDev = acervo.get(escDev - 1);
                        System.out.print("Há quantos dias corridos o livro foi retirado? (ex: 10 para prazo normal, ou 18 para atraso): ");
                        int dias = lerInteiro(scanner);

                        Multa multa = service.processarDevolucao(livroDev, dias, true);
                        if (multa != null) {
                            System.out.printf("Devolvido com atraso! Multa gerada: R$ %.2f%n", multa.getValor());
                        } else {
                            System.out.println("Devolução concluída dentro do prazo!");
                        }
                    } catch (RegraBibliotecaException e) {
                        System.out.println("Aviso: " + e.getMessage());
                    } catch (InputMismatchException e) {
                        System.out.println("Entrada inválida. Digite apenas números.");
                        scanner.nextLine();
                    } catch (IndexOutOfBoundsException e) {
                        System.out.println("Item selecionado não encontrado.");
                    }
                }
                break;

            case 4:
                while (true) {
                    try {
                        System.out.println("\n--- REALIZAR RESERVA DE LIVRO ---");
                        for (int i = 0; i < acervo.size(); i++) {
                            Livro l = acervo.get(i);
                            System.out.println((i + 1) + " - " + l.getTitulo() + " (Emprestados: "
                                    + l.getQuantidadeEmprestados() + "/" + l.getExemplares().size() + ")");
                        }
                        System.out.print("Escolha o número do livro para reservar (ex: 3, ou 0 para voltar): ");
                        int escRes = lerInteiro(scanner);
                        if (escRes == 0) break;

                        Livro livroRes = acervo.get(escRes - 1);
                        System.out.print("Informe a data da reserva (ex: 10/12/2026): ");
                        String dataRes = scanner.nextLine();
                        service.realizarReserva(livroRes, dataRes);
                        System.out.println("Reserva de '" + livroRes.getTitulo() + "' confirmada!");
                    } catch (RegraBibliotecaException e) {
                        System.out.println("Aviso: " + e.getMessage());
                    } catch (InputMismatchException e) {
                        System.out.println("Entrada inválida. Digite apenas números.");
                        scanner.nextLine();
                    } catch (IndexOutOfBoundsException e) {
                        System.out.println("Item selecionado não encontrado.");
                    }
                }
                break;

            default:
                System.out.println("Opção inválida.");
        }
    }

    private static void executarMenuBibliotecario(Scanner scanner, BibliotecaService service, Usuario operador, int opcao)
            throws RegraBibliotecaException {
        List<Livro> acervo = service.getAcervo();
        Membro membro = service.getMembroAtivo();

        switch (opcao) {
            case 1:
                System.out.println("\n--- CADASTRAR NOVO LIVRO E EXEMPLARES ---");
                System.out.print("Título do livro (Ou 0 para voltar): ");
                String titulo = scanner.nextLine();
                if (titulo.equals("0")) break;

                System.out.print("Autor: ");
                String autor = scanner.nextLine();
                System.out.print("ISBN (ex: 978-85-508-0460-6): ");
                String isbn = scanner.nextLine();
                System.out.print("Prefixo de patrimônio (ex: PAT-004): ");
                String pat = scanner.nextLine();
                System.out.print("Quantidade de exemplares físicos: ");
                int qtd = lerInteiro(scanner);

                service.cadastrarLivroComExemplares(operador, titulo, autor, isbn, pat, qtd);
                System.out.println("Livro e " + qtd + " exemplar(es) cadastrados com sucesso!");
                break;

            case 2:
                System.out.println("\n--- CADASTRAR MEMBRO ---");
                System.out.print("Nome completo (Ou 0 para voltar): ");
                String nome = scanner.nextLine();
                if (nome.equals("0")) break;

                System.out.print("Matrícula (ex: 2026205): ");
                String mat = scanner.nextLine();
                System.out.print("Tipo (ex: Aluno, Professor ou Funcionário): ");
                String tipo = scanner.nextLine();

                service.cadastrarMembro(operador, nome, mat, tipo);
                System.out.println("Membro " + nome + " cadastrado e definido como ativo!");
                break;

            case 3:
                while (true) {
                    try {
                        System.out.println("\n--- PROCESSAR EMPRÉSTIMO (Membro: " + membro.getNome() + " | Ativos: "
                                + membro.getEmprestimosAtivos().size() + "/" + membro.getLimiteEmprestimos() + ") ---");
                        listarLivrosSimples(acervo);
                        System.out.print("Escolha o número do livro (Ou 0 para voltar): ");
                        int escEmp = lerInteiro(scanner);
                        if (escEmp == 0) break;

                        Emprestimo emp = service.realizarEmprestimo(acervo.get(escEmp - 1));
                        System.out.println("Empréstimo registrado! Exemplar: " + emp.getExemplar().getCodigoPatrimonio()
                                + " | Devolução até: " + emp.getPrazoDevolucao());
                    } catch (RegraBibliotecaException e) {
                        System.out.println("Aviso: " + e.getMessage());
                    } catch (InputMismatchException e) {
                        System.out.println("Entrada inválida. Digite apenas números.");
                        scanner.nextLine();
                    } catch (IndexOutOfBoundsException e) {
                        System.out.println("Item selecionado não encontrado.");
                    }
                }
                break;

            case 4:
                while (true) {
                    try {
                        System.out.println("\n--- PROCESSAR DEVOLUÇÃO E MULTA ---");
                        for (int i = 0; i < acervo.size(); i++) {
                            Livro l = acervo.get(i);
                            System.out.println((i + 1) + " - " + l.getTitulo() + " (Emprestados: " + l.getQuantidadeEmprestados() + ")");
                        }
                        System.out.print("Escolha o número do livro devolvido (Ou 0 para voltar): ");
                        int escDev = lerInteiro(scanner);
                        if (escDev == 0) break;

                        Livro livroSel = acervo.get(escDev - 1);
                        System.out.print("Quantos dias corridos se passaram desde a retirada? (ex: 12 sem atraso, ou 18 com atraso): ");
                        int dias = lerInteiro(scanner);

                        System.out.print("O exemplar voltou em boas condições? (digite S para Sim ou N para Não): ");
                        String respEstado = scanner.nextLine().trim();
                        if (!respEstado.equalsIgnoreCase("S") && !respEstado.equalsIgnoreCase("N")) {
                            throw new RegraBibliotecaException("Resposta inválida. Digite apenas S ou N.");
                        }
                        boolean intacto = respEstado.equalsIgnoreCase("S");

                        Multa multa = service.processarDevolucao(livroSel, dias, intacto);
                        if (multa != null) {
                            System.out.printf("Devolução com atraso! Multa gerada: R$ %.2f%n", multa.getValor());
                        } else {
                            System.out.println("Devolução concluída dentro do prazo. Sem multas.");
                        }
                        if (!intacto) {
                            System.out.println("Aviso: exemplar bloqueado para empréstimo por dano.");
                        }
                    } catch (RegraBibliotecaException e) {
                        System.out.println("Aviso: " + e.getMessage());
                    } catch (InputMismatchException e) {
                        System.out.println("Entrada inválida. Digite apenas números.");
                        scanner.nextLine();
                    } catch (IndexOutOfBoundsException e) {
                        System.out.println("Item selecionado não encontrado.");
                    }
                }
                break;

            case 5:
                System.out.println("\n--- CONSULTAR E QUITAR MULTAS ---");
                double saldo = membro.getTotalMultasPendentes();
                System.out.printf("Membro: %s | Saldo de multas: R$ %.2f%n", membro.getNome(), saldo);
                if (saldo > 0) {
                    System.out.print("Digite 1 para quitar a multa (ou 0 para voltar): ");
                    if (lerInteiro(scanner) == 1) {
                        service.quitarMultasMembro(operador);
                        System.out.println("Multa quitada com sucesso!");
                    }
                }
                break;

            case 6:
                while (true) {
                    try {
                        System.out.println("\n--- ALTERAR CONSERVAÇÃO DO EXEMPLAR ---");
                        for (int i = 0; i < acervo.size(); i++) {
                            Livro l = acervo.get(i);
                            System.out.println((i + 1) + " - " + l.getTitulo());
                            for (int j = 0; j < l.getExemplares().size(); j++) {
                                Exemplar ex = l.getExemplares().get(j);
                                System.out.println("   [" + (j + 1) + "] " + ex.getCodigoPatrimonio() + " - "
                                        + (ex.isBomEstado() ? "Adequado" : "Danificado"));
                            }
                        }
                        System.out.print("Escolha o número do livro (ex: 1, ou 0 para voltar): ");
                        int escLivro = lerInteiro(scanner);
                        if (escLivro == 0) break;

                        Livro livroSel = acervo.get(escLivro - 1);
                        System.out.print("Escolha o número do exemplar (ex: 1): ");
                        int escEx = lerInteiro(scanner);
                        Exemplar exSel = livroSel.getExemplares().get(escEx - 1);

                        service.alterarConservacaoExemplar(operador, exSel);
                        System.out.println("Estado de " + exSel.getCodigoPatrimonio() + " alterado para: "
                                + (exSel.isBomEstado() ? "Adequado" : "Danificado"));
                    } catch (InputMismatchException e) {
                        System.out.println("Entrada inválida. Digite apenas números.");
                        scanner.nextLine();
                    } catch (IndexOutOfBoundsException e) {
                        System.out.println("Item selecionado não encontrado.");
                    }
                }
                break;

            case 7:
                System.out.println("\n--- CONSULTA DE ACERVO COMPLETO ---");
                for (int i = 0; i < acervo.size(); i++) {
                    Livro l = acervo.get(i);
                    int disp = l.getQuantidadeDisponiveis();
                    String status = (disp > 0) ? "DISPONÍVEL" : "INDISPONÍVEL";
                    System.out.println((i + 1) + ". [" + status + "] " + l.getTitulo() + " | Autor: " + l.getAutor() + " | ISBN: " + l.getIsbn());
                    for (Exemplar ex : l.getExemplares()) {
                        System.out.println("   -> " + ex.getCodigoPatrimonio()
                                + " | Status: " + (ex.isDisponivel() ? "Livre" : "Emprestado")
                                + " | Conservação: " + (ex.isBomEstado() ? "Adequado" : "Danificado"));
                    }
                }
                break;

            default:
                System.out.println("Opção inválida.");
        }
    }

    private static void listarLivrosSimples(List<Livro> acervo) {
        for (int i = 0; i < acervo.size(); i++) {
            Livro l = acervo.get(i);
            int disp = l.getQuantidadeDisponiveis();
            String status = (disp > 0) ? "DISPONÍVEL" : "INDISPONÍVEL";
            System.out.println((i + 1) + " - [" + status + "] " + l.getTitulo() + " (Livres: " + disp + ")");
        }
    }

    private static int lerInteiro(Scanner scanner) {
        int valor = scanner.nextInt();
        scanner.nextLine();
        return valor;
    }
}