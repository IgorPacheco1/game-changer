package io.github.igorpacheco1.gamechanger.dados;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import io.github.igorpacheco1.gamechanger.crafting.Jogo;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/** Lê os jogos da pasta {@code resources/jogos}. */
public final class LeitorDeJogos {

    private static final ObjectMapper JSON =
            new ObjectMapper().setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE);

    private LeitorDeJogos() {}

    /** Lê todos os arquivos da pasta, em ordem de nome. Jogo novo só precisa de um arquivo novo. */
    public static List<Jogo> lerTodos() {
        try {
            URI pasta = LeitorDeJogos.class.getResource("/jogos").toURI();
            if (!pasta.getScheme().equals("jar")) {
                return lerPasta(Path.of(pasta));
            }
            try (FileSystem jar = FileSystems.newFileSystem(pasta, Map.of())) {
                return lerPasta(jar.getPath("/jogos"));
            }
        } catch (IOException | URISyntaxException e) {
            throw new IllegalStateException("Não foi possível listar os jogos", e);
        }
    }

    private static List<Jogo> lerPasta(Path pasta) throws IOException {
        try (var arquivos = Files.list(pasta)) {
            return arquivos.map(arquivo -> arquivo.getFileName().toString())
                    .filter(nome -> nome.endsWith(".json"))
                    .map(nome -> ler(nome.substring(0, nome.length() - ".json".length())))
                    .sorted(Comparator.comparing(Jogo::nome))
                    .toList();
        }
    }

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
