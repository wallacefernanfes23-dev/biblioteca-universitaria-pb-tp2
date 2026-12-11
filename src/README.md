# Sistema de Gestão de Biblioteca Universitária

Aplicação console em Java desenvolvida sob o paradigma da Programação Orientada a Objetos (POO) para gerenciar o acervo, a circulação de exemplares físicos e os usuários de uma biblioteca universitária.

## Autores
* Wallace Clem Fernandes dos Santos
* Ibrahim Nagib Karam Neto

## Funcionalidades

* **Consulta de Acervo:** Visualização simplificada para membros (disponibilidade por título) e detalhada para bibliotecários (ISBN, códigos de patrimônio individuais e estado de conservação).
* **Empréstimos:** Controle de limite de até 3 empréstimos simultâneos por membro, bloqueio de títulos duplicados e cálculo automático do prazo de 14 dias corridos.
* **Devoluções e Multas:** Encerramento de empréstimos, atualização do estado físico do exemplar e cálculo automático de multa diária (R$ 2,50/dia) em caso de atraso, com opção de quitação pelo bibliotecário.
* **Reservas:** Vinculação de reservas ao título do livro, permitidas apenas quando existem exemplares atualmente emprestados.
* **Gestão Administrativa:** Cadastro de livros com múltiplos exemplares, cadastro de membros e alteração do estado de conservação (adequado ou danificado).

## Estrutura do Repositório

```text
├── docs/                  # Documentação UML (Diagrama de Classes, Sequência e Comunicação) e relatório de rastreabilidade
└── src/
    ├── app/               # Interface de console e controle de menus (Biblioteca.java)
    ├── exception/         # Exceções customizadas de regra de negócio (RegraBibliotecaException.java)
    ├── model/             # Classes de domínio (Usuario, Membro, Bibliotecario, Livro, Exemplar, Emprestimo, Reserva, Multa)
    └── service/           # Regras de negócio e manipulação de coleções (BibliotecaService.java)
