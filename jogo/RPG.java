package jogo;

import excecoes.InventarioVazioException;
import itens.Equipamento;
import itens.Item;
import itens.PocaoDeCura;
import itens.PocaoDeMana;
import mundo.Cidade;
import mundo.Loja;
import mundo.Regiao;
import personagens.Algoz;
import personagens.Arqueiro;
import personagens.Chefe;
import personagens.Guerreiro;
import personagens.Heroi;
import personagens.Inimigo;
import personagens.Mago;
import personagens.Personagem;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

/**
 * Classe principal que coordena a história, exploração, combates e progressão do RPG.
 */
public class RPG {

    public enum ResultadoBatalha {
        VITORIA,
        FUGA,
        DERROTA
    }

    public static final Random RANDOM = new Random();

    /**
     * Seleciona e clona um inimigo aleatório da lista fornecida.
     */
    public static Inimigo geradorInimigo(List<Inimigo> inimigos) {
        int indice = RANDOM.nextInt(inimigos.size());
        return inimigos.get(indice).clonar();
    }

    /**
     * Sobrecarga (polimorfismo estático): gera um inimigo aleatório adaptado ao nível do herói.
     */
    public static Inimigo geradorInimigo(List<Inimigo> inimigos, int nivelHeroi) {
        Inimigo base = geradorInimigo(inimigos);
        int bonusEscala = Math.min(4, Math.max(0, nivelHeroi - 1));
        return new Inimigo(
                base.pegarNome(),
                base.pegarVida() + bonusEscala * 4,
                base.pegarDano() + bonusEscala,
                base.pegarVelocidade() + (bonusEscala / 2),
                base.pegarXpConcebido() + bonusEscala,
                base.pegarOuroRecompensa() + bonusEscala
        );
    }

    /**
     * Gera um grupo de inimigos aleatórios para eventos ou patrulhas.
     */
    public static List<Inimigo> geradorInimigos(List<Inimigo> inimigos, int quantidade) {
        List<Inimigo> grupo = new ArrayList<>();
        for (int i = 0; i < quantidade; i++) {
            grupo.add(geradorInimigo(inimigos));
        }
        return grupo;
    }

    private static boolean heroiAgePrimeiro(Heroi heroi, Inimigo inimigo) {
        return heroi.pegarVelocidade() >= inimigo.pegarVelocidade();
    }

    public ResultadoBatalha luta(Heroi heroi, Inimigo inimigoAtual, Scanner scanner) {
        if (inimigoAtual instanceof Chefe chefe) {
            chefe.anunciarChegada();
        } else {
            System.out.println("\n--> Um " + inimigoAtual.pegarNome() + " selvagem apareceu!");
        }

        while (heroi.estaVivo() && inimigoAtual.estaVivo()) {
            System.out.println("\n-----------------------------------------");
            heroi.status();
            inimigoAtual.status();
            System.out.println("(1) Atacar | (2) " + heroi.pegarNomeEspecial() + " | (3) Usar Item | (4) Fugir");
            System.out.print("Ação: ");

            int decisao = Entrada.lerInteiro(scanner, 1, 4);

            if (decisao == 2 && !heroi.podeUsarEspecial()) {
                System.out.println(heroi.motivoEspecialIndisponivel());
                continue;
            }

            if (decisao == 3) {
                boolean usou = usarItemEmCombate(heroi, scanner);
                if (!usou) {
                    continue; // Não perde o turno se cancelou ou inventário estava vazio
                }
                if (inimigoAtual.estaVivo()) {
                    inimigoAtual.atacar(heroi);
                }
                heroi.avancarTurno();
                continue;
            }

            if (decisao == 4) {
                if (inimigoAtual instanceof Chefe) {
                    System.out.println("Não há escapatória contra um Chefe!");
                    continue;
                }
                int chanceFuga = Math.min(85, Math.max(40, 55 + (heroi.pegarVelocidade() - inimigoAtual.pegarVelocidade()) * 3));
                if (RANDOM.nextInt(100) < chanceFuga) {
                    System.out.println("Você conseguiu escapar da batalha!");
                    heroi.encerrarCombate();
                    return ResultadoBatalha.FUGA;
                } else {
                    System.out.println("Você tentou fugir, mas " + inimigoAtual.pegarNome() + " bloqueou seu caminho!");
                    inimigoAtual.atacar(heroi);
                    heroi.avancarTurno();
                    continue;
                }
            }

            boolean heroiPrimeiro = heroiAgePrimeiro(heroi, inimigoAtual);
            if (heroiPrimeiro) {
                executarAcaoHeroi(heroi, inimigoAtual, decisao);
                if (inimigoAtual.estaVivo()) {
                    inimigoAtual.atacar(heroi);
                }
            } else {
                inimigoAtual.atacar(heroi);
                if (heroi.estaVivo()) {
                    executarAcaoHeroi(heroi, inimigoAtual, decisao);
                }
            }
            heroi.avancarTurno();
        }

        heroi.encerrarCombate();

        if (heroi.estaVivo()) {
            System.out.println("\nVitória! Você derrotou " + inimigoAtual.pegarNome() + "!");
            heroi.ganharXP(inimigoAtual);
            return ResultadoBatalha.VITORIA;
        } else {
            System.out.println("\nA escuridão te engole... " + heroi.pegarNome() + " caiu em combate!");
            return ResultadoBatalha.DERROTA;
        }
    }

