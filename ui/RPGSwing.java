package ui;

import excecoes.ClasseIncompativelException;
import excecoes.OuroInsuficienteException;
import itens.Equipamento;
import itens.Item;
import jogo.RPG;
import mundo.Cidade;
import mundo.Loja;
import mundo.Regiao;
import personagens.Chefe;
import personagens.Heroi;
import personagens.Inimigo;
import personagens.Mago;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Interface gráfica em Java Swing para o RPG "O Reino de Eldrath".
 * Reutiliza integralmente as classes de domínio e o balanceamento do projeto.
 */
public class RPGSwing extends JFrame {

    // Paleta Dark Fantasy
    private static final Color BG_ESCURO = new Color(20, 24, 34);
    private static final Color BG_CARD = new Color(31, 37, 52);
    private static final Color BG_CARD_ALT = new Color(40, 48, 66);
    private static final Color BORDA_SUTIL = new Color(72, 82, 108);
    private static final Color DOURADO = new Color(228, 185, 78);
    private static final Color TEXTO_CLARO = new Color(238, 241, 248);
    private static final Color TEXTO_SUAVE = new Color(168, 178, 200);
    private static final Color VERMELHO_HP = new Color(214, 69, 80);
    private static final Color AZUL_MANA = new Color(64, 134, 244);
    private static final Color VERDE_XP = new Color(56, 178, 108);
    private static final Color ROXO_CHEFE = new Color(156, 72, 198);

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel painelPrincipal = new JPanel(cardLayout);

    // Estado do jogo
    private Heroi heroi;
    private List<Regiao> regioes;
    private int indiceRegiaoAtual = 0;

    // Estado de combate
    private Inimigo inimigoAtual;
    private Runnable aoVencerBatalha;
    private boolean combateInicialArvore = false;

    // Componentes da tela de criação
    private JTextField campoNome;
    private int classeSelecionada = 1;
    private final JToggleButton[] botoesClasse = new JToggleButton[4];

    // Componentes do prólogo / árvore
    private JTextArea areaPrologo;
    private JPanel painelBotoesPrologo;

    // Componentes da Jornada (Hub)
    private JLabel lblHeroiTitulo;
    private JLabel lblHeroiAtributos;
    private JProgressBar barraHpHub;
    private JProgressBar barraManaHub;
    private JProgressBar barraXpHub;
    private JLabel lblRegiaoTitulo;
    private JLabel lblRegiaoDesc;
    private JLabel lblCidadeStatus;
    private JLabel lblProgressoReino;
    private JTextArea logJornada;
    private JButton btnCidadeOuChefe;
    private JButton btnTorreFinal;

    // Componentes de Combate
    private JLabel lblCombateHeroiNome;
    private JLabel lblCombateHeroiAtributos;
    private JProgressBar barraHpCombateHeroi;
    private JProgressBar barraManaCombateHeroi;
    private JLabel lblCombateInimigoNome;
    private JLabel lblCombateInimigoAtributos;
    private JProgressBar barraHpCombateInimigo;
    private JPanel cardInimigo;
    private JTextArea logCombate;
    private JButton btnAtacar;
    private JButton btnEspecial;
    private JButton btnUsarItem;
    private JButton btnFugir;

    // Redirecionamento de logs para o JTextArea ativo
    private JTextArea logAtivo;

    public RPGSwing() {
        super("O Reino de Eldrath - RPG de Turno");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1020, 700);
        setMinimumSize(new Dimension(920, 620));
        setLocationRelativeTo(null);

        configurarRedirecionamentoLogs();

        painelPrincipal.setBackground(BG_ESCURO);
        painelPrincipal.add(criarTelaCriacao(), "CRIACAO");
        painelPrincipal.add(criarTelaPrologo(), "PROLOGO");
        painelPrincipal.add(criarTelaJornada(), "JORNADA");
        painelPrincipal.add(criarTelaCombate(), "COMBATE");

