package mundo;

import jogo.Entrada;
import personagens.Chefe;
import personagens.Heroi;

import java.util.Scanner;

/**
 * Representa uma cidade de Eldrath que começa ocupada por um Chefe e, ao ser limpa,
 * libera Mercado e Ponto de Descanso para o herói.
 */
public class Cidade {
    private String nome;
    private String descricao;
    private boolean libertada;
    private Chefe chefeOcupante;
    private String dialogoLibertacao;
    private String dicaHistoria;
    private int recompensaOuro;
    private Loja mercado;

    public Cidade(String nome, String descricao, Chefe chefeOcupante,
                  String dialogoLibertacao, String dicaHistoria, int recompensaOuro, Loja mercado) {
        this.nome = nome;
        this.descricao = descricao;
        this.libertada = false;
        this.chefeOcupante = chefeOcupante;
        this.dialogoLibertacao = dialogoLibertacao;
        this.dicaHistoria = dicaHistoria;
        this.recompensaOuro = recompensaOuro;
        this.mercado = mercado;
    }

    public String pegarNome() {
        return nome;
    }

    public String pegarDescricao() {
        return descricao;
    }

    public boolean estaLibertada() {
        return libertada;
    }

    public Chefe pegarChefeOcupante() {
        return chefeOcupante;
    }

    public Loja pegarMercado() {
        return mercado;
    }

    public String pegarDicaHistoria() {
        return dicaHistoria;
    }

    public int pegarRecompensaOuro() {
        return recompensaOuro;
    }

    public void libertar(Heroi heroi) {
        this.libertada = true;
        heroi.ganharOuro(recompensaOuro);
        System.out.println("\n*************************************************");
        System.out.println("  CIDADE LIBERTADA: " + nome.toUpperCase() + "!");
        System.out.println("*************************************************");
        System.out.println(dialogoLibertacao);
        System.out.println("Os cidadãos reuniram " + recompensaOuro + " moedas de ouro como gratidão!");
        System.out.println("-> Mercado da cidade e Ponto de Descanso desbloqueados!");
    }

    public void visitarCidade(Heroi heroi, Scanner scanner) {
        boolean naCidade = true;
        while (naCidade) {
            System.out.println("\n====== " + nome + " (Libertada) ======");
            heroi.status();
            System.out.println("(1) Descansar na Estalagem (Restaura HP e Mana gratuitamente)");
            System.out.println("(2) Visitar " + mercado.pegarNome());
            System.out.println("(3) Conversar com os cidadãos");
            System.out.println("(0) Sair da cidade");
            System.out.print("Escolha: ");

            int escolha = Entrada.lerInteiro(scanner, 0, 3);
            switch (escolha) {
                case 1 -> {
                    heroi.descansar();
                    System.out.println("Você descansa na estalagem segura de " + nome
                            + ". Toda a sua energia foi restaurada!");
                }
                case 2 -> mercado.abrirLoja(heroi, scanner);
                case 3 -> {
                    System.out.println("\n[Cidadão de " + nome + "]:");
                    System.out.println("\"" + dicaHistoria + "\"");
                }
                case 0 -> naCidade = false;
            }
        }
    }
}