    private void executarAcaoHeroi(Heroi heroi, Inimigo alvo, int decisao) {
        if (decisao == 1) {
            heroi.atacar(alvo);
        } else if (decisao == 2) {
            heroi.ataqueEspecial(alvo);
        }
    }

    private boolean usarItemEmCombate(Heroi heroi, Scanner scanner) {
        try {
            heroi.pegarInventario().listarItens();
        } catch (InventarioVazioException e) {
            System.out.println(e.getMessage());
            return false;
        }

        System.out.println("(0) Voltar");
        System.out.print("Qual item deseja usar? ");
        int escolha = Entrada.lerInteiro(scanner, 0, heroi.pegarInventario().pegarQuantidade());
        if (escolha == 0) {
            return false;
        }

        Item item = heroi.pegarInventario().pegarItem(escolha - 1);
        boolean consumido = item.usar(heroi);
        if (consumido) {
            heroi.pegarInventario().removerItem(item);
        }
        return consumido;
    }

    private void gerenciarInventario(Heroi heroi, Scanner scanner) {
        while (true) {
            System.out.println("\n====== Status & Mochila ======");
            heroi.status();
            try {
                heroi.pegarInventario().listarItens();
            } catch (InventarioVazioException e) {
                System.out.println(e.getMessage());
                return;
            }
            System.out.println("(0) Voltar");
            System.out.print("Escolha um item para usar ou equipar: ");

            int escolha = Entrada.lerInteiro(scanner, 0, heroi.pegarInventario().pegarQuantidade());
            if (escolha == 0) {
                return;
            }

            Item item = heroi.pegarInventario().pegarItem(escolha - 1);
            if (item.usar(heroi)) {
                heroi.pegarInventario().removerItem(item);
            }
        }
    }

    private static Heroi criarHeroi(Scanner scanner) {
        System.out.print("Escolha seu nome de herói: ");
        String nomeHeroi = scanner.nextLine().trim();
        while (nomeHeroi.isEmpty()) {
            System.out.print("O nome não pode ficar vazio. Digite seu nome: ");
            nomeHeroi = scanner.nextLine().trim();
        }

        System.out.println("\nEscolha uma classe:");
        System.out.println("(1) Guerreiro - Alta vida e dano crescente com Fúria");
        System.out.println("(2) Mago      - Alto dano mágico com Bola de Fogo e Mana");
        System.out.println("(3) Arqueiro  - Ágil, pode Mirar para potencializar o próximo disparo");
        System.out.println("(4) Algoz     - Veloz, desfere rajadas de Golpes Múltiplos");
        System.out.print("Classe: ");

        int escolhaClasse = Entrada.lerInteiro(scanner, 1, 4);
        Heroi heroi = criarHeroiPorClasse(nomeHeroi, escolhaClasse);
        return heroi;
    }

