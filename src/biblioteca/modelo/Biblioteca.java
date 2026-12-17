package biblioteca.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import biblioteca.excecao.EmprestimoNaoEncontradoException;
import biblioteca.excecao.ExemplarIndisponivelException;
import biblioteca.excecao.LimiteEmprestimosException;
import biblioteca.excecao.MembroInvalidoException;
import biblioteca.excecao.OperacaoNaoAutorizadaException;
import biblioteca.excecao.RecursoNaoEncontradoException;
import biblioteca.excecao.RegraNegocioException;
import biblioteca.excecao.ReservaNaoPermitidaException;

/**
 * Classe de controle de domínio: concentra o acervo, os membros,
 * as regras de negócio e os casos de uso do sistema.
 */
public class Biblioteca {

    // Constantes de Regra de Negócio
    public static final int PRAZO_PADRAO_DIAS = 14;
    public static final int LIMITE_EMPRESTIMOS_ATIVOS = 3;
    private static final BigDecimal VALOR_MULTA_DIARIA_PADRAO = new BigDecimal("2.50");

    // Coleções
    private final BigDecimal valorMultaDiaria;
    private final List<Livro> livros = new ArrayList<>();
    private final List<Membro> membros = new ArrayList<>();
    private final List<Emprestimo> emprestimos = new ArrayList<>();
    private final List<Reserva> reservas = new ArrayList<>();
    private final List<Multa> multas = new ArrayList<>();

    public Biblioteca() {
        this(VALOR_MULTA_DIARIA_PADRAO);
    }

    public Biblioteca(BigDecimal valorMultaDiaria) {
        if (valorMultaDiaria == null || valorMultaDiaria.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Valor da multa diária deve ser positivo.");
        }
        this.valorMultaDiaria = valorMultaDiaria;
    }

    // Consultar acervo
    public List<Livro> consultarAcervo(String termo) {
        List<Livro> resultado = new ArrayList<>();
        for (Livro livro : livros) {
            if (livro.correspondeConsulta(termo)) {
                resultado.add(livro);
            }
        }
        return resultado;
    }

    // Verificar disponibilidade
    public int verificarDisponibilidade(String isbn) throws RecursoNaoEncontradoException {
        Livro livro = buscarLivroPorIsbn(isbn);
        return livro.contarExemplaresEmprestaveis();
    }

    // Realizar empréstimo
    public Emprestimo emprestar(Bibliotecario bib, String matricula, String codigoPatrimonio, LocalDate dataRetirada)
            throws RegraNegocioException {
        validarOperador(bib);
        if (dataRetirada == null) {
            throw new IllegalArgumentException("Data de retirada é obrigatória.");
        }
        Membro membro = buscarMembro(matricula);
        if (!membro.isCadastroValido()) {
            throw new MembroInvalidoException(matricula);
        }
        int ativos = contarEmprestimosAtivos(membro);
        if (ativos >= LIMITE_EMPRESTIMOS_ATIVOS) {
            throw new LimiteEmprestimosException(matricula, LIMITE_EMPRESTIMOS_ATIVOS);
        }
        Exemplar exemplar = buscarExemplar(codigoPatrimonio);
        if (!exemplar.podeSerEmprestado()) {
            throw new ExemplarIndisponivelException(codigoPatrimonio);
        }
        LocalDate prazo = dataRetirada.plusDays(PRAZO_PADRAO_DIAS);
        Emprestimo emp = new Emprestimo(exemplar, membro, dataRetirada, prazo);
        exemplar.marcarIndisponivel();
        registrarEmprestimo(emp);
        return emp;
    }

