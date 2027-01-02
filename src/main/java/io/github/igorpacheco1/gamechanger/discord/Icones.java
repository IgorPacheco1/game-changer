package io.github.igorpacheco1.gamechanger.discord;

import io.github.igorpacheco1.gamechanger.crafting.Item;
import io.github.igorpacheco1.gamechanger.crafting.Jogo;
import io.github.igorpacheco1.gamechanger.dados.Recursos;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.entities.Icon;
import net.dv8tion.jda.api.entities.emoji.ApplicationEmoji;

/** Ícones dos itens, guardados no Discord como emojis do bot. Sem o ícone, a mensagem sai só com texto. */
final class Icones {

    private final Map<String, String> emojis = new ConcurrentHashMap<>();

    /** Envia os ícones que o Discord ainda não tem. Uma falha aqui não impede o bot de funcionar. */
    void enviar(JDA bot, List<Jogo> jogos) {
        try {
            for (ApplicationEmoji emoji : bot.retrieveApplicationEmojis().complete()) {
                emojis.put(emoji.getName(), emoji.getFormatted());
            }
            for (Jogo jogo : jogos) {
                for (String slug : Recursos.listar("/imagens/icones/" + jogo.slug(), ".png")) {
                    String nome = nome(jogo, slug);
                    if (!emojis.containsKey(nome)) {
                        var imagem = Icon.from(Imagens.icone(jogo, slug).orElseThrow());
                        var emoji = bot.createApplicationEmoji(nome, imagem).complete();
                        emojis.put(nome, emoji.getFormatted());
                    }
                }
            }
        } catch (RuntimeException e) {
            System.err.println("Não foi possível enviar todos os ícones: " + e.getMessage());
        }
    }

    /** Ícone seguido de espaço, ou texto vazio se o item não tiver ícone. */
    String de(Jogo jogo, Item item) {
        return de(jogo, item.slug());
    }

    String de(Jogo jogo, String slug) {
        String emoji = emojis.get(nome(jogo, slug));
        return emoji == null ? "" : emoji + " ";
    }

    /** O Discord só aceita letras, números e sublinhado. */
    static String nome(Jogo jogo, String slug) {
        return (jogo.slug() + "_" + slug).replace('-', '_');
    }
}
