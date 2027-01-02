package io.github.igorpacheco1.gamechanger.dados;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/** Lê e lista os arquivos de {@code src/main/resources}. */
public final class Recursos {

    private static final ObjectMapper JSON =
            new ObjectMapper().setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE);

    private Recursos() {}

    /** Nomes dos arquivos da pasta, sem a extensão e em ordem. Vazio se a pasta não existir. */
    public static List<String> listar(String pasta, String extensao) {
        URL url = Recursos.class.getResource(pasta);
        if (url == null) {
            return List.of();
        }
        try {
            URI uri = url.toURI();
            if (!uri.getScheme().equals("jar")) {
                return nomes(Path.of(uri), extensao);
            }
            try (FileSystem jar = FileSystems.newFileSystem(uri, Map.of())) {
                return nomes(jar.getPath(pasta), extensao);
            }
        } catch (IOException | URISyntaxException e) {
            throw new IllegalStateException("Não foi possível listar " + pasta, e);
        }
    }

    private static List<String> nomes(Path pasta, String extensao) throws IOException {
        try (var arquivos = Files.list(pasta)) {
            return arquivos.map(arquivo -> arquivo.getFileName().toString())
                    .filter(nome -> nome.endsWith(extensao))
                    .map(nome -> nome.substring(0, nome.length() - extensao.length()))
                    .sorted()
                    .toList();
        }
    }

    /** Falha se o arquivo não existir ou tiver um campo desconhecido. */
    public static <T> T lerJson(String caminho, Class<T> tipo) {
        try (InputStream arquivo = Recursos.class.getResourceAsStream(caminho)) {
            if (arquivo == null) {
                throw new IllegalArgumentException("Arquivo não encontrado: " + caminho);
            }
            return JSON.readValue(arquivo, tipo);
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível ler " + caminho, e);
        }
    }
}
