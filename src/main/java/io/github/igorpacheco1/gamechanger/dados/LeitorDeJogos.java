package io.github.igorpacheco1.gamechanger.dados;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import io.github.igorpacheco1.gamechanger.crafting.Jogo;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

/** Lê os jogos da pasta {@code resources/jogos}. */
public final class LeitorDeJogos {

    private static final ObjectMapper JSON =
            new ObjectMapper().setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE);

    private LeitorDeJogos() {}

    public static Jogo ler(String slug) {
        try (InputStream arquivo = LeitorDeJogos.class.getResourceAsStream("/jogos/" + slug + ".json")) {
            if (arquivo == null) {
                throw new IllegalArgumentException("Jogo não encontrado: " + slug);
            }
            return JSON.readValue(arquivo, Jogo.class);
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível ler o jogo " + slug, e);
        }
    }
}
