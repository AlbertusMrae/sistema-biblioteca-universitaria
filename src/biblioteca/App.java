package biblioteca;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

import biblioteca.excecao.RegraNegocioException;
import biblioteca.modelo.Aluno;
import biblioteca.modelo.Biblioteca;
import biblioteca.modelo.Bibliotecario;
import biblioteca.modelo.Emprestimo;
import biblioteca.modelo.EstadoConservacao;
import biblioteca.modelo.Exemplar;
import biblioteca.modelo.Funcionario;
import biblioteca.modelo.Livro;
import biblioteca.modelo.Membro;
import biblioteca.modelo.Multa;
import biblioteca.modelo.Professor;
import biblioteca.modelo.Reserva;

/**
 * Programa standalone do Sistema de Gestão de Biblioteca Universitária (TP2).
 */
public class App {

    public static void main(String[] args) {
        Biblioteca biblioteca = new Biblioteca();
        Bibliotecario bibliotecario = new Bibliotecario("Marta Souza", "B001", "RF-1020");
        carregarDadosIniciais(biblioteca, bibliotecario);

        try (Scanner scanner = new Scanner(System.in)) {
            boolean executar = true;
            while (executar) {
                imprimirMenu();
                String opcao = scanner.nextLine().trim();
                System.out.println();
                try {
                    switch (opcao) {
                    case "1":
                        consultarAcervo(biblioteca, scanner);
                        break;
                    case "2":
                        listarMembros(biblioteca);
                        break;
                    case "3":
                        realizarEmprestimo(biblioteca, bibliotecario, scanner);
                        break;
                    case "4":
                        realizarDevolucao(biblioteca, bibliotecario, scanner);
                        break;
                    case "5":
                        realizarReserva(biblioteca, scanner);
                        break;
                    case "6":
                        operacoesAdministrativas(biblioteca, bibliotecario, scanner);
                        break;
                    case "7":
                        exibirResumo(biblioteca);
                        break;
                    case "8":
                        executarDemonstracaoGuiada(scanner);
                        break;
                    case "0":
                        executar = false;
                        System.out.println("Encerrado.");
                        break;
                    default:
                        System.out.println("Opção inválida.");
                    }
                } catch (RegraNegocioException e) {
                    System.out.println("Regra de negócio: " + e.getMessage());
                } catch (IllegalArgumentException | IllegalStateException e) {
                    System.out.println("Entrada inválida: " + e.getMessage());
                } catch (Exception e) {
                    System.out.println("Erro inesperado: " + e.getMessage());
                }
                System.out.println();
            }
        }
    }

    private static void imprimirMenu() {
        System.out.println("=== Biblioteca Universitária ===");
        System.out.println("1. Consultar acervo e disponibilidade");
        System.out.println("2. Listar membros (polimorfismo)");
        System.out.println("3. Realizar empréstimo");
        System.out.println("4. Realizar devolução");
        System.out.println("5. Realizar reserva");
        System.out.println("6. Regularizar exemplar / Pagar multa");
        System.out.println("7. Resumo (empréstimos ativos, reservas e multas)");
        System.out.println("8. Demonstração guiada (passo a passo)");
        System.out.println("0. Sair");
        System.out.print("Opção: ");
    }

    private static void carregarDadosIniciais(Biblioteca biblioteca, Bibliotecario bib) {
        try {
            Livro cleanCode = new Livro("Código Limpo", "Robert C. Martin", "9780132350884");
            biblioteca.cadastrarLivro(bib, cleanCode);
            biblioteca.cadastrarExemplar(bib, "9780132350884", new Exemplar("EX-001", EstadoConservacao.BOM, cleanCode));
            biblioteca.cadastrarExemplar(bib, "9780132350884", new Exemplar("EX-002", EstadoConservacao.DANIFICADO, cleanCode));
            biblioteca.cadastrarExemplar(bib, "9780132350884", new Exemplar("EX-003", EstadoConservacao.BOM, cleanCode));
            biblioteca.cadastrarExemplar(bib, "9780132350884", new Exemplar("EX-004", EstadoConservacao.BOM, cleanCode));
            biblioteca.cadastrarExemplar(bib, "9780132350884", new Exemplar("EX-005", EstadoConservacao.BOM, cleanCode));

            Livro ddd = new Livro("Domain-Driven Design", "Eric Evans", "9780321125217");
            biblioteca.cadastrarLivro(bib, ddd);
            biblioteca.cadastrarExemplar(bib, "9780321125217", new Exemplar("EX-101", EstadoConservacao.BOM, ddd));
            biblioteca.cadastrarExemplar(bib, "9780321125217", new Exemplar("EX-102", EstadoConservacao.BOM, ddd));

            biblioteca.cadastrarMembro(bib, new Aluno("Ana Lima", "A001", "Engenharia de Software"));
            biblioteca.cadastrarMembro(bib, new Professor("Bia Prado", "P001", "Computação"));
            biblioteca.cadastrarMembro(bib, new Funcionario("Caio Nunes", "F001", "Secretaria Acadêmica"));
        } catch (RegraNegocioException e) {
            System.out.println("Erro ao carregar dados iniciais: " + e.getMessage());
        }
    }