    public static Heroi criarHeroiPorClasse(String nomeHeroi, int escolhaClasse) {
        Heroi heroi = switch (escolhaClasse) {
            case 1 -> new Guerreiro(nomeHeroi);
            case 2 -> new Mago(nomeHeroi);
            case 3 -> new Arqueiro(nomeHeroi);
            case 4 -> new Algoz(nomeHeroi);
            default -> throw new IllegalStateException("Classe inválida: " + escolhaClasse);
        };

        // Todo herói começa com uma poção básica para aprender a usar o inventário
        heroi.pegarInventario().adicionarItem(new PocaoDeCura(35, 45, "Poção Pequena"), true);
        if (heroi instanceof Mago) {
            heroi.pegarInventario().adicionarItem(new PocaoDeMana(40, 45, "Poção de Mana"), true);
        }
        return heroi;
    }

    public static Equipamento criarArmaInicial(Heroi heroi) {
        return switch (heroi.pegarNomeClasse()) {
            case "Guerreiro" -> new Equipamento(15, "Espada Enferrujada",
                    "Uma espada simples oxidada pelo tempo, mas ainda corta.", 0, 4, 0, "Guerreiro");
            case "Mago" -> new Equipamento(15, "Cajado Podre",
                    "Um cajado desgastado, mas que ainda canaliza magia.", 0, 4, 1, "Mago");
            case "Arqueiro" -> new Equipamento(15, "Arco Velho",
                    "Um arco antigo cuja corda ainda tem tensão.", 0, 3, 2, "Arqueiro");
            default -> new Equipamento(15, "Adaga Enferrujada",
                    "Uma adaga gasta, mas ainda com fio letal.", 0, 3, 2, "Algoz");
        };
    }

    public static Inimigo criarLoboInicial() {
        return new Inimigo("Lobo Sombrio", 48, 14, 12, 14, 10);
    }

    private void cenaInicial(Heroi heroi, Scanner scanner) {
        System.out.println("\n----------- O Reino de Eldrath -----------\n"
                + "Há três séculos, o reino de Eldrath prosperava sob a luz da Torre de Cristal,\n"
                + "um farol erguido pelos primeiros reis, capaz de manter as\n"
                + "criaturas das Terras Devastadas longe das vilas e estradas.\n\n"
                + "Há sete noites, a luz se apagou.\n\n"
                + "O Conselho de Eldrath convocou os maiores heróis do reino,\n"
                + "os que haviam cruzado as Terras Devastadas e voltado com histórias.\n"
                + "Um por um, partiram pelas estradas.\n"
                + "Um por um, pararam de voltar.\n"
                + "Restou você.\n\n"
                + "Não o mais forte. Não o mais experiente.\n"
                + "Apenas o último a ainda estar de pé, sem mais ninguém para quem o reino recorrer.\n"
                + "Liberte as cidades tomadas, recupere as forças do reino e reacenda a Torre de Cristal!");

        Entrada.pausar(scanner);

        System.out.println("------------------\nVocê sai dos portões seguros de Eldrath.");
        System.out.println("Você sente medo, mas sabe que o que está fazendo é certo.");
        Entrada.pausar(scanner);

        System.out.println("Ao longe, você enxerga alguém caído no chão embaixo de uma árvore retorcida.");
        System.out.println("Chegando mais perto, reconhece a insígnia do Conselho no corpo de um dos veteranos enviados antes de você...");
        System.out.println("Ao lado dele há uma arma velha, mas ainda utilizável. Deseja pegá-la?");
        System.out.println("(1) Sim | (2) Não");
        System.out.print("Escolha: ");

        int escolha = Entrada.lerInteiro(scanner, 1, 2);
        if (escolha == 1) {
            Equipamento armaInicial = criarArmaInicial(heroi);
            System.out.println("-> Você pega " + armaInicial.pegarNome() + " e presta silêncio ao antigo herói.");
            armaInicial.usar(heroi);
        } else {
            System.out.println("-> Você decide respeitar o descanso do ex-herói e segue de mãos vazias.");
        }

        System.out.println("\nDe repente, um rosnado ecoa atrás da árvore — um monstro surge para testar sua força!");
        luta(heroi, criarLoboInicial(), scanner);
    }

