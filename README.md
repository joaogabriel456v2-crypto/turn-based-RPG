# ⚔️ O Reino de Eldrath — RPG de Turno em Java

Um RPG de fantasia sombria baseado em turnos desenvolvido em **Java**, jogável tanto via **Interface Gráfica (Java Swing)** quanto diretamente pelo **Terminal (Console)**.

---

## 📖 História

Há três séculos, o reino de **Eldrath** prosperava sob a luz da **Torre de Cristal**, um farol erguido pelos primeiros reis para manter as criaturas das Terras Devastadas afastadas das vilas e estradas.

Há sete noites, a luz se apagou.

O Conselho convocou os maiores heróis do reino, mas um a um eles partiram e não retornaram. Restou apenas você — não o mais forte nem o mais experiente, mas o último ainda de pé. Sua missão é explorar as regiões do reino, libertar as cidades ocupadas, fortalecer seu personagem e derrotar **Malakor, o Devorador da Luz**, no topo da Torre de Cristal.

---

## ✨ Funcionalidades

- **Dois modos de jogo:** Interface gráfica em Java Swing (`ui.RPGSwing`) com tema *Dark Fantasy* e versão clássica em console (`jogo.RPG`).
- **4 classes jogáveis** com atributos, passivas e habilidades especiais distintas.
- **Progressão de campanha em 3 regiões + Torre Final**, com monstros que escalam com o nível do herói.
- **Combate estratégico por turnos**, com ordem de ação definida pela velocidade (`SPD`), habilidades especiais com custo de mana ou recarga, uso de itens e tentativa de fuga.
- **Chefes regionais e Chefe Final**, com falas de entrada e ataques especiais a cada 3 turnos.
- **Cidades libertáveis**, desbloqueando **Estalagem** (recuperação gratuita de HP e Mana) e **Mercado** (compra e venda de equipamentos e poções).
- **Mercador Itinerante (Bram)** com chance de aparição após vitórias em exploração, trazendo armas raras e poções em promoção.
- **Sistema de inventário e equipamentos** com restrição de classe e troca automática de arma equipada.

---

## 🛡️ Classes Jogáveis

| Classe | HP | Dano | Velocidade | Recurso / Passiva | Habilidade Especial |
| :--- | :---: | :---: | :---: | :--- | :--- |
| **Guerreiro** | 100 | 14 | 10 | **Fúria:** aumenta o dano em até +45% conforme perde HP | **Golpe Sísmico** (`1,45x` de dano, recarga de 3 turnos) |
| **Mago** | 62 | 16 | 10 | **Mana (90 MP):** ataques básicos regeneram +12 de Mana | **Bola de Fogo** (`1,55x` de dano, custo de 35 de Mana) |
| **Arqueiro** | 72 | 13 | 14 | Alta agilidade e disparo carregado | **Mirar** (potencializa o próximo ataque para `2,2x` de dano) |
| **Algoz** | 76 | 12 | 18 | Altíssima velocidade para agir primeiro | **Golpes Múltiplos** (2 a 3 golpes de `55%` do dano, recarga de 3 turnos) |

---

## 🗺️ Regiões e Chefes

| Região | Nível Rec. | Cidade | Chefe Ocupante |
| :--- | :---: | :--- | :--- |
| **Estrada das Sombras** | 2+ | Vila de Solária | **Krag**, o Capitão Goblin |
| **Pântano Cinzento** | 4+ | Porto Cinzento | **Vespera**, a Feiticeira do Pântano |
| **Ruínas de Ferro** | 6+ | Bastião de Pedra | **General Vorlag**, o Guardião da Ponte |
| **Torre de Cristal** *(Final)* | — | — | **Malakor**, o Devorador da Luz |

---

## 📁 Estrutura do Projeto

```text
.
├── excecoes/
│   ├── ClasseIncompativelException.java   # Erro ao equipar arma de outra classe
│   ├── InventarioVazioException.java      # Erro ao acessar inventário sem itens
│   └── OuroInsuficienteException.java     # Erro ao tentar comprar sem ouro suficiente
├── itens/
│   ├── Item.java                          # Classe abstrata base para itens
│   ├── Equipamento.java                   # Armas com bônus de HP, Dano e Velocidade
│   ├── Inventario.java                    # Gerenciamento da mochila do herói
│   ├── PocaoDeCura.java                   # Restauração de HP
│   └── PocaoDeMana.java                   # Restauração de Mana (exclusiva para Magos)
├── jogo/
│   ├── Entrada.java                       # Utilitário de leitura segura no console
│   └── RPG.java                           # Motor principal do jogo e versão em terminal
├── mundo/
│   ├── Cidade.java                        # Cidades libertáveis com estalagem e mercado
│   ├── Loja.java                          # Compra e venda de itens e equipamentos
│   └── Regiao.java                        # Regiões com monstros comuns e cidade local
├── personagens/
│   ├── Personagem.java                    # Classe abstrata base para combatentes
│   ├── Heroi.java                         # Classe abstrata com XP, nível, ouro e inventário
│   ├── Guerreiro.java                     # Implementação da classe Guerreiro
│   ├── Mago.java                          # Implementação da classe Mago
│   ├── Arqueiro.java                      # Implementação da classe Arqueiro
│   ├── Algoz.java                         # Implementação da classe Algoz
│   ├── Inimigo.java                       # Monstros comuns com clonagem dinâmica
│   └── Chefe.java                         # Chefes com título, introdução e golpe especial
└── ui/
    └── RPGSwing.java                      # Interface gráfica completa em Java Swing
```

---

## 🧠 Conceitos de POO Aplicados

- **Abstração e Herança:** Hierarquias `Personagem → Heroi → {Guerreiro, Mago, Arqueiro, Algoz}`, `Personagem → Inimigo → Chefe` e `Item → {Equipamento, PocaoDeCura, PocaoDeMana}`.
- **Polimorfismo Dinâmico e Estático:** Sobrescrita de `atacar`, `ataqueEspecial`, `usar` e `status`, além de sobrecargas de métodos e construtores em `RPG.geradorInimigo`, `Inimigo`, `Inventario.adicionarItem`, `PocaoDeCura` e `PocaoDeMana`.
- **Encapsulamento:** Atributos protegidos/privados com exposição controlada e listas somente leitura (`Collections.unmodifiableList`).
- **Tratamento de Exceções:** Exceções customizadas no pacote `excecoes` para regras de negócio do jogo.

---

## 🚀 Como Executar

### Pré-requisitos

- **Java JDK 17 ou superior** instalado (testado no JDK 26).

### 1. Clonar o repositório

```bash
git clone https://github.com/joaogabriel456v2-crypto/turn-based-RPG.git
cd turn-based-RPG
```

### 2. Compilar o projeto

**Linux / macOS (Bash):**
```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find . -name "*.java")
```

**Windows (PowerShell):**
```powershell
New-Item -ItemType Directory -Force -Path out | Out-Null
$files = Get-ChildItem -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d out $files
```

### 3. Jogar

**Modo Interface Gráfica (Swing):**
```bash
java -cp out ui.RPGSwing
```

**Modo Terminal (Console):**
```bash
java -cp out jogo.RPG
```
