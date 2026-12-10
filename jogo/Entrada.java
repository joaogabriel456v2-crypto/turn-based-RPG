package jogo;

import java.util.Scanner;

/**
 * Utilitário para leitura segura de opções numéricas com tratamento de exceções.
 */
public final class Entrada {
    private Entrada() {
    }

    public static int lerInteiro(Scanner scanner, int min, int max) {
        while (true) {
            try {
                String linha = scanner.nextLine().trim();
                int valor = Integer.parseInt(linha);
                if (valor < min || valor > max) {
                    throw new IllegalArgumentException("Escolha um número entre " + min + " e " + max + ".");
                }
                return valor;
            } catch (NumberFormatException e) {
                System.out.print("Entrada inválida! Digite apenas um número (" + min + " a " + max + "): ");
            } catch (IllegalArgumentException e) {
                System.out.print(e.getMessage() + " Tente novamente: ");
            }
        }
    }

    public static void pausar(Scanner scanner) {
        System.out.println("\n[Pressione ENTER para continuar]");
        scanner.nextLine();
    }
}