    public static List<Regiao> criarRegioes() {
        List<Regiao> regioes = new ArrayList<>();

        // --- Região 1: Estrada das Sombras -> Vila de Solária ---
        Loja mercadoSolaria = new Loja("Mercado de Solária");
        mercadoSolaria.adicionarItem(new PocaoDeCura(35, 45, "Poção Pequena"));
        mercadoSolaria.adicionarItem(new PocaoDeMana(40, 45, "Poção de Mana"));
        mercadoSolaria.adicionarItem(new Equipamento(110, "Espada de Ferro", "Lâmina bem forjada de Solária.", 8, 9, 2, "Guerreiro"));
        mercadoSolaria.adicionarItem(new Equipamento(110, "Cajado de Carvalho", "Canaliza feitiços com firmeza.", 5, 10, 2, "Mago"));
        mercadoSolaria.adicionarItem(new Equipamento(110, "Arco de Caçador", "Preciso e leve.", 5, 8, 4, "Arqueiro"));
        mercadoSolaria.adicionarItem(new Equipamento(110, "Adaga de Aço", "Rápida e mortal.", 5, 9, 4, "Algoz"));

        Cidade solaria = new Cidade(
                "Vila de Solária",
                "Uma vila agrícola cercada por paliçadas derrubadas.",
                new Chefe("Krag", "o Capitão Goblin",
                        "Nenhum viajante passa por Solária enquanto eu mandar aqui!",
                        "Machadada Esmagadora", 185, 24, 13, 45, 35),
                "Os aldeões saem das casas chorando de alívio! As barracas do mercado e a estalagem voltam a abrir.",
                "Antes da luz apagar, vimos o mago da expedição anterior seguir rumo ao Pântano Cinzento... Cuidado com a feiticeira que tomou o porto!",
                35,
                mercadoSolaria
        );

        Regiao r1 = new Regiao("Estrada das Sombras", "Trilha tomada por criaturas menores desde o apagão da Torre.", 2, solaria);
        r1.adicionarInimigo(new Inimigo("Goblin Saqueador", 52, 16, 13, 10, 8));
        r1.adicionarInimigo(new Inimigo("Lagarto das Pedras", 46, 19, 16, 11, 9));
        r1.adicionarInimigo(new Inimigo("Zumbi Errante", 68, 15, 9, 11, 7));
        regioes.add(r1);

        // --- Região 2: Pântano Cinzento -> Porto Cinzento ---
        Loja mercadoPorto = new Loja("Mercado de Porto Cinzento");
        mercadoPorto.adicionarItem(new PocaoDeCura(85, 95, "Poção Grande"));
        mercadoPorto.adicionarItem(new PocaoDeMana(80, 80, "Elixir de Mana"));
        mercadoPorto.adicionarItem(new Equipamento(230, "Montante Rúnico", "Espada pesada gravada com runas.", 18, 16, 3, "Guerreiro"));
        mercadoPorto.adicionarItem(new Equipamento(230, "Cajado de Safira", "Amplifica intensamente a Bola de Fogo.", 12, 18, 3, "Mago"));
        mercadoPorto.adicionarItem(new Equipamento(230, "Arco Élfico", "Disparos silenciosos e letais.", 12, 15, 7, "Arqueiro"));
        mercadoPorto.adicionarItem(new Equipamento(230, "Lâminas Gêmeas", "Feitas para ataques em sequência.", 12, 16, 7, "Algoz"));

        Cidade porto = new Cidade(
                "Porto Cinzento",
                "Um porto enevoado onde os navios de suprimento estão bloqueados.",
                new Chefe("Vespera", "a Feiticeira do Pântano",
                        "A névoa consome os tolos que tentam cruzar meu domínio!",
                        "Chuva Ácida", 300, 35, 16, 85, 60),
                "A névoa roxa se dissipa do cais! Os marinheiros e comerciantes celebram sua coragem.",
                "O General Vorlag selou a ponte no Bastião de Pedra. Apenas derrotando-o você conseguirá chegar à Torre de Cristal!",
                60,
                mercadoPorto
        );

        Regiao r2 = new Regiao("Pântano Cinzento", "Terras alagadas infestadas por espectros e feras corrompidas.", 4, porto);
        r2.adicionarInimigo(new Inimigo("Espectro do Pântano", 95, 27, 17, 20, 16));
        r2.adicionarInimigo(new Inimigo("Javali Corrompido", 125, 25, 13, 22, 15));
        r2.adicionarInimigo(new Inimigo("Bandido Renegado", 105, 29, 16, 24, 22));
        regioes.add(r2);

        // --- Região 3: Ruínas de Ferro -> Bastião de Pedra ---
        Loja mercadoBastiao = new Loja("Forja do Bastião de Pedra");
        mercadoBastiao.adicionarItem(new PocaoDeCura(150, 170, "Poção Suprema"));
        mercadoBastiao.adicionarItem(new PocaoDeMana(135, 120, "Elixir Arcano"));
        mercadoBastiao.adicionarItem(new Equipamento(420, "Espada Solar de Eldrath", "Relíquia forjada pelos primeiros reis.", 35, 26, 5, "Guerreiro"));
        mercadoBastiao.adicionarItem(new Equipamento(420, "Cajado da Torre", "Pulsa com a luz original do farol.", 20, 29, 5, "Mago"));
        mercadoBastiao.adicionarItem(new Equipamento(420, "Arco Tempestade", "Suas flechas cortam o vento como raios.", 20, 24, 11, "Arqueiro"));
        mercadoBastiao.adicionarItem(new Equipamento(420, "Presa das Sombras", "Adaga lendária das antigas guildas.", 20, 26, 10, "Algoz"));

        Cidade bastiao = new Cidade(
                "Bastião de Pedra",
                "A última fortaleza antes da ponte para a Torre de Cristal.",
                new Chefe("General Vorlag", "o Guardião da Ponte",
                        "Muitos heróis caíram diante do meu escudo. Você não será exceção!",
                        "Investida Titânica", 450, 48, 19, 140, 95),
                "Os portões da fortaleza se abrem e o caminho até a Torre de Cristal finalmente está livre!",
                "Lá no alto da Torre está Malakor, o Devorador da Luz. Descanse e equipe-se bem antes de subir!",
                95,
                mercadoBastiao
        );

        Regiao r3 = new Regiao("Ruínas de Ferro", "Antigo campo de batalha tomado por sentinelas sombrias.", 6, bastiao);
        r3.adicionarInimigo(new Inimigo("Cavaleiro Esqueleto", 155, 38, 16, 36, 28));
        r3.adicionarInimigo(new Inimigo("Gárgula de Obsidiana", 180, 36, 18, 40, 30));
        r3.adicionarInimigo(new Inimigo("Caçador Sombrio", 140, 43, 22, 42, 34));
        regioes.add(r3);

        return regioes;
    }

