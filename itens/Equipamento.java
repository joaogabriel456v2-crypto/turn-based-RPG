package itens;

import excecoes.ClasseIncompativelException;
import personagens.Heroi;

/**
 * Representa armas e equipamentos que concedem bônus de atributos ao herói.
 */
public class Equipamento extends Item {
    private int vidaBonus;
    private int danoBonus;
    private int velocidadeBonus;
    private String qualClasse;

    public Equipamento(int valor, String nome, String descricao, int vidaBonus, int danoBonus, int velocidadeBonus, String qualClasse) {
        super(valor, nome, descricao);
        this.vidaBonus = vidaBonus;
        this.danoBonus = danoBonus;
        this.velocidadeBonus = velocidadeBonus;
        this.qualClasse = qualClasse;
    }

    public int pegarVidaBonus() {
        return vidaBonus;
    }

    public int pegarDanoBonus() {
        return danoBonus;
    }

    public int pegarVelocidadeBonus() {
        return velocidadeBonus;
    }

    public String pegarQualClasse() {
        return qualClasse;
    }

    public boolean compativelCom(Heroi heroi) {
        return qualClasse.equalsIgnoreCase("Todas") || qualClasse.equalsIgnoreCase(heroi.pegarNomeClasse());
    }

    public void equipar(Heroi heroi) {
        heroi.aumentarDano(danoBonus);
        heroi.aumentarVidaMaxima(vidaBonus);
        heroi.aumentarVelocidade(velocidadeBonus);
        System.out.println(heroi.pegarNome() + " equipou " + pegarNome()
                + " (+" + danoBonus + " DMG, +" + vidaBonus + " HP Máx, +" + velocidadeBonus + " SPD)!");
    }

    public void desequipar(Heroi heroi) {
        heroi.aumentarDano(-danoBonus);
        heroi.aumentarVidaMaxima(-vidaBonus);
        heroi.aumentarVelocidade(-velocidadeBonus);
        System.out.println(heroi.pegarNome() + " desequipou " + pegarNome() + ".");
    }

    @Override
    public boolean usar(Heroi heroi) {
        try {
            heroi.equiparArma(this);
            return true;
        } catch (ClasseIncompativelException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    @Override
    public String toString() {
        return pegarNome() + " [" + qualClasse + "] (" + pegarValor() + " ouro) | +"
                + danoBonus + " DMG, +" + vidaBonus + " HP, +" + velocidadeBonus + " SPD - " + pegarDescricao();
    }
}
