package personagens;

import excecoes.ClasseIncompativelException;
import excecoes.OuroInsuficienteException;
import itens.Equipamento;
import itens.Inventario;

/**
 * Classe abstrata que representa o personagem controlado pelo jogador.
 */
public abstract class Heroi extends Personagem {
    private int xpAcumulado;
    private int nivel;
    private int xpProximoNivel;
    protected int vidaMaxima;
    private int ouro;
    private int monstrosDerrotados;
    private Equipamento armaEquipada;
    private Inventario inventario;

    public Heroi(String nome, int vida, int dano, int velocidade) {
        super(nome, vida, dano, velocidade);
        this.xpAcumulado = 0;
        this.nivel = 1;
        this.xpProximoNivel = 30;
        this.vidaMaxima = vida;
        this.ouro = 10;
        this.monstrosDerrotados = 0;
        this.inventario = new Inventario();
    }

    public abstract void ataqueEspecial(Personagem alvo);

    public abstract String pegarNomeClasse();

    public abstract String pegarNomeEspecial();

    public boolean podeUsarEspecial() {
        return true;
    }

    public String motivoEspecialIndisponivel() {
        return "Habilidade especial indisponível no momento.";
    }

    public void avancarTurno() {
        // Subclasses com recarga sobrescrevem este método
    }

    public void encerrarCombate() {
        // Subclasses com estado temporário de batalha sobrescrevem este método
    }

    public void ganharXP(Inimigo inimigoDerrotado) {
        int quantidade = inimigoDerrotado.pegarXpConcebido();
        int ouroGanho = inimigoDerrotado.pegarOuroRecompensa();
        xpAcumulado += quantidade;
        ouro += ouroGanho;
        monstrosDerrotados++;
        System.out.println("Recompensa: +" + quantidade + " XP | +" + ouroGanho + " de ouro!");
        subirNivel();
    }

    public void subirNivel() {
        int nivelAntes = nivel;
        int vidaAntes = vidaMaxima;
        int danoAntes = dano;
        int velocidadeAntes = velocidade;

        while (xpAcumulado >= xpProximoNivel) {
            xpAcumulado -= xpProximoNivel;
            vidaMaxima += Math.max(6, (vidaMaxima * 12) / 100);
            dano += Math.max(2, (dano * 10) / 100);
            velocidade += Math.max(1, (velocidade * 8) / 100);
            nivel += 1;
            xpProximoNivel += Math.max(12, (xpProximoNivel * 50) / 100);
        }

        if (nivel > nivelAntes) {
            vida = vidaMaxima; // Cura completa ao subir de nível
            aoSubirNivel();
            System.out.println("\n=== LEVEL UP! Você subiu de nível: " + nivelAntes + " --> " + nivel + "! ===");
            System.out.println("  HP Máx: " + vidaAntes + " -> " + vidaMaxima + " (Vida restaurada!)");
            System.out.println("  DMG:    " + danoAntes + " -> " + dano);
            System.out.println("  SPD:    " + velocidadeAntes + " -> " + velocidade);
        }
    }

    protected void aoSubirNivel() {
        // Gancho opcional para subclasses (ex.: Mago recuperar mana)
    }

    public void curar(int curaQuantia) {
        vida += curaQuantia;
        if (vida > vidaMaxima) {
            vida = vidaMaxima;
        }
    }

    public void descansar() {
        vida = vidaMaxima;
        encerrarCombate();
    }

    public void ganharOuro(int quantidade) {
        if (quantidade > 0) {
            ouro += quantidade;
        }
    }

    public void gastarOuro(int quantidade) throws OuroInsuficienteException {
        if (ouro < quantidade) {
            throw new OuroInsuficienteException(ouro, quantidade);
        }
        ouro -= quantidade;
    }

    public void aumentarDano(int quantidade) {
        dano += quantidade;
    }

    public void aumentarVidaMaxima(int quantidade) {
        vidaMaxima = Math.max(1, vidaMaxima + quantidade);
        if (quantidade > 0) {
            vida = Math.min(vidaMaxima, vida + quantidade);
        } else if (vida > vidaMaxima) {
            vida = vidaMaxima;
        }
    }

    public void aumentarVelocidade(int quantidade) {
        velocidade = Math.max(1, velocidade + quantidade);
    }

    public void equiparArma(Equipamento novaArma) throws ClasseIncompativelException {
        if (!novaArma.compativelCom(this)) {
            throw new ClasseIncompativelException(pegarNomeClasse(), novaArma.pegarQualClasse());
        }
        if (armaEquipada != null) {
            armaEquipada.desequipar(this);
            inventario.adicionarItem(armaEquipada, true);
            System.out.println(armaEquipada.pegarNome() + " foi guardada de volta no inventário.");
        }
        armaEquipada = novaArma;
        armaEquipada.equipar(this);
    }

    public int pegarOuro() {
        return ouro;
    }

    public int pegarNivel() {
        return nivel;
    }

    public int pegarXpAcumulado() {
        return xpAcumulado;
    }

    public int pegarXpProximoNivel() {
        return xpProximoNivel;
    }

    public int pegarVidaMaxima() {
        return vidaMaxima;
    }

    public int pegarMonstrosDerrotados() {
        return monstrosDerrotados;
    }

    public Equipamento pegarArmaEquipada() {
        return armaEquipada;
    }

    public Inventario pegarInventario() {
        return inventario;
    }

    @Override
    public void status() {
        String nomeArma = (armaEquipada != null) ? armaEquipada.pegarNome() : "Nenhuma";
        System.out.println(nome + " (" + pegarNomeClasse() + ") NVL: " + nivel
                + " | XP: " + xpAcumulado + "/" + xpProximoNivel
                + " | HP: " + vida + "/" + vidaMaxima
                + " | DMG: " + dano
                + " | SPD: " + velocidade
                + " | Ouro: " + ouro
                + " | Arma: " + nomeArma);
    }
}