    public static Loja criarMercadorItinerante(Heroi heroi) {
        Loja itinerante = new Loja("Bram, o Mercador Itinerante");
        itinerante.adicionarItem(new PocaoDeCura(30, 45, "Poção Pequena (Promoção)"));
        itinerante.adicionarItem(new PocaoDeCura(75, 95, "Poção Grande"));
        itinerante.adicionarItem(new PocaoDeMana(35, 45, "Poção de Mana"));

        // Oferece uma arma especial compatível com a classe do herói
        Equipamento reliquia = switch (heroi.pegarNomeClasse()) {
            case "Guerreiro" -> new Equipamento(150, "Machado do Viajante", "Pesado e confiável.", 12, 13, 2, "Guerreiro");
            case "Mago" -> new Equipamento(150, "Orbe Errante", "Foco arcano raro.", 8, 14, 3, "Mago");
            case "Arqueiro" -> new Equipamento(150, "Besta Composta", "Disparo de alto impacto.", 8, 12, 5, "Arqueiro");
            default -> new Equipamento(150, "Katar Sombrio", "Lâmina exótica de mercenário.", 8, 13, 5, "Algoz");
        };
        itinerante.adicionarItem(reliquia);
        return itinerante;
    }

    public static Chefe criarChefeFinal() {
        return new Chefe(
                "Malakor",
                "o Devorador da Luz",
                "A luz de Eldrath agora pertence às sombras. Ninguém sairá daqui vivo!",
                "Eclipse Absoluto",
                650, 58, 21, 300, 250
        );
    }