    private static void consultarAcervo(Biblioteca biblioteca, Scanner scanner) {
        System.out.print("Termo (título, autor, ISBN ou vazio = todos): ");
        String termo = scanner.nextLine();
        List<Livro> livros = biblioteca.consultarAcervo(termo);
        if (livros.isEmpty()) {
            System.out.println("Nenhum livro encontrado.");
            return;
        }
        for (Livro livro : livros) {
            System.out.println("- " + livro);
            for (Exemplar ex : livro.getExemplares()) {
                System.out.println("    " + ex);
            }
        }
    }

    private static void listarMembros(Biblioteca biblioteca) {
        Membro[] comunidade = biblioteca.getMembros().toArray(new Membro[0]);
        System.out.println("Membros cadastrados:");
        for (Membro membro : comunidade) {
            System.out.println("- [" + membro.getTipo() + "] " + membro.obterDescricaoPerfil());
        }
    }

    private static void realizarEmprestimo(Biblioteca biblioteca, Bibliotecario bib, Scanner scanner)
            throws RegraNegocioException {
        System.out.print("Matrícula do membro (ex.: A001, P001, F001): ");
        String matricula = scanner.nextLine().trim();
        System.out.print("Código do exemplar (ex.: EX-001, EX-002): ");
        String patrimonio = scanner.nextLine().trim();

        Emprestimo emp = biblioteca.emprestar(bib, matricula, patrimonio, LocalDate.now());
        System.out.println("Empréstimo realizado: " + emp);
    }

    private static void realizarDevolucao(Biblioteca biblioteca, Bibliotecario bib, Scanner scanner)
            throws RegraNegocioException {
        System.out.print("Código do exemplar a devolver (ex.: EX-001): ");
        String patrimonio = scanner.nextLine().trim();
        System.out.print("Dias após o prazo de devolução (0 = no prazo): ");
        String diasTexto = scanner.nextLine().trim();
        int diasAtraso = diasTexto.isEmpty() ? 0 : Integer.parseInt(diasTexto);

        Emprestimo ativo = biblioteca.buscarEmprestimoAtivo(patrimonio);
        LocalDate dataDevolucao = diasAtraso > 0
                ? ativo.getPrazoDevolucao().plusDays(diasAtraso)
                : LocalDate.now();

        Emprestimo encerrado = biblioteca.devolver(bib, patrimonio, dataDevolucao);
        System.out.println("Devolução registrada: " + encerrado);
        Multa multa = biblioteca.buscarMultaPorEmprestimo(encerrado);
        if (multa != null) {
            System.out.println("Multa gerada: " + multa);
        } else {
            System.out.println("Devolvido dentro do prazo (sem multa).");
        }
    }

    private static void realizarReserva(Biblioteca biblioteca, Scanner scanner) throws RegraNegocioException {
        System.out.print("Matrícula do membro (ex.: P001): ");
        String matricula = scanner.nextLine().trim();
        System.out.print("ISBN do livro (ex.: 9780132350884 ou 9780321125217): ");
        String isbn = scanner.nextLine().trim();

        Reserva reserva = biblioteca.reservar(matricula, isbn, LocalDate.now());
        System.out.println("Reserva realizada: " + reserva);
    }