        setContentPane(painelPrincipal);
        cardLayout.show(painelPrincipal, "CRIACAO");
    }

    private void configurarRedirecionamentoLogs() {
        PrintStream streamGui = new PrintStream(new OutputStream() {
            private final java.io.ByteArrayOutputStream buffer = new java.io.ByteArrayOutputStream();

            @Override
            public void write(int b) {
                buffer.write(b);
                if (b == '\n') {
                    descarregar();
                }
            }

            @Override
            public void write(byte[] b, int off, int len) {
                buffer.write(b, off, len);
                descarregar();
            }

            private void descarregar() {
                String texto = buffer.toString(StandardCharsets.UTF_8);
                buffer.reset();
                if (!texto.isEmpty()) {
                    SwingUtilities.invokeLater(() -> {
                        if (logAtivo != null) {
                            logAtivo.append(texto);
                            logAtivo.setCaretPosition(logAtivo.getDocument().getLength());
                        }
                    });
                }
            }
        }, true, StandardCharsets.UTF_8);
        System.setOut(streamGui);
    }

    private void registrarLog(String mensagem) {
        if (logAtivo != null) {
            logAtivo.append(mensagem + "\n");
            logAtivo.setCaretPosition(logAtivo.getDocument().getLength());
        }
    }

    // ==================== TELAS ====================

    private JPanel criarTelaCriacao() {
        JPanel raiz = new JPanel(new BorderLayout(20, 20));
        raiz.setBackground(BG_ESCURO);
        raiz.setBorder(new EmptyBorder(28, 36, 28, 36));

        JPanel topo = new JPanel(new GridLayout(2, 1, 4, 4));
        topo.setOpaque(false);
        JLabel titulo = new JLabel("O REINO DE ELDRATH", SwingConstants.CENTER);
        titulo.setFont(new Font("Serif", Font.BOLD, 34));
        titulo.setForeground(DOURADO);
        JLabel sub = new JLabel("Crie seu herói para enfrentar as Terras Devastadas", SwingConstants.CENTER);
        sub.setFont(new Font("SansSerif", Font.PLAIN, 15));
        sub.setForeground(TEXTO_SUAVE);
        topo.add(titulo);
        topo.add(sub);
        raiz.add(topo, BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(16, 18));
        centro.setOpaque(false);

        JPanel painelNome = criarCard();
        painelNome.setLayout(new BorderLayout(12, 8));
        JLabel lblNome = new JLabel("Nome do Herói:");
        lblNome.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblNome.setForeground(TEXTO_CLARO);
        campoNome = new JTextField();
        campoNome.setFont(new Font("SansSerif", Font.PLAIN, 16));
        campoNome.setBackground(BG_CARD_ALT);
        campoNome.setForeground(TEXTO_CLARO);
        campoNome.setCaretColor(DOURADO);
        campoNome.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDA_SUTIL, 1), new EmptyBorder(8, 12, 8, 12)));
        painelNome.add(lblNome, BorderLayout.WEST);
        painelNome.add(campoNome, BorderLayout.CENTER);
        centro.add(painelNome, BorderLayout.NORTH);

        JPanel gridClasses = new JPanel(new GridLayout(2, 2, 14, 14));
        gridClasses.setOpaque(false);

        String[] titulos = {"1. Guerreiro", "2. Mago", "3. Arqueiro", "4. Algoz"};
        String[] descricoes = {
                "<html><b>HP:</b> 100 | <b>DMG:</b> 14 | <b>SPD:</b> 10<br><br>Passiva: Fúria aumenta dano ao perder vida.<br>Especial: Golpe Sísmico (1.45x dano).</html>",
                "<html><b>HP:</b> 62 | <b>MP:</b> 90 | <b>DMG:</b> 16 | <b>SPD:</b> 10<br><br>Ataques básicos regeneram Mana.<br>Especial: Bola de Fogo (35 Mana, 1.55x dano).</html>",
                "<html><b>HP:</b> 72 | <b>DMG:</b> 13 | <b>SPD:</b> 14<br><br>Alta precisão e velocidade.<br>Especial: Mirar (próximo ataque 2.2x dano).</html>",
                "<html><b>HP:</b> 76 | <b>DMG:</b> 12 | <b>SPD:</b> 18<br><br>O mais rápido das quatro classes.<br>Especial: Golpes Múltiplos (2 a 3 golpes).</html>"
        };

        ButtonGroup grupo = new ButtonGroup();
        for (int i = 0; i < 4; i++) {
            final int idx = i + 1;
            JToggleButton btn = new JToggleButton("<html><div style='padding:6px;'><font size='4' color='#E4B94E'><b>"
                    + titulos[i] + "</b></font><br><br>" + descricoes[i] + "</div></html>");
            btn.setHorizontalAlignment(SwingConstants.LEFT);
            btn.setVerticalAlignment(SwingConstants.TOP);
            btn.setFocusPainted(false);
            btn.setForeground(TEXTO_CLARO);
            btn.setBackground(i == 0 ? BG_CARD_ALT : BG_CARD);
            btn.setBorder(new LineBorder(i == 0 ? DOURADO : BORDA_SUTIL, i == 0 ? 2 : 1));
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.addActionListener(e -> {
                classeSelecionada = idx;
                atualizarDestaqueClasses();
            });
            botoesClasse[i] = btn;
            grupo.add(btn);
            gridClasses.add(btn);
        }
        botoesClasse[0].setSelected(true);
        centro.add(gridClasses, BorderLayout.CENTER);
        raiz.add(centro, BorderLayout.CENTER);

        JButton btnIniciar = criarBotaoPrincipal("Iniciar Jornada em Eldrath", DOURADO, BG_ESCURO);
        btnIniciar.setFont(new Font("SansSerif", Font.BOLD, 16));
        btnIniciar.addActionListener(e -> iniciarNovoJogo());
        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.CENTER));
        rodape.setOpaque(false);
        rodape.add(btnIniciar);
        raiz.add(rodape, BorderLayout.SOUTH);

        return raiz;
    }

    private void atualizarDestaqueClasses() {
        for (int i = 0; i < botoesClasse.length; i++) {
            boolean ativo = (i + 1) == classeSelecionada;
            botoesClasse[i].setBackground(ativo ? BG_CARD_ALT : BG_CARD);
            botoesClasse[i].setBorder(new LineBorder(ativo ? DOURADO : BORDA_SUTIL, ativo ? 2 : 1));
        }
    }

    private JPanel criarTelaPrologo() {
        JPanel raiz = new JPanel(new BorderLayout(16, 16));
        raiz.setBackground(BG_ESCURO);
        raiz.setBorder(new EmptyBorder(30, 48, 30, 48));

        JLabel titulo = new JLabel("Crônicas de Eldrath", SwingConstants.CENTER);
        titulo.setFont(new Font("Serif", Font.BOLD, 28));
        titulo.setForeground(DOURADO);
        raiz.add(titulo, BorderLayout.NORTH);

        areaPrologo = new JTextArea();
        areaPrologo.setEditable(false);
        areaPrologo.setLineWrap(true);
        areaPrologo.setWrapStyleWord(true);
        areaPrologo.setFont(new Font("Serif", Font.PLAIN, 18));
        areaPrologo.setBackground(BG_CARD);
        areaPrologo.setForeground(TEXTO_CLARO);
        areaPrologo.setBorder(new EmptyBorder(22, 26, 22, 26));

        JScrollPane scroll = new JScrollPane(areaPrologo);
        scroll.setBorder(new LineBorder(BORDA_SUTIL, 1));
        raiz.add(scroll, BorderLayout.CENTER);

        painelBotoesPrologo = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 8));
        painelBotoesPrologo.setOpaque(false);
        raiz.add(painelBotoesPrologo, BorderLayout.SOUTH);

        return raiz;
    }

    private JPanel criarTelaJornada() {
        JPanel raiz = new JPanel(new BorderLayout(14, 14));
        raiz.setBackground(BG_ESCURO);
        raiz.setBorder(new EmptyBorder(16, 18, 16, 18));

        // Topo: Card de status do herói
        JPanel cardHeroi = criarCard();
        cardHeroi.setLayout(new BorderLayout(12, 8));

        JPanel infoHeroiTexto = new JPanel(new GridLayout(2, 1, 2, 2));
        infoHeroiTexto.setOpaque(false);
        lblHeroiTitulo = new JLabel("Herói");
        lblHeroiTitulo.setFont(new Font("SansSerif", Font.BOLD, 17));
        lblHeroiTitulo.setForeground(DOURADO);
        lblHeroiAtributos = new JLabel("Atributos");
        lblHeroiAtributos.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblHeroiAtributos.setForeground(TEXTO_CLARO);
        infoHeroiTexto.add(lblHeroiTitulo);
        infoHeroiTexto.add(lblHeroiAtributos);
        cardHeroi.add(infoHeroiTexto, BorderLayout.WEST);

        JPanel painelBarras = new JPanel(new GridLayout(3, 1, 4, 4));
        painelBarras.setOpaque(false);
        painelBarras.setPreferredSize(new Dimension(340, 60));
        barraHpHub = criarBarra(VERMELHO_HP);
        barraManaHub = criarBarra(AZUL_MANA);
        barraXpHub = criarBarra(VERDE_XP);
        painelBarras.add(barraHpHub);
        painelBarras.add(barraManaHub);
        painelBarras.add(barraXpHub);
        cardHeroi.add(painelBarras, BorderLayout.EAST);

        raiz.add(cardHeroi, BorderLayout.NORTH);

        // Centro: Esquerda (Região + Log) | Direita (Ações)
        JPanel painelEsquerda = new JPanel(new BorderLayout(10, 10));
        painelEsquerda.setOpaque(false);

        JPanel cardRegiao = criarCard();
        cardRegiao.setLayout(new GridLayout(4, 1, 4, 4));
        lblRegiaoTitulo = new JLabel("Região");
        lblRegiaoTitulo.setFont(new Font("Serif", Font.BOLD, 20));
        lblRegiaoTitulo.setForeground(DOURADO);
        lblRegiaoDesc = new JLabel("Descrição");
        lblRegiaoDesc.setForeground(TEXTO_SUAVE);
        lblCidadeStatus = new JLabel("Cidade");
        lblCidadeStatus.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblCidadeStatus.setForeground(TEXTO_CLARO);
        lblProgressoReino = new JLabel("Progresso");
        lblProgressoReino.setForeground(VERDE_XP);
        cardRegiao.add(lblRegiaoTitulo);
        cardRegiao.add(lblRegiaoDesc);
        cardRegiao.add(lblCidadeStatus);
        cardRegiao.add(lblProgressoReino);
        painelEsquerda.add(cardRegiao, BorderLayout.NORTH);

        logJornada = criarAreaLog();
        JScrollPane scrollLog = new JScrollPane(logJornada);
        scrollLog.setBorder(new LineBorder(BORDA_SUTIL, 1));
        painelEsquerda.add(scrollLog, BorderLayout.CENTER);

        raiz.add(painelEsquerda, BorderLayout.CENTER);

        // Direita: Botões de ação
        JPanel painelAcoes = criarCard();
        painelAcoes.setLayout(new GridLayout(6, 1, 10, 10));
        painelAcoes.setPreferredSize(new Dimension(285, 0));

        JButton btnExplorar = criarBotaoPrincipal("Explorar Região (Farmar XP/Ouro)", new Color(53, 86, 140), TEXTO_CLARO);
        btnExplorar.addActionListener(e -> explorarRegiao());

        btnCidadeOuChefe = criarBotaoPrincipal("Cidade / Chefe", new Color(156, 62, 68), TEXTO_CLARO);
        btnCidadeOuChefe.addActionListener(e -> acaoCidadeOuChefe());

        JButton btnViajar = criarBotaoPrincipal("Viajar no Mapa de Eldrath", BG_CARD_ALT, TEXTO_CLARO);
        btnViajar.addActionListener(e -> abrirMapaViagem());

        JButton btnMochila = criarBotaoPrincipal("Mochila & Equipamentos", BG_CARD_ALT, TEXTO_CLARO);
        btnMochila.addActionListener(e -> abrirMochilaDialog());

        btnTorreFinal = criarBotaoPrincipal("Torre de Cristal (Chefe Final)", new Color(84, 52, 118), TEXTO_CLARO);
        btnTorreFinal.addActionListener(e -> desafiarTorreFinal());

        JButton btnReiniciar = criarBotaoPrincipal("Novo Jogo / Sair", new Color(64, 42, 46), TEXTO_SUAVE);
        btnReiniciar.addActionListener(e -> {
            int r = JOptionPane.showConfirmDialog(this, "Deseja iniciar um novo jogo?", "Confirmar", JOptionPane.YES_NO_OPTION);
            if (r == JOptionPane.YES_OPTION) {
                cardLayout.show(painelPrincipal, "CRIACAO");
            }
        });

        painelAcoes.add(btnExplorar);
        painelAcoes.add(btnCidadeOuChefe);
        painelAcoes.add(btnViajar);
        painelAcoes.add(btnMochila);
        painelAcoes.add(btnTorreFinal);
        painelAcoes.add(btnReiniciar);

        raiz.add(painelAcoes, BorderLayout.EAST);
        return raiz;
    }

    private JPanel criarTelaCombate() {
        JPanel raiz = new JPanel(new BorderLayout(14, 14));
        raiz.setBackground(BG_ESCURO);
        raiz.setBorder(new EmptyBorder(18, 20, 18, 20));

        // Topo: Combatentes lado a lado
        JPanel arenaTopo = new JPanel(new GridLayout(1, 2, 16, 0));
        arenaTopo.setOpaque(false);

        JPanel cardHeroi = criarCard();
        cardHeroi.setLayout(new GridLayout(4, 1, 4, 6));
        lblCombateHeroiNome = new JLabel("Herói");
        lblCombateHeroiNome.setFont(new Font("SansSerif", Font.BOLD, 17));
        lblCombateHeroiNome.setForeground(DOURADO);
        lblCombateHeroiAtributos = new JLabel("DMG / SPD");
        lblCombateHeroiAtributos.setForeground(TEXTO_SUAVE);
        barraHpCombateHeroi = criarBarra(VERMELHO_HP);
        barraManaCombateHeroi = criarBarra(AZUL_MANA);
        cardHeroi.add(lblCombateHeroiNome);
        cardHeroi.add(lblCombateHeroiAtributos);
        cardHeroi.add(barraHpCombateHeroi);
        cardHeroi.add(barraManaCombateHeroi);

        cardInimigo = criarCard();
        cardInimigo.setLayout(new GridLayout(4, 1, 4, 6));
        lblCombateInimigoNome = new JLabel("Inimigo");
        lblCombateInimigoNome.setFont(new Font("SansSerif", Font.BOLD, 17));
        lblCombateInimigoNome.setForeground(VERMELHO_HP);
        lblCombateInimigoAtributos = new JLabel("DMG / SPD");
        lblCombateInimigoAtributos.setForeground(TEXTO_SUAVE);
        barraHpCombateInimigo = criarBarra(VERMELHO_HP);
        JLabel espaco = new JLabel(" ");
        cardInimigo.add(lblCombateInimigoNome);
        cardInimigo.add(lblCombateInimigoAtributos);
        cardInimigo.add(barraHpCombateInimigo);
        cardInimigo.add(espaco);

        arenaTopo.add(cardHeroi);
        arenaTopo.add(cardInimigo);
        raiz.add(arenaTopo, BorderLayout.NORTH);

        // Centro: Log de combate
        logCombate = criarAreaLog();
        JScrollPane scroll = new JScrollPane(logCombate);
        scroll.setBorder(new LineBorder(BORDA_SUTIL, 1));
        raiz.add(scroll, BorderLayout.CENTER);

        // Rodapé: Ações de combate
        JPanel botoes = new JPanel(new GridLayout(1, 4, 12, 0));
        botoes.setOpaque(false);
        botoes.setPreferredSize(new Dimension(0, 54));

        btnAtacar = criarBotaoPrincipal("Atacar", new Color(172, 54, 62), TEXTO_CLARO);
        btnAtacar.addActionListener(e -> turnoCombate(1));

        btnEspecial = criarBotaoPrincipal("Especial", new Color(64, 102, 184), TEXTO_CLARO);
        btnEspecial.addActionListener(e -> turnoCombate(2));

        btnUsarItem = criarBotaoPrincipal("Usar Item", new Color(46, 134, 92), TEXTO_CLARO);
        btnUsarItem.addActionListener(e -> usarItemCombate());

        btnFugir = criarBotaoPrincipal("Fugir", BG_CARD_ALT, TEXTO_CLARO);
        btnFugir.addActionListener(e -> tentarFugir());

        botoes.add(btnAtacar);
        botoes.add(btnEspecial);
        botoes.add(btnUsarItem);
        botoes.add(btnFugir);

        raiz.add(botoes, BorderLayout.SOUTH);
        return raiz;
    }

    // ==================== FLUXO DE JOGO ====================

    private void iniciarNovoJogo() {
        String nome = campoNome.getText().trim();
        if (nome.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Digite um nome para o seu herói!", "Aviso", JOptionPane.WARNING_MESSAGE);
            campoNome.requestFocus();
            return;
        }
        heroi = RPG.criarHeroiPorClasse(nome, classeSelecionada);
        regioes = RPG.criarRegioes();
        indiceRegiaoAtual = 0;
        logJornada.setText("");

        mostrarPrologo();
    }

    private void mostrarPrologo() {
        areaPrologo.setText(
                "Há três séculos, o reino de Eldrath prosperava sob a luz da Torre de Cristal, "
                        + "um farol erguido pelos primeiros reis, capaz de manter as criaturas das Terras Devastadas longe das vilas e estradas.\n\n"
                        + "Há sete noites, a luz se apagou.\n\n"
                        + "O Conselho de Eldrath convocou os maiores heróis do reino, os que haviam cruzado as Terras Devastadas e voltado com histórias. "
                        + "Um por um, partiram pelas estradas. Um por um, pararam de voltar.\n\n"
                        + "Restou você. Não o mais forte. Não o mais experiente. "
                        + "Apenas o último a ainda estar de pé.\n\n"
                        + "Liberte as cidades tomadas, fortaleça-se nas batalhas e reacenda a Torre de Cristal!"
        );
        painelBotoesPrologo.removeAll();
        JButton btnSair = criarBotaoPrincipal("Sair pelos Portões de Eldrath", DOURADO, BG_ESCURO);
        btnSair.addActionListener(e -> mostrarCenaArvore());
        painelBotoesPrologo.add(btnSair);
        painelBotoesPrologo.revalidate();
        painelBotoesPrologo.repaint();
        cardLayout.show(painelPrincipal, "PROLOGO");
    }

    private void mostrarCenaArvore() {
        areaPrologo.setText(
                "Você cruza os portões seguros de Eldrath rumo à Estrada das Sombras. "
                        + "O vento frio traz o medo do desconhecido, mas você sabe que o que está fazendo é certo.\n\n"
                        + "Ao longe, enxerga alguém caído no chão embaixo de uma árvore retorcida. "
                        + "Chegando mais perto, reconhece a insígnia do Conselho no corpo de um dos veteranos enviados antes de você...\n\n"
                        + "Ao lado do corpo há uma arma velha compatível com um " + heroi.pegarNomeClasse() + ". Deseja pegá-la?"
        );
        painelBotoesPrologo.removeAll();
        JButton btnPegar = criarBotaoPrincipal("Pegar Arma do Veterano", DOURADO, BG_ESCURO);
        btnPegar.addActionListener(e -> resolverEscolhaArvore(true));
        JButton btnRecusar = criarBotaoPrincipal("Respeitar o Corpo e Recusar", BG_CARD_ALT, TEXTO_CLARO);
        btnRecusar.addActionListener(e -> resolverEscolhaArvore(false));
        painelBotoesPrologo.add(btnPegar);
        painelBotoesPrologo.add(btnRecusar);
        painelBotoesPrologo.revalidate();
        painelBotoesPrologo.repaint();
    }

    private void resolverEscolhaArvore(boolean pegouArma) {
        StringBuilder texto = new StringBuilder();
        if (pegouArma) {
            Equipamento arma = RPG.criarArmaInicial(heroi);
            try {
                heroi.equiparArma(arma);
                texto.append("Você pega ").append(arma.pegarNome())
                        .append(" (+").append(arma.pegarDanoBonus()).append(" DMG, +")
                        .append(arma.pegarVelocidadeBonus()).append(" SPD) e presta silêncio ao antigo herói.\n\n");
            } catch (ClasseIncompativelException ex) {
                texto.append(ex.getMessage()).append("\n\n");
            }
        } else {
            texto.append("Você decide respeitar o descanso do ex-herói e segue de mãos vazias.\n\n");
        }
        texto.append("De repente, um rosnado ecoa atrás da árvore — um Lobo Sombrio salta para testar sua força!");

        areaPrologo.setText(texto.toString());
        painelBotoesPrologo.removeAll();
        JButton btnLutar = criarBotaoPrincipal("Enfrentar Lobo Sombrio!", VERMELHO_HP, TEXTO_CLARO);
        btnLutar.addActionListener(e -> {
            combateInicialArvore = true;
            iniciarCombate(RPG.criarLoboInicial(), () -> {
                combateInicialArvore = false;
                atualizarHub();
                cardLayout.show(painelPrincipal, "JORNADA");
                logAtivo = logJornada;
                registrarLog("Você sobreviveu ao primeiro teste e avista a Estrada das Sombras.");
            });
        });
        painelBotoesPrologo.add(btnLutar);
        painelBotoesPrologo.revalidate();
        painelBotoesPrologo.repaint();
    }

    private void atualizarHub() {
        Regiao r = regioes.get(indiceRegiaoAtual);
        Cidade c = r.pegarCidade();
        int libertadas = contarCidadesLibertadas();

        String arma = (heroi.pegarArmaEquipada() != null) ? heroi.pegarArmaEquipada().pegarNome() : "Nenhuma";
        lblHeroiTitulo.setText(heroi.pegarNome() + " — " + heroi.pegarNomeClasse() + " (Nível " + heroi.pegarNivel() + ")");
        lblHeroiAtributos.setText("DMG: " + heroi.pegarDano() + "  |  SPD: " + heroi.pegarVelocidade()
                + "  |  Ouro: " + heroi.pegarOuro() + "  |  Arma: " + arma);

        barraHpHub.setMaximum(heroi.pegarVidaMaxima());
        barraHpHub.setValue(heroi.pegarVida());
        barraHpHub.setString("HP: " + heroi.pegarVida() + " / " + heroi.pegarVidaMaxima());

        if (heroi instanceof Mago mago) {
            barraManaHub.setVisible(true);
            barraManaHub.setMaximum(mago.pegarManaMaxima());
            barraManaHub.setValue(mago.pegarMana());
            barraManaHub.setString("Mana: " + mago.pegarMana() + " / " + mago.pegarManaMaxima());
        } else {
            barraManaHub.setVisible(false);
        }

        barraXpHub.setMaximum(heroi.pegarXpProximoNivel());
        barraXpHub.setValue(heroi.pegarXpAcumulado());
        barraXpHub.setString("XP: " + heroi.pegarXpAcumulado() + " / " + heroi.pegarXpProximoNivel());

        lblRegiaoTitulo.setText(r.pegarNome() + " (Nível recomendado: " + r.pegarNivelRecomendado() + "+)");
        lblRegiaoDesc.setText(r.pegarDescricao());
        lblCidadeStatus.setText("Cidade local: " + c.pegarNome() + (c.estaLibertada() ? " [LIBERTADA]" : " [OCUPADA pelo Chefe]"));
        lblCidadeStatus.setForeground(c.estaLibertada() ? VERDE_XP : VERMELHO_HP);
        lblProgressoReino.setText("Progresso do Reino: " + libertadas + "/" + regioes.size() + " cidades libertadas");

        if (c.estaLibertada()) {
            btnCidadeOuChefe.setText("Entrar em " + c.pegarNome() + " (Mercado & Descanso)");
            btnCidadeOuChefe.setBackground(new Color(46, 134, 92));
        } else {
            btnCidadeOuChefe.setText("Desafiar Chefe de " + c.pegarNome());
            btnCidadeOuChefe.setBackground(new Color(156, 62, 68));
        }

        if (libertadas == regioes.size()) {
            btnTorreFinal.setText("Torre de Cristal (Chefe Final) [LIBERADA]");
            btnTorreFinal.setBackground(ROXO_CHEFE);
        } else {
            btnTorreFinal.setText("Torre de Cristal [Bloqueada: " + libertadas + "/3]");
            btnTorreFinal.setBackground(new Color(62, 54, 78));
        }
    }

    private int contarCidadesLibertadas() {
        int total = 0;
        for (Regiao r : regioes) {
            if (r.pegarCidade().estaLibertada()) {
                total++;
            }
        }
        return total;
    }

    private void explorarRegiao() {
        Regiao regiao = regioes.get(indiceRegiaoAtual);
        Inimigo monstro = RPG.geradorInimigo(regiao.pegarInimigosComuns(), heroi.pegarNivel());
        iniciarCombate(monstro, () -> {
            atualizarHub();
            cardLayout.show(painelPrincipal, "JORNADA");
            logAtivo = logJornada;
            if (RPG.RANDOM.nextInt(100) < 35) {
                int resp = JOptionPane.showConfirmDialog(
                        this,
                        "Uma carroça com lanternas aparece na estrada!\nÉ Bram, o Mercador Itinerante. Deseja ver os itens dele?",
                        "Mercador Itinerante",
                        JOptionPane.YES_NO_OPTION
                );
                if (resp == JOptionPane.YES_OPTION) {
                    abrirLojaDialog(RPG.criarMercadorItinerante(heroi));
                }
            }
        });
    }

    private void acaoCidadeOuChefe() {
        Cidade cidade = regioes.get(indiceRegiaoAtual).pegarCidade();
        if (cidade.estaLibertada()) {
            abrirCidadeDialog(cidade);
        } else {
            Chefe chefe = cidade.pegarChefeOcupante();
            int resp = JOptionPane.showConfirmDialog(
                    this,
                    "Para libertar " + cidade.pegarNome() + ", você enfrentará:\n"
                            + chefe.pegarNome() + ", " + chefe.pegarTitulo()
                            + " (HP: " + chefe.pegarVida() + " | DMG: " + chefe.pegarDano() + ").\n\nIniciar batalha agora?",
                    "Desafio de Chefe",
                    JOptionPane.YES_NO_OPTION
            );
            if (resp == JOptionPane.YES_OPTION) {
                iniciarCombate(chefe, () -> {
                    logAtivo = logJornada;
                    cidade.libertar(heroi);
                    if (indiceRegiaoAtual + 1 < regioes.size()) {
                        registrarLog("-> Nova região desbloqueada: " + regioes.get(indiceRegiaoAtual + 1).pegarNome() + "!");
                    }
                    atualizarHub();
                    cardLayout.show(painelPrincipal, "JORNADA");
                    JOptionPane.showMessageDialog(this,
                            "Você libertou " + cidade.pegarNome() + "!\nMercado e Estalagem gratuitos agora estão disponíveis.",
                            "Cidade Libertada!", JOptionPane.INFORMATION_MESSAGE);
                });
            }
        }
    }

    private void desafiarTorreFinal() {
        int libertadas = contarCidadesLibertadas();
        if (libertadas < regioes.size()) {
            JOptionPane.showMessageDialog(this,
                    "A barreira sombria bloqueia a Torre de Cristal!\nLiberte todas as " + regioes.size()
                            + " cidades primeiro (" + libertadas + "/" + regioes.size() + ").",
                    "Torre Bloqueada", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Chefe malakor = RPG.criarChefeFinal();
        int resp = JOptionPane.showConfirmDialog(this,
                "Você chegou ao topo da Torre de Cristal diante de Malakor, o Devorador da Luz!\n"
                        + "(HP: " + malakor.pegarVida() + " | DMG: " + malakor.pegarDano() + ")\n\nIniciar batalha final?",
                "Batalha Final", JOptionPane.YES_NO_OPTION);
        if (resp == JOptionPane.YES_OPTION) {
            iniciarCombate(malakor, this::exibirVitoriaFinal);
        }
    }

    // ==================== COMBATE ====================

    private void iniciarCombate(Inimigo inimigo, Runnable aoVencer) {
        this.inimigoAtual = inimigo;
        this.aoVencerBatalha = aoVencer;
        logCombate.setText("");
        logAtivo = logCombate;
        cardLayout.show(painelPrincipal, "COMBATE");

        if (inimigo instanceof Chefe chefe) {
            cardInimigo.setBorder(new LineBorder(ROXO_CHEFE, 2));
            chefe.anunciarChegada();
        } else {
            cardInimigo.setBorder(new LineBorder(BORDA_SUTIL, 1));
            registrarLog("--> Um " + inimigo.pegarNome() + " selvagem apareceu!");
        }
        atualizarCombate();
    }

    private void atualizarCombate() {
        lblCombateHeroiNome.setText(heroi.pegarNome() + " (" + heroi.pegarNomeClasse() + " Nvl " + heroi.pegarNivel() + ")");
        lblCombateHeroiAtributos.setText("DMG: " + heroi.pegarDano() + " | SPD: " + heroi.pegarVelocidade());
        barraHpCombateHeroi.setMaximum(heroi.pegarVidaMaxima());
        barraHpCombateHeroi.setValue(heroi.pegarVida());
        barraHpCombateHeroi.setString("HP: " + heroi.pegarVida() + " / " + heroi.pegarVidaMaxima());

        if (heroi instanceof Mago mago) {
            barraManaCombateHeroi.setVisible(true);
            barraManaCombateHeroi.setMaximum(mago.pegarManaMaxima());
            barraManaCombateHeroi.setValue(mago.pegarMana());
            barraManaCombateHeroi.setString("Mana: " + mago.pegarMana() + " / " + mago.pegarManaMaxima());
        } else {
            barraManaCombateHeroi.setVisible(false);
        }

        String prefixo = (inimigoAtual instanceof Chefe chefe) ? "[CHEFE] " + chefe.pegarNome() + ", " + chefe.pegarTitulo() : inimigoAtual.pegarNome();
        lblCombateInimigoNome.setText(prefixo);
        lblCombateInimigoAtributos.setText("DMG: " + inimigoAtual.pegarDano() + " | SPD: " + inimigoAtual.pegarVelocidade());
        barraHpCombateInimigo.setMaximum(inimigoAtual.pegarVidaMaxima());
        barraHpCombateInimigo.setValue(inimigoAtual.pegarVida());
        barraHpCombateInimigo.setString("HP: " + inimigoAtual.pegarVida() + " / " + inimigoAtual.pegarVidaMaxima());

        btnEspecial.setText(heroi.pegarNomeEspecial());
        btnEspecial.setEnabled(heroi.podeUsarEspecial());
        btnFugir.setEnabled(!(inimigoAtual instanceof Chefe));
    }

    private void turnoCombate(int acao) {
        if (acao == 2 && !heroi.podeUsarEspecial()) {
            registrarLog(heroi.motivoEspecialIndisponivel());
            return;
        }

        registrarLog("\n--- Novo Turno ---");
        boolean heroiPrimeiro = heroi.pegarVelocidade() >= inimigoAtual.pegarVelocidade();
        if (heroiPrimeiro) {
            executarAcaoHeroi(acao);
            if (inimigoAtual.estaVivo()) {
                inimigoAtual.atacar(heroi);
            }
        } else {
            inimigoAtual.atacar(heroi);
            if (heroi.estaVivo()) {
                executarAcaoHeroi(acao);
            }
        }
        heroi.avancarTurno();
        verificarFimDeCombate();
    }

    private void executarAcaoHeroi(int acao) {
        if (acao == 1) {
            heroi.atacar(inimigoAtual);
        } else {
            heroi.ataqueEspecial(inimigoAtual);
        }
    }

    private void usarItemCombate() {
        if (heroi.pegarInventario().pegarQuantidade() == 0) {
            JOptionPane.showMessageDialog(this, "Seu inventário está vazio!", "Mochila", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        List<Item> itens = heroi.pegarInventario().pegarTodosItens();
        Item[] opcoes = itens.toArray(new Item[0]);
        Item escolhido = (Item) JOptionPane.showInputDialog(
                this,
                "Escolha um item para usar:",
                "Usar Item em Combate",
                JOptionPane.PLAIN_MESSAGE,
                null,
                opcoes,
                opcoes[0]
        );
        if (escolhido == null) {
            return;
        }
        if (escolhido.usar(heroi)) {
            heroi.pegarInventario().removerItem(escolhido);
            if (inimigoAtual.estaVivo()) {
                inimigoAtual.atacar(heroi);
            }
            heroi.avancarTurno();
            verificarFimDeCombate();
        } else {
            atualizarCombate();
        }
    }

    private void tentarFugir() {
        if (inimigoAtual instanceof Chefe) {
            registrarLog("Não há escapatória contra um Chefe!");
            return;
        }
        int chanceFuga = Math.min(85, Math.max(40, 55 + (heroi.pegarVelocidade() - inimigoAtual.pegarVelocidade()) * 3));
        if (RPG.RANDOM.nextInt(100) < chanceFuga) {
            heroi.encerrarCombate();
            JOptionPane.showMessageDialog(this, "Você conseguiu escapar da batalha!", "Fuga", JOptionPane.INFORMATION_MESSAGE);
            atualizarHub();
            cardLayout.show(painelPrincipal, "JORNADA");
            logAtivo = logJornada;
            registrarLog("Você recuou da batalha contra " + inimigoAtual.pegarNome() + ".");
        } else {
            registrarLog("Você tentou fugir, mas " + inimigoAtual.pegarNome() + " bloqueou seu caminho!");
            inimigoAtual.atacar(heroi);
            heroi.avancarTurno();
            verificarFimDeCombate();
        }
    }

    private void verificarFimDeCombate() {
        atualizarCombate();
        if (!inimigoAtual.estaVivo()) {
            heroi.encerrarCombate();
            heroi.ganharXP(inimigoAtual);
            atualizarCombate();
            JOptionPane.showMessageDialog(this,
                    "Vitória! Você derrotou " + inimigoAtual.pegarNome() + "!\n"
                            + "+" + inimigoAtual.pegarXpConcebido() + " XP | +" + inimigoAtual.pegarOuroRecompensa() + " ouro.",
                    "Vitória", JOptionPane.INFORMATION_MESSAGE);
            if (aoVencerBatalha != null) {
                aoVencerBatalha.run();
            }
        } else if (!heroi.estaVivo()) {
            heroi.encerrarCombate();
            if (combateInicialArvore || contarCidadesLibertadas() == 0) {
                JOptionPane.showMessageDialog(this,
                        "A escuridão te engole... " + heroi.pegarNome() + " caiu antes de libertar a primeira cidade.",
                        "Derrota", JOptionPane.ERROR_MESSAGE);
                cardLayout.show(painelPrincipal, "CRIACAO");
            } else {
                RPG.tratarDerrota(heroi, regioes);
                JOptionPane.showMessageDialog(this,
                        "Você caiu em combate!\nMoradores levaram você de volta à última cidade libertada (perdeu 25% do ouro).",
                        "Resgatado!", JOptionPane.WARNING_MESSAGE);
                atualizarHub();
                cardLayout.show(painelPrincipal, "JORNADA");
                logAtivo = logJornada;
            }
        }
    }

    // ==================== DIÁLOGOS DE CIDADE, LOJA, MOCHILA, MAPA ====================

    private void abrirCidadeDialog(Cidade cidade) {
        JDialog dialog = new JDialog(this, cidade.pegarNome() + " (Libertada)", true);
        dialog.setSize(480, 340);
        dialog.setLocationRelativeTo(this);

        JPanel painel = new JPanel(new BorderLayout(12, 12));
        painel.setBackground(BG_ESCURO);
        painel.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel titulo = new JLabel("Bem-vindo de volta a " + cidade.pegarNome(), SwingConstants.CENTER);
        titulo.setFont(new Font("Serif", Font.BOLD, 20));
        titulo.setForeground(DOURADO);
        painel.add(titulo, BorderLayout.NORTH);

        JPanel botoes = new JPanel(new GridLayout(4, 1, 10, 10));
        botoes.setOpaque(false);

        JButton btnDescansar = criarBotaoPrincipal("Descansar na Estalagem (HP e Mana completos)", new Color(46, 134, 92), TEXTO_CLARO);
        btnDescansar.addActionListener(e -> {
            heroi.descansar();
            atualizarHub();
            JOptionPane.showMessageDialog(dialog, "Você descansou na estalagem! Toda sua energia foi restaurada.", "Estalagem", JOptionPane.INFORMATION_MESSAGE);
        });

        JButton btnMercado = criarBotaoPrincipal("Visitar " + cidade.pegarMercado().pegarNome(), new Color(64, 102, 184), TEXTO_CLARO);
        btnMercado.addActionListener(e -> abrirLojaDialog(cidade.pegarMercado()));

        JButton btnConversar = criarBotaoPrincipal("Conversar com os Cidadãos", BG_CARD_ALT, TEXTO_CLARO);
        btnConversar.addActionListener(e -> JOptionPane.showMessageDialog(dialog,
                "Cidadão de " + cidade.pegarNome() + ":\n\"" + cidade.pegarDicaHistoria() + "\"",
                "Conversa", JOptionPane.INFORMATION_MESSAGE));

        JButton btnSair = criarBotaoPrincipal("Voltar à Estrada", new Color(80, 52, 56), TEXTO_CLARO);
        btnSair.addActionListener(e -> dialog.dispose());

        botoes.add(btnDescansar);
        botoes.add(btnMercado);
        botoes.add(btnConversar);
        botoes.add(btnSair);

        painel.add(botoes, BorderLayout.CENTER);
        dialog.setContentPane(painel);
        dialog.setVisible(true);
    }

    private void abrirLojaDialog(Loja loja) {
        JDialog dialog = new JDialog(this, loja.pegarNome(), true);
        dialog.setSize(760, 480);
        dialog.setLocationRelativeTo(this);

        JPanel raiz = new JPanel(new BorderLayout(12, 12));
        raiz.setBackground(BG_ESCURO);
        raiz.setBorder(new EmptyBorder(16, 18, 16, 18));

        JLabel lblOuro = new JLabel("Seu Ouro: " + heroi.pegarOuro() + " moedas  |  Sua Classe: " + heroi.pegarNomeClasse());
        lblOuro.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblOuro.setForeground(DOURADO);
        raiz.add(lblOuro, BorderLayout.NORTH);

        DefaultListModel<Item> modelComprar = new DefaultListModel<>();
        DefaultListModel<Item> modelVender = new DefaultListModel<>();
        Runnable recarregar = () -> {
            modelComprar.clear();
            for (Item item : loja.pegarEstoque()) {
                modelComprar.addElement(item);
            }
            modelVender.clear();
            for (Item item : heroi.pegarInventario().pegarTodosItens()) {
                modelVender.addElement(item);
            }
            lblOuro.setText("Seu Ouro: " + heroi.pegarOuro() + " moedas  |  Sua Classe: " + heroi.pegarNomeClasse());
            atualizarHub();
        };
        recarregar.run();

        JList<Item> listaCompra = criarListaEstilizada(modelComprar);
        JList<Item> listaVenda = criarListaEstilizada(modelVender);

        JPanel centro = new JPanel(new GridLayout(1, 2, 12, 0));
        centro.setOpaque(false);

        JPanel colCompra = criarCard();
        colCompra.setLayout(new BorderLayout(8, 8));
        JLabel tCompra = new JLabel("Itens à Venda");
        tCompra.setForeground(DOURADO);
        tCompra.setFont(new Font("SansSerif", Font.BOLD, 14));
        colCompra.add(tCompra, BorderLayout.NORTH);
        colCompra.add(new JScrollPane(listaCompra), BorderLayout.CENTER);
        JButton btnComprar = criarBotaoPrincipal("Comprar Selecionado", new Color(46, 134, 92), TEXTO_CLARO);
        btnComprar.addActionListener(e -> {
            int idx = listaCompra.getSelectedIndex();
            if (idx < 0) {
                return;
            }
            Item alvo = modelComprar.get(idx);
            if (alvo instanceof Equipamento eq && !eq.compativelCom(heroi)) {
                int r = JOptionPane.showConfirmDialog(dialog,
                        eq.pegarNome() + " é exclusivo para " + eq.pegarQualClasse() + ".\nComprar mesmo assim?",
                        "Classe Diferente", JOptionPane.YES_NO_OPTION);
                if (r != JOptionPane.YES_OPTION) {
                    return;
                }
            }
            try {
                Item comprado = loja.comprarItem(heroi, idx);
                if (comprado instanceof Equipamento eq && eq.compativelCom(heroi)) {
                    int r = JOptionPane.showConfirmDialog(dialog,
                            "Você comprou " + eq.pegarNome() + "!\nDeseja equipar agora?",
                            "Equipar Arma", JOptionPane.YES_NO_OPTION);
                    if (r == JOptionPane.YES_OPTION) {
                        heroi.equiparArma(eq);
                    } else {
                        heroi.pegarInventario().adicionarItem(eq, true);
                    }
                } else {
                    heroi.pegarInventario().adicionarItem(comprado, true);
                }
                recarregar.run();
            } catch (OuroInsuficienteException | ClasseIncompativelException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Aviso", JOptionPane.WARNING_MESSAGE);
            }
        });
        colCompra.add(btnComprar, BorderLayout.SOUTH);

        JPanel colVenda = criarCard();
        colVenda.setLayout(new BorderLayout(8, 8));
        JLabel tVenda = new JLabel("Sua Mochila (Venda por 50%)");
        tVenda.setForeground(TEXTO_CLARO);
        tVenda.setFont(new Font("SansSerif", Font.BOLD, 14));
        colVenda.add(tVenda, BorderLayout.NORTH);
        colVenda.add(new JScrollPane(listaVenda), BorderLayout.CENTER);
        JButton btnVender = criarBotaoPrincipal("Vender Selecionado", new Color(164, 114, 42), TEXTO_CLARO);
        btnVender.addActionListener(e -> {
            int idx = listaVenda.getSelectedIndex();
            if (idx < 0) {
                return;
            }
            Item item = modelVender.get(idx);
            int ganho = loja.venderItem(heroi, item);
            JOptionPane.showMessageDialog(dialog, "Você vendeu " + item.pegarNome() + " por " + ganho + " ouro!", "Venda", JOptionPane.INFORMATION_MESSAGE);
            recarregar.run();
        });
        colVenda.add(btnVender, BorderLayout.SOUTH);

        centro.add(colCompra);
        centro.add(colVenda);
        raiz.add(centro, BorderLayout.CENTER);

        JButton btnFechar = criarBotaoPrincipal("Sair da Loja", BG_CARD_ALT, TEXTO_CLARO);
        btnFechar.addActionListener(e -> dialog.dispose());
        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rodape.setOpaque(false);
        rodape.add(btnFechar);
        raiz.add(rodape, BorderLayout.SOUTH);

        dialog.setContentPane(raiz);
        dialog.setVisible(true);
    }

    private void abrirMochilaDialog() {
        JDialog dialog = new JDialog(this, "Mochila & Equipamentos", true);
        dialog.setSize(620, 420);
        dialog.setLocationRelativeTo(this);

        JPanel raiz = new JPanel(new BorderLayout(12, 12));
        raiz.setBackground(BG_ESCURO);
        raiz.setBorder(new EmptyBorder(16, 18, 16, 18));

        String armaAtual = (heroi.pegarArmaEquipada() != null) ? heroi.pegarArmaEquipada().toString() : "Nenhuma arma equipada";
        JLabel lblArma = new JLabel("Arma equipada: " + armaAtual);
        lblArma.setForeground(DOURADO);
        lblArma.setFont(new Font("SansSerif", Font.BOLD, 13));
        raiz.add(lblArma, BorderLayout.NORTH);

        DefaultListModel<Item> model = new DefaultListModel<>();
        Runnable recarregar = () -> {
            model.clear();
            for (Item it : heroi.pegarInventario().pegarTodosItens()) {
                model.addElement(it);
            }
            String eq = (heroi.pegarArmaEquipada() != null) ? heroi.pegarArmaEquipada().toString() : "Nenhuma arma equipada";
            lblArma.setText("Arma equipada: " + eq);
            atualizarHub();
        };
        recarregar.run();

        JList<Item> lista = criarListaEstilizada(model);
        raiz.add(new JScrollPane(lista), BorderLayout.CENTER);

        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rodape.setOpaque(false);
        JButton btnUsar = criarBotaoPrincipal("Usar / Equipar", new Color(46, 134, 92), TEXTO_CLARO);
        btnUsar.addActionListener(e -> {
            int idx = lista.getSelectedIndex();
            if (idx < 0) {
                return;
            }
            Item item = model.get(idx);
            if (item.usar(heroi)) {
                heroi.pegarInventario().removerItem(item);
                recarregar.run();
            } else {
                JOptionPane.showMessageDialog(dialog, "Não foi possível usar/equipar este item agora.", "Mochila", JOptionPane.WARNING_MESSAGE);
            }
        });
        JButton btnFechar = criarBotaoPrincipal("Fechar", BG_CARD_ALT, TEXTO_CLARO);
        btnFechar.addActionListener(e -> dialog.dispose());
        rodape.add(btnUsar);
        rodape.add(btnFechar);
        raiz.add(rodape, BorderLayout.SOUTH);

        dialog.setContentPane(raiz);
        dialog.setVisible(true);
    }

    private void abrirMapaViagem() {
        int maxDesbloqueada = Math.min(regioes.size() - 1, contarCidadesLibertadas());
        String[] opcoes = new String[maxDesbloqueada + 1];
        for (int i = 0; i <= maxDesbloqueada; i++) {
            Regiao r = regioes.get(i);
            String st = r.pegarCidade().estaLibertada() ? "[Libertada]" : "[Ocupada]";
            opcoes[i] = r.pegarNome() + " — " + r.pegarCidade().pegarNome() + " " + st;
        }
        String escolha = (String) JOptionPane.showInputDialog(
                this,
                "Escolha a região para viajar:",
                "Mapa de Eldrath",
                JOptionPane.PLAIN_MESSAGE,
                null,
                opcoes,
                opcoes[indiceRegiaoAtual]
        );
        if (escolha != null) {
            for (int i = 0; i < opcoes.length; i++) {
                if (opcoes[i].equals(escolha)) {
                    indiceRegiaoAtual = i;
                    atualizarHub();
                    registrarLog("Você viajou até " + regioes.get(i).pegarNome() + ".");
                    break;
                }
            }
        }
    }

    private void exibirVitoriaFinal() {
        atualizarHub();
        cardLayout.show(painelPrincipal, "JORNADA");
        logAtivo = logJornada;
        registrarLog("\n=== A LUZ DA TORRE DE CRISTAL BRILHA NOVAMENTE! ===");
        JOptionPane.showMessageDialog(this,
                "VITÓRIA ÉPICA!\n\nMalakor foi derrotado e a Torre de Cristal voltou a iluminar Eldrath!\n\n"
                        + "Herói: " + heroi.pegarNome() + " (" + heroi.pegarNomeClasse() + ")\n"
                        + "Nível Final: " + heroi.pegarNivel() + "\n"
                        + "Monstros Derrotados: " + heroi.pegarMonstrosDerrotados() + "\n"
                        + "Ouro Acumulado: " + heroi.pegarOuro() + " moedas",
                "O Reino de Eldrath foi Salvo!",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // ==================== HELPERS VISUAIS ====================

    private JPanel criarCard() {
        JPanel p = new JPanel();
        p.setBackground(BG_CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDA_SUTIL, 1), new EmptyBorder(12, 14, 12, 14)));
        return p;
    }

    private JButton criarBotaoPrincipal(String texto, Color fundo, Color frente) {
        JButton b = new JButton(texto);
        b.setBackground(fundo);
        b.setForeground(frente);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDA_SUTIL, 1), new EmptyBorder(9, 14, 9, 14)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JProgressBar criarBarra(Color cor) {
        JProgressBar bar = new JProgressBar();
        bar.setStringPainted(true);
        bar.setForeground(cor);
        bar.setBackground(BG_ESCURO);
        bar.setBorder(new LineBorder(BORDA_SUTIL, 1));
        bar.setFont(new Font("SansSerif", Font.BOLD, 12));
        return bar;
    }

    private JTextArea criarAreaLog() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBackground(new Color(16, 19, 27));
        area.setForeground(TEXTO_CLARO);
        area.setFont(new Font("Monospaced", Font.PLAIN, 13));
        area.setBorder(new EmptyBorder(10, 12, 10, 12));
        return area;
    }

    private <T> JList<T> criarListaEstilizada(DefaultListModel<T> model) {
        JList<T> lista = new JList<>(model);
        lista.setBackground(new Color(22, 26, 36));
        lista.setForeground(TEXTO_CLARO);
        lista.setSelectionBackground(new Color(64, 102, 184));
        lista.setSelectionForeground(Color.WHITE);
        lista.setFont(new Font("SansSerif", Font.PLAIN, 12));
        return lista;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            new RPGSwing().setVisible(true);
        });
    }
}
