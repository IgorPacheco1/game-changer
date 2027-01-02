package io.github.igorpacheco1.gamechanger.discord;

import io.github.igorpacheco1.gamechanger.crafting.Item;
import io.github.igorpacheco1.gamechanger.crafting.Jogo;
import java.util.List;
import java.util.Map;
import java.util.Optional;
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
                for (Item item : jogo.itens()) {
                    String nome = nome(jogo, item);
                    Optional<byte[]> imagem = Imagens.icone(jogo, item);
                    if (imagem.isPresent() && !emojis.containsKey(nome)) {
                        var emoji = bot.createApplicationEmoji(nome, Icon.from(imagem.get())).complete();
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
        String emoji = emojis.get(nome(jogo, item));
        return emoji == null ? "" : emoji + " ";
    }

    /** O Discord só aceita letras, números e sublinhado. */
    static String nome(Jogo jogo, Item item) {
        return (jogo.slug() + "_" + item.slug()).replace('-', '_');
    }
}