    public static void tratarDerrota(Heroi heroi, List<Regiao> regioes) {
        Cidade ultimoPortoSeguro = null;
        for (Regiao r : regioes) {
            if (r.pegarCidade().estaLibertada()) {
                ultimoPortoSeguro = r.pegarCidade();
            }
        }
        if (ultimoPortoSeguro != null) {
            int perdaOuro = heroi.pegarOuro() / 4;
            if (perdaOuro > 0) {
                try {
                    heroi.gastarOuro(perdaOuro);
                } catch (Exception ignored) {
                }
            }
            heroi.descansar();
            System.out.println("\nMoradores encontraram você ferido e o levaram até " + ultimoPortoSeguro.pegarNome() + ".");
            System.out.println("Você recuperou suas forças na estalagem (perdeu " + perdaOuro + " moedas pelo caminho).");
        }
    }

    private void executarJornada(Heroi heroi, Scanner scanner) {
        List<Regiao> regioes = criarRegioes();
        int indiceRegiaoAtual = 0;

        while (heroi.estaVivo()) {
            Regiao regiaoAtual = regioes.get(indiceRegiaoAtual);
            Cidade cidadeAtual = regiaoAtual.pegarCidade();

            int cidadesLibertadas = 0;
            for (Regiao r : regioes) {
                if (r.pegarCidade().estaLibertada()) {
                    cidadesLibertadas++;
                }
            }

            System.out.println("\n====================================================");
            System.out.println("Região atual: " + regiaoAtual.pegarNome()
                    + " (Nível recomendado: " + regiaoAtual.pegarNivelRecomendado() + "+)");
            System.out.println(regiaoAtual.pegarDescricao());
            System.out.println("Cidade local: " + cidadeAtual.pegarNome()
                    + (cidadeAtual.estaLibertada() ? " [LIBERTADA]" : " [OCUPADA pelo Chefe]"));
            System.out.println("Progresso do Reino: " + cidadesLibertadas + "/" + regioes.size() + " cidades libertadas");
            heroi.status();
            System.out.println("----------------------------------------------------");
            System.out.println("(1) Explorar região (caçar monstros para farmar XP e ouro)");
            System.out.println("(2) " + (cidadeAtual.estaLibertada()
                    ? "Entrar em " + cidadeAtual.pegarNome() + " (Mercado & Descanso)"
                    : "Desafiar Chefe de " + cidadeAtual.pegarNome() + " para libertar a cidade"));
            System.out.println("(3) Viajar entre regiões/cidades");
            System.out.println("(4) Abrir Mochila e Equipamentos");
            System.out.println("(5) Torre de Cristal (Chefe Final)"
                    + (cidadesLibertadas == regioes.size() ? " [LIBERADA!]" : " [Bloqueada]"));
            System.out.println("(0) Sair do jogo");
            System.out.print("Escolha: ");

            int opcao = Entrada.lerInteiro(scanner, 0, 5);

            switch (opcao) {
                case 1 -> {
                    Inimigo monstro = geradorInimigo(regiaoAtual.pegarInimigosComuns(), heroi.pegarNivel());
                    ResultadoBatalha res = luta(heroi, monstro, scanner);
                    if (res == ResultadoBatalha.DERROTA) {
                        tratarDerrota(heroi, regioes);
                        if (!heroi.estaVivo()) {
                            return;
                        }
                    } else if (res == ResultadoBatalha.VITORIA && RANDOM.nextInt(100) < 35) {
                        System.out.println("\nUma carroça com lanternas aparece na estrada!");
                        System.out.println("É Bram, o Mercador Itinerante! Deseja ver os itens dele? (1) Sim | (2) Não");
                        if (Entrada.lerInteiro(scanner, 1, 2) == 1) {
                            criarMercadorItinerante(heroi).abrirLoja(heroi, scanner);
                        }
                    }
                }
                case 2 -> {
                    if (cidadeAtual.estaLibertada()) {
                        cidadeAtual.visitarCidade(heroi, scanner);
                    } else {
                        Chefe chefe = cidadeAtual.pegarChefeOcupante();
                        System.out.println("\nPara libertar " + cidadeAtual.pegarNome()
                                + ", você deve derrotar " + chefe.pegarNome() + ", " + chefe.pegarTitulo() + ".");
                        System.out.println("Deseja iniciar a batalha agora? (1) Sim | (2) Ainda não (treinar mais)");
                        if (Entrada.lerInteiro(scanner, 1, 2) == 1) {
                            ResultadoBatalha res = luta(heroi, chefe, scanner);
                            if (res == ResultadoBatalha.VITORIA) {
                                cidadeAtual.libertar(heroi);
                                if (indiceRegiaoAtual + 1 < regioes.size()) {
                                    System.out.println("-> A estrada para " + regioes.get(indiceRegiaoAtual + 1).pegarNome()
                                            + " foi desbloqueada!");
                                }
                            } else {
                                tratarDerrota(heroi, regioes);
                                if (!heroi.estaVivo()) {
                                    return;
                                }
                            }
                        }
                    }
                }
                case 3 -> {
                    System.out.println("\n--- Mapa de Eldrath ---");
                    int maxDesbloqueada = Math.min(regioes.size() - 1, cidadesLibertadas);
                    for (int i = 0; i <= maxDesbloqueada; i++) {
                        Regiao r = regioes.get(i);
                        String marcador = (i == indiceRegiaoAtual) ? " (Atual)" : "";
                        String statusCidade = r.pegarCidade().estaLibertada() ? "[Libertada]" : "[Ocupada]";
                        System.out.println("(" + (i + 1) + ") " + r.pegarNome() + " - "
                                + r.pegarCidade().pegarNome() + " " + statusCidade + marcador);
                    }
                    System.out.println("(0) Cancelar");
                    System.out.print("Para onde deseja viajar? ");
                    int destino = Entrada.lerInteiro(scanner, 0, maxDesbloqueada + 1);
                    if (destino > 0) {
                        indiceRegiaoAtual = destino - 1;
                        System.out.println("Você viajou até " + regioes.get(indiceRegiaoAtual).pegarNome() + ".");
                    }
                }
                case 4 -> gerenciarInventario(heroi, scanner);
                case 5 -> {
                    if (cidadesLibertadas < regioes.size()) {
                        System.out.println("A barreira sombria impede a passagem! Liberte todas as "
                                + regioes.size() + " cidades primeiro (" + cidadesLibertadas + "/" + regioes.size() + ").");
                    } else {
                        System.out.println("\nVocê sobe os degraus da imponente Torre de Cristal...");
                        Chefe chefeFinal = criarChefeFinal();
                        ResultadoBatalha res = luta(heroi, chefeFinal, scanner);
                        if (res == ResultadoBatalha.VITORIA) {
                            exibirFinalVitoria(heroi);
                            return;
                        } else {
                            tratarDerrota(heroi, regioes);
                            if (!heroi.estaVivo()) {
                                return;
                            }
                        }
                    }
                }
                case 0 -> {
                    System.out.println("Você encerra sua jornada por hoje. Até a próxima, herói!");
                    return;
                }
            }
        }
    }