    // Realizar devolução
    public Emprestimo devolver(Bibliotecario bib, String codigoPatrimonio, LocalDate dataDevolucao)
            throws RegraNegocioException {
        validarOperador(bib);
        Emprestimo emp = buscarEmprestimoAtivo(codigoPatrimonio);
        emp.encerrar(dataDevolucao);
        long diasAtraso = emp.calcularDiasAtraso(dataDevolucao);
        if (diasAtraso > 0) {
            BigDecimal valor = valorMultaDiaria.multiply(BigDecimal.valueOf(diasAtraso));
            Multa multa = new Multa(emp.getMembro(), emp, valor);
            registrarMulta(multa);
            emp.getMembro().notificarMultaPendente(multa);
        }
        emp.getExemplar().marcarDisponivel();
        return emp;
    }

    // Realizar reserva
    public Reserva reservar(String matricula, String isbn, LocalDate dataReserva) throws RegraNegocioException {
        if (dataReserva == null) {
            throw new IllegalArgumentException("Data da reserva é obrigatória.");
        }
        Membro membro = buscarMembro(matricula);
        if (!membro.isCadastroValido()) {
            throw new MembroInvalidoException(matricula);
        }
        Livro livro = buscarLivroPorIsbn(isbn);
        if (!livro.possuiExemplarEmprestado()) {
            throw new ReservaNaoPermitidaException(isbn);
        }
        Reserva reserva = new Reserva(livro, membro, dataReserva);
        registrarReserva(reserva);
        return reserva;
    }

    // Manter livro
    public void cadastrarLivro(Bibliotecario bib, Livro livro) throws RegraNegocioException {
        validarOperador(bib);
        if (livro == null) {
            throw new IllegalArgumentException("Livro é obrigatório.");
        }
        if (encontrarLivroPorIsbn(livro.getIsbn()) != null) {
            throw new RegraNegocioException("Já existe livro com ISBN " + livro.getIsbn());
        }
        livros.add(livro);
    }

    // Manter exemplar
    public void cadastrarExemplar(Bibliotecario bib, String isbn, Exemplar exemplar) throws RegraNegocioException {
        validarOperador(bib);
        if (exemplar == null) {
            throw new IllegalArgumentException("Exemplar é obrigatório.");
        }
        if (encontrarExemplar(exemplar.getCodigoPatrimonio()) != null) {
            throw new RegraNegocioException("Já existe exemplar com patrimônio " + exemplar.getCodigoPatrimonio());
        }
        Livro livro = buscarLivroPorIsbn(isbn);
        if (!exemplar.getLivro().getIsbn().equalsIgnoreCase(livro.getIsbn())) {
            throw new RegraNegocioException("Exemplar vinculado a ISBN diferente do livro informado.");
        }
        livro.adicionarExemplar(exemplar);
    }

    // Manter membro
    public void cadastrarMembro(Bibliotecario bib, Membro membro) throws RegraNegocioException {
        validarOperador(bib);
        if (membro == null) {
            throw new IllegalArgumentException("Membro é obrigatório.");
        }
        if (encontrarMembro(membro.getMatricula()) != null) {
            throw new RegraNegocioException("Já existe membro com matrícula " + membro.getMatricula());
        }
        membros.add(membro);
    }

    // Controlar multa
    public void registrarPagamentoMulta(Bibliotecario bib, Multa multa) throws RegraNegocioException {
        validarOperador(bib);
        if (multa == null) {
            throw new IllegalArgumentException("Multa é obrigatória.");
        }
        multa.registrarPagamento();
    }

    // Regularizar condição do exemplar
    public void regularizarExemplar(Bibliotecario bib, String codigoPatrimonio, EstadoConservacao estado)
            throws RegraNegocioException {
        validarOperador(bib);
        buscarExemplar(codigoPatrimonio).regularizarCondicao(estado);
    }

    public int contarEmprestimosAtivos(Membro membro) {
        int total = 0;
        for (Emprestimo emprestimo : emprestimos) {
            if (emprestimo.estaAtivo() && emprestimo.getMembro().equals(membro)) {
                total++;
            }
        }
        return total;
    }

