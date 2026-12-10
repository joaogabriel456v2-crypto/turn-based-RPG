package itens;

import personagens.Heroi;
import personagens.Mago;

/**
 * Poção que restaura mana (exclusiva para conjuradores como o Mago).
 */
public class PocaoDeMana extends Item {
    private int manaQuantia;

    public PocaoDeMana(int manaQuantia, String nome) {
        this(35, manaQuantia, nome);
    }

    public PocaoDeMana(int valor, int manaQuantia, String nome) {
        super(valor, nome, "Restaura " + manaQuantia + " de Mana (uso de Mago).");
        this.manaQuantia = manaQuantia;
    }

    @Override
    public boolean usar(Heroi heroi) {
        if (heroi instanceof Mago mago) {
            int manaAntes = mago.pegarMana();
            if (manaAntes >= mago.pegarManaMaxima()) {
                System.out.println(mago.pegarNome() + " já está com a mana cheia!");
                return false;
            }
            mago.recuperarMana(manaQuantia);
            int recuperado = mago.pegarMana() - manaAntes;
            System.out.println(mago.pegarNome() + " bebeu " + nome + " e recuperou " + recuperado + " de mana!");
            return true;
        }
        System.out.println(heroi.pegarNome() + " não utiliza mana. Apenas Magos aproveitam esta poção!");
        return false;
    }
}
