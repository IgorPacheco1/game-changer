# Game Changer

Bot de Discord em português que reúne, em um lugar só, receitas de crafting e locais de itens de vários jogos de sobrevivência.

> **Status:** em desenvolvimento. Os comandos abaixo já funcionam, menos o `/dica` e o `/meta`, que estão planejados.

## Comandos

| Comando | O que faz | Versão |
|---|---|---|
| `/ajuda` | Ensina a usar o bot, com exemplos do jogo ativo | v0.1 |
| `/jogo` | Escolhe o jogo dos seus comandos e mostra qual está ativo | v0.1 |
| `/craft item quantidade` | Mostra o que pegar e o que fazer em cada bancada, com o tempo. O botão "O que falta?" desconta o que você já tem | v0.1 |
| `/item item` | Mostra o que é o item, onde achar e onde é usado | v0.2 |
| `/planeta planeta` | Astroneer: recursos de cada camada, gases, perigos e como ligar o núcleo | v0.2 |
| `/energia planeta` | Astroneer: se vale usar sol ou vento e quanto cada painel rende | v0.2 |
| `/troca recurso quantidade` | Astroneer: quantas sucatas custa um recurso | v0.2 |
| `/chefe chefe` | Core Keeper: onde fica, vida, como vencer e como invocar | v0.2 |
| `/minerar parede` | Core Keeper: qual picareta quebra a parede e em quantos golpes | v0.2 |
| `/cozinhar objetivo` | Core Keeper: pratos para lutar, minerar, explorar ou aguentar mais dano | v0.2 |
| `/dica` | Mostra dicas do jogo | v0.3 |
| `/meta` | Mostra as armas do meta em jogos competitivos | Futuro |

## Jogos

| Jogo | Itens | Receitas |
|---|---|---|
| Astroneer | 188 | 160 |
| Core Keeper | 694 | 541 |

Cada pessoa escolhe o próprio jogo, e a escolha vale em qualquer servidor. Toda resposta mostra a cor e o nome do jogo ativo. Um comando de outro jogo oferece a troca.

Para adicionar um jogo, crie um arquivo JSON em `src/main/resources/jogos`, usando um dos que já existem como modelo. As imagens são opcionais e ficam em `src/main/resources/imagens`:

- `placas/<jogo>.png`: aparece no `/jogo`.
- `icones/<jogo>/<item>.png`: o bot envia para o Discord ao iniciar e mostra ao lado do item.
- `guias/<comando>/<opção>.png`: aparece nos comandos que só existem em um jogo.

Os comandos próprios são opcionais. Os dados deles ficam em `src/main/resources/guias`, e cada jogo tem uma classe em `discord`, como `ComandosAstroneer`.

As imagens são desenhos próprios, e não arte dos jogos.

## Como rodar o bot

1. No [portal do Discord](https://discord.com/developers/applications), crie uma aplicação e copie o token na página **Bot**.
2. Copie o `.env.example` para `.env` e cole o token. Nunca publique esse arquivo.
3. Rode o bot:

```bash
./mvnw compile exec:java       # Linux e macOS
.\mvnw.cmd compile exec:java   # Windows (PowerShell)
```

Ao iniciar, ele mostra no terminal o link para adicioná-lo a um servidor.

## Tecnologias

Java 21, Maven, SQLite, JUnit e [JDA](https://github.com/discord-jda/JDA) (biblioteca do Discord).

## Organização do código

O código é dividido em quatro partes:

- `discord`: recebe os comandos e monta as respostas.
- `crafting`: faz os cálculos. Não conhece o Discord nem o banco, por isso pode ser testado sozinho.
- `guias`: dados e contas dos comandos de cada jogo, como planetas e chefes.
- `dados`: lê os JSONs e acessa o SQLite.

## Como rodar os testes

Você precisa do JDK 21. O Maven é baixado sozinho na primeira vez.

```bash
./mvnw verify       # Linux e macOS
.\mvnw.cmd verify   # Windows (PowerShell)
```

## Fonte dos dados

As receitas vieram das wikis da comunidade, listadas nos campos de `fontes` de cada JSON. Os nomes em português são traduções próprias e podem ser diferentes dos nomes no jogo. Este projeto não é oficial e não tem ligação com os criadores dos jogos.

## Privacidade e termos

O bot guarda só o seu ID do Discord e o jogo que você escolheu. Veja a [Política de Privacidade](PRIVACIDADE.md) e os [Termos de Uso](TERMOS.md).
