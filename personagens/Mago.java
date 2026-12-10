package personagens;

/**
 * Classe Mago: baixo HP, alto dano mágico e controle de Mana.
 */
public class Mago extends Heroi {
    private static final int CUSTO_BOLA_DE_FOGO = 35;
    private int mana;
    private int manaMaxima;

    public Mago(String nome) {
        super(nome, 70, 24, 11);
        this.manaMaxima = 100;
        this.mana = manaMaxima;
    }

    @Override
    public void atacar(Personagem alvo) {
        super.atacar(alvo);
        recuperarMana(15);
        System.out.println(nome + " canalizou energia arcana (+15 Mana | Atual: " + mana + "/" + manaMaxima + ").");
    }

    @Override
    public boolean podeUsarEspecial() {
        return mana >= CUSTO_BOLA_DE_FOGO;
    }

    @Override
    public String motivoEspecialIndisponivel() {
        return "Mana insuficiente! Necessário " + CUSTO_BOLA_DE_FOGO + " (Atual: " + mana + "). Use ataque básico para regenerar.";
    }

    public void bolaDeFogo(Personagem alvo) {
        if (mana >= CUSTO_BOLA_DE_FOGO) {
            int danoEspecial = (int) (dano * 1.75);
            alvo.receberDano(danoEspecial);
            mana -= CUSTO_BOLA_DE_FOGO;
            System.out.println(nome + " lançou BOLA DE FOGO em " + alvo.pegarNome()
                    + " causando " + danoEspecial + " de dano! (Mana: " + mana + "/" + manaMaxima + ")");
        } else {
            System.out.println(motivoEspecialIndisponivel());
        }
    }

    @Override
    public void ataqueEspecial(Personagem alvo) {
        bolaDeFogo(alvo);
    }

    public void recuperarMana(int quantidade) {
        mana = Math.min(manaMaxima, mana + quantidade);
    }

    public int pegarMana() {
        return mana;
    }

    public int pegarManaMaxima() {
        return manaMaxima;
    }

    @Override
    protected void aoSubirNivel() {
        manaMaxima += 15;
        mana = manaMaxima;
    }

    @Override
    public void descansar() {
        super.descansar();
        mana = manaMaxima;
    }

    @Override
    public String pegarNomeClasse() {
        return "Mago";
    }

    @Override
    public String pegarNomeEspecial() {
        return "Bola de Fogo (" + CUSTO_BOLA_DE_FOGO + " Mana)";
    }

    @Override
    public void status() {
        String nomeArma = (pegarArmaEquipada() != null) ? pegarArmaEquipada().pegarNome() : "Nenhuma";
        System.out.println(nome + " (Mago) NVL: " + pegarNivel()
                + " | XP: " + pegarXpAcumulado() + "/" + pegarXpProximoNivel()
                + " | HP: " + vida + "/" + vidaMaxima
                + " | MP: " + mana + "/" + manaMaxima
                + " | DMG: " + dano
                + " | SPD: " + velocidade
                + " | Ouro: " + pegarOuro()
                + " | Arma: " + nomeArma);
    }
}
