package itens;

import personagens.Heroi;

/**
 * Poção que restaura pontos de vida do herói.
 */
public class PocaoDeCura extends Item {
    private int curaQuantia;

    /** Construtor padrão com valor fixo (sobrecarga / polimorfismo estático). */
    public PocaoDeCura(int curaQuantia, String nome) {
        this(30, curaQuantia, nome);
    }

    /** Construtor completo permitindo definir o preço na loja. */
    public PocaoDeCura(int valor, int curaQuantia, String nome) {
        super(valor, nome, "Restaura " + curaQuantia + " de HP.");
        this.curaQuantia = curaQuantia;
    }

    public int pegarCuraQuantia() {
        return curaQuantia;
    }

    @Override
    public boolean usar(Heroi heroi) {
        if (heroi.pegarVida() >= heroi.pegarVidaMaxima()) {
            System.out.println(heroi.pegarNome() + " já está com a vida cheia!");
            return false;
        }
        int vidaAntes = heroi.pegarVida();
        heroi.curar(curaQuantia);
        int curado = heroi.pegarVida() - vidaAntes;
        System.out.println(heroi.pegarNome() + " usou " + nome + " e recuperou " + curado + " de HP!");
        return true;
    }
}
