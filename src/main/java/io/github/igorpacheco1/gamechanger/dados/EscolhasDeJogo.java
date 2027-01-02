package io.github.igorpacheco1.gamechanger.dados;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Optional;

/** Guarda no SQLite o jogo que cada pessoa escolheu, para não se perder quando o bot reinicia. */
public final class EscolhasDeJogo implements AutoCloseable {

    private final Connection banco;

    /** @param arquivo caminho do banco, ou ":memory:" para um banco temporário */
    public EscolhasDeJogo(String arquivo) {
        try {
            banco = DriverManager.getConnection("jdbc:sqlite:" + arquivo);
            try (var comando = banco.createStatement()) {
                comando.executeUpdate(schema());
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Não foi possível abrir o banco " + arquivo, e);
        }
    }

    /** Slug do jogo escolhido, ou vazio se a pessoa ainda não escolheu. */
    public synchronized Optional<String> de(String usuario) {
        try (var consulta = banco.prepareStatement("SELECT jogo_slug FROM escolha_de_jogo WHERE discord_user_id = ?")) {
            consulta.setString(1, usuario);
            try (var linhas = consulta.executeQuery()) {
                return linhas.next() ? Optional.of(linhas.getString(1)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Não foi possível ler o jogo escolhido", e);
        }
    }

    public synchronized void escolher(String usuario, String jogo) {
        try (var comando = banco.prepareStatement("""
                INSERT INTO escolha_de_jogo (discord_user_id, jogo_slug) VALUES (?, ?)
                ON CONFLICT (discord_user_id) DO UPDATE SET jogo_slug = excluded.jogo_slug""")) {
            comando.setString(1, usuario);
            comando.setString(2, jogo);
            comando.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Não foi possível salvar o jogo escolhido", e);
        }
    }

    public synchronized void apagar(String usuario) {
        try (var comando = banco.prepareStatement("DELETE FROM escolha_de_jogo WHERE discord_user_id = ?")) {
            comando.setString(1, usuario);
            comando.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Não foi possível apagar o jogo escolhido", e);
        }
    }

    @Override
    public synchronized void close() throws SQLException {
        banco.close();
    }

    private static String schema() {
        try (InputStream arquivo = EscolhasDeJogo.class.getResourceAsStream("/db/schema.sql")) {
            return new String(arquivo.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
