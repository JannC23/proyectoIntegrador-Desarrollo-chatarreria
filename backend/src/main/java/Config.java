import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Lee la configuración. Para cada valor:
 * 1. busca la variable de entorno (así se configura en Docker y en GitHub Actions);
 * 2. si no existe, la busca en el archivo .env (secretos locales, NO se sube a Git);
 * 3. si tampoco está, usa el valor por defecto.
 */
final class Config {

    private final Map<String, String> archivoEnv = new HashMap<>();

    Config(Path archivo) throws IOException {
        if (!Files.exists(archivo)) {
            return;
        }
        for (String linea : Files.readAllLines(archivo)) {
            linea = linea.trim();
            if (linea.isEmpty() || linea.startsWith("#") || !linea.contains("=")) {
                continue; // líneas vacías y comentarios
            }
            int igual = linea.indexOf('=');
            archivoEnv.put(linea.substring(0, igual).trim(), linea.substring(igual + 1).trim());
        }
    }

    String get(String nombre, String porDefecto) {
        String valor = System.getenv(nombre);
        if (valor != null) {
            return valor;
        }
        return archivoEnv.getOrDefault(nombre, porDefecto);
    }
}