    public Emprestimo buscarEmprestimoAtivo(String codigoPatrimonio)
            throws RecursoNaoEncontradoException, EmprestimoNaoEncontradoException {
        Exemplar exemplar = buscarExemplar(codigoPatrimonio);
        for (Emprestimo emp : emprestimos) {
            if (emp.estaAtivo() && emp.getExemplar().equals(exemplar)) {
                return emp;
            }
        }
        throw new EmprestimoNaoEncontradoException(codigoPatrimonio);
    }

    public Multa buscarMultaPorEmprestimo(Emprestimo emprestimo) {
        for (Multa multa : multas) {
            if (multa.getEmprestimo().equals(emprestimo)) {
                return multa;
            }
        }
        return null;
    }

    public List<Emprestimo> listarEmprestimosAtivos() {
        List<Emprestimo> ativos = new ArrayList<>();
        for (Emprestimo emprestimo : emprestimos) {
            if (emprestimo.estaAtivo()) {
                ativos.add(emprestimo);
            }
        }
        return ativos;
    }

    public Livro buscarLivroPorIsbn(String isbn) throws RecursoNaoEncontradoException {
        Livro livro = encontrarLivroPorIsbn(isbn);
        if (livro == null) {
            throw new RecursoNaoEncontradoException("Livro", isbn);
        }
        return livro;
    }

    public Membro buscarMembro(String matricula) throws RecursoNaoEncontradoException {
        Membro membro = encontrarMembro(matricula);
        if (membro == null) {
            throw new RecursoNaoEncontradoException("Membro", matricula);
        }
        return membro;
    }

    public Exemplar buscarExemplar(String codigoPatrimonio) throws RecursoNaoEncontradoException {
        Exemplar exemplar = encontrarExemplar(codigoPatrimonio);
        if (exemplar == null) {
            throw new RecursoNaoEncontradoException("Exemplar", codigoPatrimonio);
        }
        return exemplar;
    }

    public BigDecimal getValorMultaDiaria() {
        return valorMultaDiaria;
    }

    public List<Livro> getLivros() {
        return Collections.unmodifiableList(livros);
    }

    public List<Membro> getMembros() {
        return Collections.unmodifiableList(membros);
    }

    public List<Emprestimo> getEmprestimos() {
        return Collections.unmodifiableList(emprestimos);
    }

    public List<Reserva> getReservas() {
        return Collections.unmodifiableList(reservas);
    }

    public List<Multa> getMultas() {
        return Collections.unmodifiableList(multas);
    }

    private void registrarEmprestimo(Emprestimo emp) {
        emprestimos.add(emp);
    }

    private void registrarReserva(Reserva reserva) {
        reservas.add(reserva);
    }

    private void registrarMulta(Multa multa) {
        multas.add(multa);
    }

    private void validarOperador(Bibliotecario bib) throws OperacaoNaoAutorizadaException {
        if (bib == null || !bib.podeAdministrar()) {
            throw new OperacaoNaoAutorizadaException();
        }
    }

    private Livro encontrarLivroPorIsbn(String isbn) {
        if (isbn == null) {
            return null;
        }
        for (Livro livro : livros) {
            if (livro.getIsbn().equalsIgnoreCase(isbn.trim())) {
                return livro;
            }
        }
        return null;
    }

    private Membro encontrarMembro(String matricula) {
        if (matricula == null) {
            return null;
        }
        for (Membro membro : membros) {
            if (membro.getMatricula().equalsIgnoreCase(matricula.trim())) {
                return membro;
            }
        }
        return null;
    }

    private Exemplar encontrarExemplar(String codigoPatrimonio) {
        if (codigoPatrimonio == null) {
            return null;
        }
        String chave = codigoPatrimonio.trim();
        for (Livro livro : livros) {
            for (Exemplar exemplar : livro.getExemplares()) {
                if (exemplar.getCodigoPatrimonio().equalsIgnoreCase(chave)) {
                    return exemplar;
                }
            }
        }
        return null;
    }
}
