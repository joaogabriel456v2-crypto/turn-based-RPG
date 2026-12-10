package excecoes;

/**
 * Exceção lançada quando o herói tenta comprar algo sem possuir ouro suficiente.
 */
public class OuroInsuficienteException extends Exception {
    public OuroInsuficienteException(int ouroAtual, int valorItem) {
        super("Ouro insuficiente! Você tem " + ouroAtual + " de ouro, mas precisa de " + valorItem + ".");
    }
}
