package ascii.assets;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;


public final class AsciiAssets {
    private static final String LEVELS =
        "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz+/";

    public enum Layer { BODY, CLOSED, SHADOW, EYE, TIME }

    private AsciiAssets() {}

    public static int[] load(Layer layer, int cols, int rows) {
        if (cols <= 0 || rows <= 0) throw new IllegalArgumentException("Dimensoes invalidas");
        String path = "data/" + layer.name().toLowerCase(Locale.ROOT) + ".txt";
        InputStream stream = AsciiAssets.class.getResourceAsStream(path);
        if (stream == null) throw new IllegalStateException("Recurso ausente: " + path);
        int[] values = new int[Math.multiplyExact(cols, rows)];
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(stream, StandardCharsets.US_ASCII))) {
            for (int y = 0; y < rows; y++) {
                String line = reader.readLine();
                if (line == null || line.length() != cols)
                    throw new IOException("Dimensao invalida em " + path + ", linha " + (y + 1));
                for (int x = 0; x < cols; x++) {
                    int value = LEVELS.indexOf(line.charAt(x));
                    if (value < 0) throw new IOException("Caractere invalido em " + path);
                    values[y * cols + x] = value;
                }
            }
            if (reader.readLine() != null) throw new IOException("Linhas excedentes em " + path);
        } catch (IOException ex) {
            throw new UncheckedIOException("Falha ao carregar " + path, ex);
        }
        return values;
    }
}