    private void exibirFinalVitoria(Heroi heroi) {
        System.out.println("\n====================================================");
        System.out.println("     A LUZ DA TORRE DE CRISTAL BRILHA NOVAMENTE!");
        System.out.println("====================================================");
        System.out.println("Com a queda de Malakor, o cristal central se reacende.");
        System.out.println("As criaturas recuam para as Terras Devastadas e todas as");
        System.out.println("cidades de Eldrath celebram o nome de " + heroi.pegarNome() + ", o Salvador!");
        System.out.println("\n--- Resumo da Jornada ---");
        System.out.println("Classe: " + heroi.pegarNomeClasse());
        System.out.println("Nível Final: " + heroi.pegarNivel());
        System.out.println("Monstros Derrotados: " + heroi.pegarMonstrosDerrotados());
        System.out.println("Ouro Final: " + heroi.pegarOuro() + " moedas");
        System.out.println("====================================================");
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        RPG jogo = new RPG();

        Heroi heroi = criarHeroi(scanner);
        jogo.cenaInicial(heroi, scanner);

        if (heroi.estaVivo()) {
            jogo.executarJornada(heroi, scanner);
        } else {
            System.out.println("Sua jornada acabou antes mesmo de alcançar a primeira cidade...");
        }

        scanner.close();
    }
}