    private static void operacoesAdministrativas(Biblioteca biblioteca, Bibliotecario bib, Scanner scanner)
            throws RegraNegocioException {
        System.out.println("1. Regularizar exemplar para BOM");
        System.out.println("2. Registrar pagamento de multas pendentes");
        System.out.print("Escolha: ");
        String escolha = scanner.nextLine().trim();

        if ("1".equals(escolha)) {
            System.out.print("Código do exemplar (ex.: EX-002): ");
            String patrimonio = scanner.nextLine().trim();
            biblioteca.regularizarExemplar(bib, patrimonio, EstadoConservacao.BOM);
            System.out.println("Exemplar " + patrimonio + " regularizado para BOM.");
        } else if ("2".equals(escolha)) {
            int pagas = 0;
            for (Multa multa : biblioteca.getMultas()) {
                if (multa.estaPendente()) {
                    biblioteca.registrarPagamentoMulta(bib, multa);
                    System.out.println("Paga: " + multa);
                    pagas++;
                }
            }
            if (pagas == 0) {
                System.out.println("Não há multas pendentes.");
            }
        } else {
            System.out.println("Opção inválida.");
        }
    }

    private static void exibirResumo(Biblioteca biblioteca) {
        List<Emprestimo> ativos = biblioteca.listarEmprestimosAtivos();
        System.out.println("Empréstimos ativos (" + ativos.size() + "):");
        ativos.forEach(e -> System.out.println("  - " + e));

        System.out.println("Reservas (" + biblioteca.getReservas().size() + "):");
        biblioteca.getReservas().forEach(r -> System.out.println("  - " + r));

        System.out.println("Multas (" + biblioteca.getMultas().size() + "):");
        biblioteca.getMultas().forEach(m -> System.out.println("  - " + m));
    }

    private static void executarDemonstracaoGuiada(Scanner scanner) throws RegraNegocioException {
        Biblioteca demo = new Biblioteca();
        Bibliotecario marta = new Bibliotecario("Marta Souza", "B001", "RF-1020");
        carregarDadosIniciais(demo, marta);
        LocalDate hoje = LocalDate.now();

        System.out.println("[1/5] Polimorfismo (array de Membro)");
        listarMembros(demo);
        pausar(scanner);

        System.out.println("[2/5] Empréstimo e validações");
        tentar(() -> demo.emprestar(marta, "A001", "EX-002", hoje));
        Emprestimo emp = demo.emprestar(marta, "A001", "EX-001", hoje);
        System.out.println("OK: " + emp);
        demo.emprestar(marta, "A001", "EX-003", hoje);
        demo.emprestar(marta, "A001", "EX-004", hoje);
        tentar(() -> demo.emprestar(marta, "A001", "EX-005", hoje));
        tentar(() -> demo.emprestar(null, "P001", "EX-101", hoje));
        pausar(scanner);

        System.out.println("[3/5] Reserva (vinculada ao Livro)");
        Reserva reserva = demo.reservar("P001", "9780132350884", hoje);
        System.out.println("OK: " + reserva);
        tentar(() -> demo.reservar("A001", "9780321125217", hoje));
        pausar(scanner);

        System.out.println("[4/5] Devolução com atraso e pagamento de multa");
        Emprestimo encerrado = demo.devolver(marta, "EX-001", emp.getPrazoDevolucao().plusDays(6));
        Multa multa = demo.buscarMultaPorEmprestimo(encerrado);
        System.out.println("Devolvido: " + encerrado);
        System.out.println("Multa gerada: " + multa);
        demo.registrarPagamentoMulta(marta, multa);
        System.out.println("Após pagamento: " + multa);
        pausar(scanner);

        System.out.println("[5/5] Regularização de exemplar danificado");
        demo.regularizarExemplar(marta, "EX-002", EstadoConservacao.BOM);
        Emprestimo recuperado = demo.emprestar(marta, "F001", "EX-002", hoje);
        System.out.println("OK após regularização: " + recuperado);
    }

    private static void pausar(Scanner scanner) {
        System.out.print("Pressione Enter para continuar...");
        scanner.nextLine();
        System.out.println();
    }

    @FunctionalInterface
    private interface AcaoCritica {
        void executar() throws Exception;
    }

    private static void tentar(AcaoCritica acao) {
        try {
            acao.executar();
        } catch (Exception e) {
            System.out.println("Recusado: " + e.getMessage());
        }
    }
}
