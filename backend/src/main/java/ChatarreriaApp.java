import java.nio.file.Path;
import java.util.Locale;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

/** Punto de entrada: lee la configuración, arma los componentes y arranca el servidor. */
public class ChatarreriaApp {

    public static void main(String[] args) throws Exception {
        // Logs en una sola línea: fecha hora NIVEL clase - mensaje
        System.setProperty("java.util.logging.SimpleFormatter.format", "%1$tF %1$tT %4$s %3$s - %5$s%6$s%n");
        Locale.setDefault(Locale.ROOT); // niveles del log en inglés: INFO, WARNING, SEVERE
        Logger log = Logger.getLogger(ChatarreriaApp.class.getName());

        Config config = new Config(Path.of(".env"));
        int puerto = Integer.parseInt(config.get("PORT", "8080"));

        Almacen almacen = new Almacen(Path.of(config.get("DATA_DIR", "data")));
        PreciosExternos preciosExternos = new PreciosExternos(almacen,
                config.get("METALS_API_URL", "https://api.api-ninjas.com/v1/metalsprice"),
                config.get("METALS_API_KEY", ""));
        UsuarioService usuarios = new UsuarioService(almacen);
        ChatarreriaService chatarreria = new ChatarreriaService(almacen, preciosExternos);

        usuarios.crearAdminSiNoExiste(config.get("ADMIN_EMAIL", "admin@chatarreria.local"),
                config.get("ADMIN_PASSWORD", ""));
        chatarreria.cargarMaterialesIniciales();

        // Consulta la API externa al arrancar y luego cada 6 horas
        Executors.newSingleThreadScheduledExecutor()
                .scheduleAtFixedRate(preciosExternos::actualizarPrecios, 0, 6, TimeUnit.HOURS);

        ChatarreriaHttpServer servidor = new ChatarreriaHttpServer(usuarios, chatarreria, preciosExternos,
                almacen, puerto, config.get("FRONTEND_ORIGIN", "http://127.0.0.1:5500,http://localhost:5500"));
        servidor.iniciar();
        log.info("Chatarrería escuchando en http://localhost:" + servidor.puerto());
    }
}
