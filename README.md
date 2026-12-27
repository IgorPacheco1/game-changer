# Game Changer

Bot de Discord em português que reúne, em um lugar só, receitas de crafting e locais de itens de vários jogos de sobrevivência.

> **Status:** em planejamento. Os dados dos dois primeiros jogos estão prontos; os comandos ainda não funcionam.

## Comandos planejados

| Comando | O que faz | Versão |
|---|---|---|
| `/craft jogo item quantidade` | Mostra a receita, a bancada e o total de matéria-prima | v0.1 |
| `/item jogo item` | Mostra o que é o item, onde achar e onde é usado | v0.2 |
| `/falta jogo item` | Calcula o que falta com base no que você já tem | v0.2 |
| `/dica jogo` | Mostra dicas do jogo | v0.3 |
| `/meta jogo` | Mostra as armas do meta em jogos competitivos | Futuro |

## Jogos

| Jogo | Itens | Receitas |
|---|---|---|
| Astroneer | 34 | 23 |
| Core Keeper | 31 | 22 |

Para adicionar um jogo, crie um arquivo JSON em `src/main/resources/jogos`. O formato está em [docs/adicionar-jogo.md](docs/adicionar-jogo.md).

## Tecnologias

Java 21, Maven, SQLite, JUnit e [JDA](https://github.com/discord-jda/JDA) (biblioteca do Discord).

## Organização do código

O código será dividido em três partes:

- `discord`: recebe os comandos e monta as respostas.
- `crafting`: faz os cálculos. Não conhece o Discord nem o banco, por isso pode ser testado sozinho.
- `dados`: lê os JSONs e acessa o SQLite.

## Como rodar os testes

Você precisa do JDK 21. O Maven é baixado sozinho na primeira vez.

```bash
./mvnw verify       # Linux e macOS
.\mvnw.cmd verify   # Windows (PowerShell)
```

O fluxo de branches, commits e pull requests está em [CONTRIBUTING.md](CONTRIBUTING.md).

## Fonte dos dados

As receitas vieram das wikis da comunidade, listadas no campo `fontes` de cada JSON. Os nomes em português são traduções próprias e podem ser diferentes dos nomes no jogo. Este projeto não é oficial e não tem ligação com os criadores dos jogos.
