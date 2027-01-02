package io.github.igorpacheco1.gamechanger.discord;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.dv8tion.jda.api.interactions.commands.Command;

/** Comandos clicáveis no meio do texto. Precisam do id que o Discord dá a cada comando. */
final class Atalhos {

    private final Map<String, String> mencoes = new ConcurrentHashMap<>();

    void guardar(List<Command> comandos) {
        comandos.forEach(comando -> mencoes.put(comando.getName(), comando.getAsMention()));
    }

    /** Comando clicável, ou só o nome dele se o Discord ainda não respondeu. */
    String de(String comando) {
        return mencoes.getOrDefault(comando, "/" + comando);
    }
}
