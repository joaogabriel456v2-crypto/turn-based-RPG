package mundo;

import excecoes.ClasseIncompativelException;
import excecoes.InventarioVazioException;
import excecoes.OuroInsuficienteException;
import itens.Equipamento;
import itens.Item;
import jogo.Entrada;
import personagens.Heroi;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

/**
 * Representa um mercado de cidade ou mercador itinerante para compra e venda de itens.
 */
public class Loja {
    private String nome;
    private List<Item> estoque;

    public Loja(String nome) {
        this.nome = nome;
        this.estoque = new ArrayList<>();
    }

    public void adicionarItem(Item item) {
        estoque.add(item);
    }

    public String pegarNome() {
        return nome;
    }

    public List<Item> pegarEstoque() {
        return Collections.unmodifiableList(estoque);
    }

    /**
     * Compra um item pelo índice (0-based) validando ouro e removendo equipamentos únicos.
     */
    public Item comprarItem(Heroi heroi, int indice) throws OuroInsuficienteException {
        Item item = estoque.get(indice);
        heroi.gastarOuro(item.pegarValor());
        if (item instanceof Equipamento) {
            estoque.remove(item);
        }
        return item;
    }

    /**
     * Vende um item do inventário do herói por 50% do valor.
     */
    public int venderItem(Heroi heroi, Item item) {
        int valorVenda = Math.max(4, item.pegarValor() / 2);
        heroi.pegarInventario().removerItem(item);
        heroi.ganharOuro(valorVenda);
        return valorVenda;
    }

    public void abrirLoja(Heroi heroi, Scanner scanner) {
        boolean naLoja = true;
        while (naLoja) {
            System.out.println("\n========= " + nome + " =========");
            System.out.println("Seu ouro atual: " + heroi.pegarOuro() + " moedas");
            System.out.println("(1) Comprar itens");
            System.out.println("(2) Vender item do inventário");
            System.out.println("(0) Sair da loja");
            System.out.print("Escolha: ");

            int opcao = Entrada.lerInteiro(scanner, 0, 2);
            switch (opcao) {
                case 1 -> menuCompra(heroi, scanner);
                case 2 -> menuVenda(heroi, scanner);
                case 0 -> {
                    System.out.println("Você se despede do mercador.");
                    naLoja = false;
                }
            }
        }
    }

    private void menuCompra(Heroi heroi, Scanner scanner) {
        if (estoque.isEmpty()) {
            System.out.println("O estoque desta loja acabou!");
            return;
        }
        System.out.println("\n--- Itens à venda ---");
        for (int i = 0; i < estoque.size(); i++) {
            System.out.println((i + 1) + ". " + estoque.get(i));
        }
        System.out.println("(0) Voltar");
        System.out.print("Qual item deseja comprar? ");

        int escolha = Entrada.lerInteiro(scanner, 0, estoque.size());
        if (escolha == 0) {
            return;
        }

        Item item = estoque.get(escolha - 1);
        if (item instanceof Equipamento eq && !eq.compativelCom(heroi)) {
            System.out.println("Aviso: " + eq.pegarNome() + " é exclusivo para " + eq.pegarQualClasse()
                    + " (sua classe é " + heroi.pegarNomeClasse() + "). Comprar mesmo assim? (1) Sim | (2) Não");
            if (Entrada.lerInteiro(scanner, 1, 2) == 2) {
                return;
            }
        }

        try {
            heroi.gastarOuro(item.pegarValor());
            System.out.println("Você comprou " + item.pegarNome() + " por " + item.pegarValor() + " moedas!");

            if (item instanceof Equipamento equipamento) {
                estoque.remove(item);
                if (equipamento.compativelCom(heroi)) {
                    System.out.println("Deseja equipar " + equipamento.pegarNome() + " agora? (1) Sim | (2) Guardar no inventário");
                    if (Entrada.lerInteiro(scanner, 1, 2) == 1) {
                        heroi.equiparArma(equipamento);
                    } else {
                        heroi.pegarInventario().adicionarItem(equipamento);
                    }
                } else {
                    heroi.pegarInventario().adicionarItem(equipamento);
                }
            } else {
                heroi.pegarInventario().adicionarItem(item);
            }
        } catch (OuroInsuficienteException | ClasseIncompativelException e) {
            System.out.println(e.getMessage());
        }
    }

    private void menuVenda(Heroi heroi, Scanner scanner) {
        try {
            heroi.pegarInventario().listarItens();
        } catch (InventarioVazioException e) {
            System.out.println("Você não possui itens no inventário para vender.");
            return;
        }

        int total = heroi.pegarInventario().pegarQuantidade();
        System.out.println("(0) Cancelar");
        System.out.print("Qual item deseja vender (você recebe 50% do valor)? ");

        int escolha = Entrada.lerInteiro(scanner, 0, total);
        if (escolha == 0) {
            return;
        }

        Item item = heroi.pegarInventario().pegarItem(escolha - 1);
        int valorVenda = Math.max(5, item.pegarValor() / 2);
        heroi.pegarInventario().removerItem(item);
        heroi.ganharOuro(valorVenda);
        System.out.println("Você vendeu " + item.pegarNome() + " por " + valorVenda + " de ouro!");
    }
}
