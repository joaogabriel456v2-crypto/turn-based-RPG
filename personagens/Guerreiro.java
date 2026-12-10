package personagens;

/**
 * Classe Guerreiro: alta resistência e dano crescente conforme perde vida (Fúria).
 */
public class Guerreiro extends Heroi {
    private int recargaEspecial;

    public Guerreiro(String nome) {
        super(nome, 110, 20, 12);
        this.recargaEspecial = 0;
    }

    private int calcularDanoComFuria() {
        double multiplicador = 1.0 - ((double) vida / vidaMaxima);
        int danoBonus = (int) (dano * multiplicador);
        return dano + danoBonus;
    }

    @Override
    public void atacar(Personagem alvo) {
        int danoTotal = calcularDanoComFuria();
        alvo.receberDano(danoTotal);
        if (vida >= vidaMaxima) {
            System.out.println(nome + " deu " + danoTotal + " de dano em " + alvo.pegarNome() + "!");
        } else {
            System.out.println(nome + " golpeou " + alvo.pegarNome() + " com fúria! " + danoTotal + " de dano!");
        }
    }

    @Override
    public boolean podeUsarEspecial() {
        return recargaEspecial == 0;
    }

    @Override
    public String motivoEspecialIndisponivel() {
        return "Golpe Sísmico em recarga! Aguarde " + recargaEspecial + " turno(s).";
    }

    @Override
    public void ataqueEspecial(Personagem alvo) {
        int danoBase = calcularDanoComFuria();
        int danoEspecial = (int) (danoBase * 1.65);
        alvo.receberDano(danoEspecial);
        recargaEspecial = 2;
        System.out.println(nome + " usou GOLPE SÍSMICO em " + alvo.pegarNome() + " causando " + danoEspecial + " de dano!");
    }

    @Override
    public void avancarTurno() {
        if (recargaEspecial > 0) {
            recargaEspecial--;
        }
    }

    @Override
    public void encerrarCombate() {
        recargaEspecial = 0;
    }

    @Override
    public String pegarNomeClasse() {
        return "Guerreiro";
    }

    @Override
    public String pegarNomeEspecial() {
        return recargaEspecial == 0
                ? "Golpe Sísmico (Pronto)"
                : "Golpe Sísmico (Recarga: " + recargaEspecial + ")";
    }
}
