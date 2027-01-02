package io.github.igorpacheco1.gamechanger.discord;

import io.github.igorpacheco1.gamechanger.dados.EscolhasDeJogo;
import io.github.igorpacheco1.gamechanger.dados.LeitorDeJogos;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;
import net.dv8tion.jda.api.JDABuilder;

/** Liga o bot. */
public final class GameChanger {

    private GameChanger() {}

    public static void main(String[] args) throws IOException, InterruptedException {
        String token = token();
        if (token == null || token.isBlank()) {
            System.err.println("Falta o token. Copie o .env.example para .env e preencha o DISCORD_TOKEN.");
            System.exit(1);
        }

        var jogos = LeitorDeJogos.lerTodos();
        var icones = new Icones();
        var atalhos = new Atalhos();
        var doJogo = ComandoDeJogo.todos(jogos, icones);
        var comandos = new Comandos(
                jogos, doJogo, new EscolhasDeJogo("game-changer.db"), new Mensagens(icones, atalhos, doJogo));
        // Comandos de barra não precisam de nenhuma permissão especial para ler mensagens.
        var bot = JDABuilder.createLight(token, List.of()).addEventListeners(comandos).build();
        bot.updateCommands().addCommands(Comandos.definicoes(doJogo)).queue(atalhos::guardar);
        bot.awaitReady();
        icones.enviar(bot, jogos);
        System.out.println("Bot no ar. Para adicionar a um servidor: " + bot.getInviteUrl());
    }

    /** Usa a variável de ambiente, ou o arquivo .env se ela não existir. */
    private static String token() throws IOException {
        String token = System.getenv("DISCORD_TOKEN");
        Path arquivo = Path.of(".env");
        if (token != null || !Files.exists(arquivo)) {
            return token;
        }
        var env = new Properties();
        try (var leitor = Files.newBufferedReader(arquivo)) {
            env.load(leitor);
        }
        return env.getProperty("DISCORD_TOKEN");
    }
}
