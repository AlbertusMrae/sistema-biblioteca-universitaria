package biblioteca.excecao;

public class ReservaNaoPermitidaException extends RegraNegocioException {

    public ReservaNaoPermitidaException(String isbn) {
        super("Reserva não permitida para o ISBN " + isbn
                + ": não há exemplares atualmente emprestados (todos estão disponíveis).");
    }
}
