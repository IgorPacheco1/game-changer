package io.github.igorpacheco1.gamechanger.discord;

import io.github.igorpacheco1.gamechanger.crafting.Item;
import io.github.igorpacheco1.gamechanger.crafting.Jogo;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Optional;

/** Lê as imagens de {@code resources/imagens}. Todas são opcionais. */
final class Imagens {

    private Imagens() {}

    static Optional<byte[]> placa(Jogo jogo) {
        return ler("placas/" + jogo.slug());
    }

    static Optional<byte[]> icone(Jogo jogo, Item item) {
        return ler("icones/" + jogo.slug() + "/" + item.slug());
    }

    private static Optional<byte[]> ler(String nome) {
        try (InputStream arquivo = Imagens.class.getResourceAsStream("/imagens/" + nome + ".png")) {
            return arquivo == null ? Optional.empty() : Optional.of(arquivo.readAllBytes());
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível ler a imagem " + nome, e);
        }
    }
}
