package excecoes;

/**
 * Exceção lançada quando o herói tenta equipar uma arma exclusiva de outra classe.
 */
public class ClasseIncompativelException extends Exception {
    public ClasseIncompativelException(String classeHeroi, String classeArma) {
        super("Um " + classeHeroi + " não pode equipar uma arma exclusiva de " + classeArma + "!");
    }
}
