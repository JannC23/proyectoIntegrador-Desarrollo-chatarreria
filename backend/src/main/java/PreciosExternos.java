import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Única API externa del proyecto: API Ninjas, precio internacional de metales.
 * Pide el precio en COP por kg y lo guarda en el Almacen (caché).
 * Si la API falla, la app NO se cae: se sigue usando el último precio guardado.
 */
final class PreciosExternos {

    private static final Logger log = Logger.getLogger(PreciosExternos.class.getName());

    /** Metales con precio internacional. */
    static final List<String> REFERENCIAS = List.of("COBRE", "ALUMINIO");

    private final Almacen almacen;
    private final String url;
    private final String apiKey;
    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    PreciosExternos(Almacen almacen, String url, String apiKey) {
        this.almacen = almacen;
        this.url = url;
        this.apiKey = apiKey;
    }

    /** Consulta todos los metales. ChatarreriaApp lo ejecuta al arrancar y cada 6 horas. */
    void actualizarPrecios() {
        for (String referencia : REFERENCIAS) {
            actualizar(referencia);
        }
    }

    private void actualizar(String referencia) {
        Exception ultimoError = null;
        // Se intenta 2 veces, porque a veces la primera conexión a internet falla
        for (int intento = 1; intento <= 2; intento++) {
            try {
                guardar(referencia, consultar(referencia));
                return;
            } catch (Exception e) {
                if (e instanceof InterruptedException) {
                    Thread.currentThread().interrupt();
                    break;
                }
                ultimoError = e;
            }
        }
        // Escenario de fallo: se avisa en el log y se marca el precio guardado como CACHE
        log.warning("No se pudo consultar el precio internacional de " + referencia + ": " + ultimoError
                + ". Se usará el último precio guardado o el manual.");
        almacen.buscarPrecio(referencia).ifPresent(p -> almacen.guardarPrecio(
                new PrecioInternacional(p.referencia(), p.precioKgCop(), p.actualizado(), "CACHE")));
    }

    /** Llama a la API externa y devuelve el precio en COP por kg. */
    private long consultar(String referencia) throws Exception {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("no hay METALS_API_KEY configurada");
        }
        HttpRequest peticion = HttpRequest.newBuilder()
                .uri(URI.create(url + "?metal=" + nombreEnApi(referencia) + "&currency=COP&unit=kg"))
                .header("X-Api-Key", apiKey)
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();
        HttpResponse<String> respuesta = http.send(peticion, HttpResponse.BodyHandlers.ofString());
        if (respuesta.statusCode() != 200) {
            throw new IllegalStateException("la API respondió con código " + respuesta.statusCode());
        }
        return leerPrecio(respuesta.body());
    }

    /**
     * Saca el precio de la respuesta JSON de la API, por ejemplo:
     * {"metal": "copper", "price": 42804.88, "unit": "kg", "currency_unit": "COP", ...}
     */
    static long leerPrecio(String json) {
        if (!json.matches("(?s).*\"currency_unit\"\\s*:\\s*\"COP\".*") || !json.matches("(?s).*\"unit\"\\s*:\\s*\"kg\".*")) {
            throw new IllegalStateException("la respuesta no viene en COP por kg");
        }
        Matcher precio = Pattern.compile("\"price\"\\s*:\\s*([0-9.]+)").matcher(json);
        if (!precio.find() || Double.parseDouble(precio.group(1)) <= 0) {
            throw new IllegalStateException("la respuesta no trae un precio válido");
        }
        return Math.round(Double.parseDouble(precio.group(1)));
    }

    private void guardar(String referencia, long precioKgCop) {
        LocalDateTime ahora = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        // La fecha solo cambia si el precio cambió (así el frontend sabe cuándo avisar)
        LocalDateTime fecha = almacen.buscarPrecio(referencia)
                .filter(anterior -> anterior.precioKgCop() == precioKgCop)
                .map(PrecioInternacional::actualizado)
                .orElse(ahora);
        almacen.guardarPrecio(new PrecioInternacional(referencia, precioKgCop, fecha, "API"));
        log.info("Precio internacional de " + referencia + " actualizado: " + precioKgCop + " COP/kg");
    }

    Optional<PrecioInternacional> precioDe(String referencia) {
        return almacen.buscarPrecio(referencia);
    }

    /** Para /health: API (todo bien), CACHE (la API falló) o MANUAL (nunca ha respondido). */
    String estado() {
        List<PrecioInternacional> guardados = almacen.precios();
        if (guardados.size() < REFERENCIAS.size()) {
            return "MANUAL";
        }
        return guardados.stream().anyMatch(p -> p.fuente().equals("CACHE")) ? "CACHE" : "API";
    }

    private static String nombreEnApi(String referencia) {
        return referencia.equals("COBRE") ? "copper" : "aluminum";
    }
}
