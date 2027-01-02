package io.github.igorpacheco1.gamechanger.discord;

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

    static Optional<byte[]> icone(Jogo jogo, String slug) {
        return ler("icones/" + jogo.slug() + "/" + slug);
    }

    /** Imagem da resposta de um comando próprio de um jogo. */
    static Optional<byte[]> guia(String comando, String opcao) {
        return ler("guias/" + comando + "/" + opcao);
    }

    private static Optional<byte[]> ler(String nome) {
        try (InputStream arquivo = Imagens.class.getResourceAsStream("/imagens/" + nome + ".png")) {
            return arquivo == null ? Optional.empty() : Optional.of(arquivo.readAllBytes());
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível ler a imagem " + nome, e);
        }
    }
}
