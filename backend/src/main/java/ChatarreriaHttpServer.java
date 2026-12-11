import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Servidor HTTP (el que trae Java, como en la clase 5).
 * Recibe la petición, llama al servicio que corresponde y responde en JSON.
 * Los datos de entrada llegan como formulario: nombre=Ana&email=ana@mail.com
 */
public class ChatarreriaHttpServer {

    private static final Logger log = Logger.getLogger(ChatarreriaHttpServer.class.getName());

    private final HttpServer servidor;
    private final UsuarioService usuarios;
    private final ChatarreriaService chatarreria;
    private final PreciosExternos preciosExternos;
    private final Almacen almacen;
    private final List<String> origenesPermitidos;

    private record Respuesta(int status, String json) {
    }

    public ChatarreriaHttpServer(UsuarioService usuarios, ChatarreriaService chatarreria,
                                 PreciosExternos preciosExternos, Almacen almacen,
                                 int puerto, String origenesPermitidos) throws IOException {
        this.usuarios = usuarios;
        this.chatarreria = chatarreria;
        this.preciosExternos = preciosExternos;
        this.almacen = almacen;
        this.origenesPermitidos = List.of(origenesPermitidos.split(","));
        this.servidor = HttpServer.create(new InetSocketAddress(puerto), 0);
        this.servidor.createContext("/", this::atender);
    }

    public void iniciar() {
        servidor.start();
    }

    public void detener() {
        servidor.stop(0);
    }
        //post /api/cotizaciones
    public int puerto() {
        return servidor.getAddress().getPort();
    }

    private void atender(HttpExchange intercambio) throws IOException {
        String metodo = intercambio.getRequestMethod();
        String ruta = intercambio.getRequestURI().getPath();
        try {
            permitirFrontend(intercambio);
            if (metodo.equals("OPTIONS")) { // el navegador pregunta antes de enviar (CORS)
                intercambio.sendResponseHeaders(204, -1);
                intercambio.close();
                return;
            }
            Map<String, String> datos = leerFormulario(intercambio);
            String token = intercambio.getRequestHeaders().getFirst("Authorization");
            Respuesta respuesta = enrutar(metodo, ruta, datos, token);
            enviar(intercambio, respuesta.status(), respuesta.json());
        } catch (ErrorNegocio e) {
            enviar(intercambio, e.getStatus(), Json.objeto("error", e.getMessage()));
        } catch (Exception e) {
            log.log(Level.SEVERE, "Error inesperado en " + metodo + " " + ruta, e);
            enviar(intercambio, 500, Json.objeto("error", "Ocurrió un error interno, intenta más tarde"));
        }
    }

    /** Decide qué hacer según el método y la ruta. */
    private Respuesta enrutar(String metodo, String ruta, Map<String, String> datos, String token) {
        if (metodo.equals("PUT") && ruta.startsWith("/api/materiales/")) {
            usuarios.exigirAdmin(token); // R4
            Integer id = entero(ruta.substring("/api/materiales/".length()), "El id del material no es válido");
            var editado = chatarreria.editarMaterial(id,
                    entero(datos.get("porcentajePago"), "El porcentaje de pago debe ser un número entero"),
                    enteroLargo(datos.get("precioManualKg"), "El precio manual por kg debe ser un número entero"),
                    enteroLargo(datos.get("precioVentaKg"), "El precio de venta por kg debe ser un número entero"));
            return new Respuesta(200, materialJson(editado));
        }
        return switch (metodo + " " + ruta) {
            case "GET /health" -> salud();
            case "POST /api/auth/registro" -> throw ErrorNegocio.sinPermiso(
                    "El registro público está deshabilitado; solicita una cuenta al administrador");
            case "POST /api/auth/login" -> {
                UsuarioService.Sesion s = usuarios.login(datos.get("email"), datos.get("password"));
                yield new Respuesta(200, Json.objeto("token", s.token(), "nombre", s.usuario().nombre(), "rol", s.usuario().rol()));
            }
            case "GET /api/materiales" -> new Respuesta(200,
                    Json.lista(chatarreria.listarMateriales().stream().map(this::materialJson).toList()));
            case "POST /api/cotizaciones" -> {
                ChatarreriaService.Estimacion estimacion = chatarreria.estimar(renglones(datos));
                yield new Respuesta(200, estimacionJson(estimacion));
            }
            case "GET /api/cotizaciones" -> {
                Usuario u = usuarios.usuarioDesdeToken(token);
                yield new Respuesta(200,
                        Json.lista(chatarreria.listarCotizaciones(u).stream().map(this::cotizacionJson).toList()));
            }
            case "POST /api/operaciones" -> {
                Usuario u = usuarios.exigirPersonal(token);
                Operacion operacion = chatarreria.crearOperacion(u, datos.get("tipo"), renglones(datos));
                yield new Respuesta(201, operacionJson(operacion));
            }
            case "GET /api/admin/vendedores" -> {
                usuarios.exigirAdmin(token);
                yield new Respuesta(200, Json.lista(usuarios.listarVendedores().stream().map(this::usuarioJson).toList()));
            }
            case "POST /api/admin/vendedores" -> {
                usuarios.exigirAdmin(token);
                Usuario vendedor = usuarios.crearVendedor(datos.get("nombre"), datos.get("email"), datos.get("password"));
                yield new Respuesta(201, usuarioJson(vendedor));
            }
            case "GET /api/admin/operaciones" -> {
                usuarios.exigirAdmin(token);
                yield new Respuesta(200, Json.lista(chatarreria.listarOperaciones().stream().map(this::operacionJson).toList()));
            }
            case "GET /api/admin/metricas" -> {
                usuarios.exigirAdmin(token); // R4
                yield new Respuesta(200, metricasJson(chatarreria.metricas()));
            }
            default -> throw ErrorNegocio.noEncontrado("La ruta no existe");
        };
    }

    /** Indicador de salud: la app responde, el almacenamiento funciona y estado de la API externa. */
    private Respuesta salud() {
        boolean almacenamientoOk = almacen.disponible();
        if (!almacenamientoOk) {
            log.severe("La carpeta de datos no está disponible");
        }
        String json = Json.objeto(
                "status", almacenamientoOk ? "UP" : "DOWN",
                "almacenamiento", almacenamientoOk ? "UP" : "DOWN",
                "preciosExternos", preciosExternos.estado());
        return new Respuesta(almacenamientoOk ? 200 : 503, json);
    }

    // ---------- Conversión a JSON ----------

    private String materialJson(ChatarreriaService.MaterialConPrecio mp) {
        Material m = mp.material();
        return Json.objeto(
                "id", m.id(),
                "nombre", m.nombre(),
                "categoria", m.categoria(),
                "referencia", m.tieneReferencia() ? m.referencia() : null,
                "porcentajePago", m.tieneReferencia() ? m.porcentajePago() : null,
                "precioManualKg", m.precioManualKg(),
                "precioVentaKg", m.precioVentaKg(),
                "precioInternacionalKg", mp.precioInternacionalKg(),
                "precioKg", mp.precioKg(),
                "fuentePrecio", mp.fuentePrecio(),
                "actualizado", mp.actualizado());
    }

    private String cotizacionJson(ChatarreriaService.CotizacionDetalle d) {
        Cotizacion c = d.cotizacion();
        return Json.objeto(
                "id", c.id(),
                "usuario", d.usuario(),
                "material", d.material(),
                "kilos", c.kilos(),
                "precioKg", c.precioKg(),
                "totalCop", c.totalCop(),
                "fecha", c.fecha());
    }

    private String metricasJson(ChatarreriaService.Metricas m) {
        List<String> porMaterial = m.kilosPorMaterial().entrySet().stream()
                .map(e -> Json.objeto("material", e.getKey(), "kilos", e.getValue()))
                .toList();
        ChatarreriaService.ResumenOperaciones resumen = chatarreria.resumenOperaciones();
        return Json.objeto(
                "totalUsuarios", m.totalUsuarios(),
                "totalCotizaciones", m.totalCotizaciones(),
                "kilosCotizados", m.kilosCotizados(),
                "kilosPorMaterial", new Json.Crudo(Json.lista(porMaterial)),
                "totalOperaciones", resumen.totalOperaciones(),
                "totalComprasCop", resumen.totalComprasCop(),
                "totalVentasCop", resumen.totalVentasCop(),
                "kilosOperados", resumen.kilosOperados());
    }

    private String estimacionJson(ChatarreriaService.Estimacion estimacion) {
        List<String> renglones = estimacion.renglones().stream().map(r -> Json.objeto(
                "materialId", r.material().material().id(),
                "material", r.material().material().nombre(),
                "kilos", r.kilos(),
                "precioKg", r.material().precioKg(),
                "totalCop", r.totalCop())).toList();
        List<Object> campos = new java.util.ArrayList<>(List.of(
                "estimacion", true, "renglones", new Json.Crudo(Json.lista(renglones)),
                "totalCop", estimacion.totalCop()));
        if (estimacion.renglones().size() == 1) {
            ChatarreriaService.CotizacionEstimada primera = estimacion.renglones().get(0);
            campos.add("material");
            campos.add(primera.material().material().nombre());
            campos.add("kilos");
            campos.add(primera.kilos());
            campos.add("precioKg");
            campos.add(primera.material().precioKg());
        }
        return Json.objeto(campos.toArray());
    }

    private String operacionJson(Operacion operacion) {
        List<String> renglones = operacion.renglones().stream().map(r -> Json.objeto(
                "materialId", r.materialId(),
                "material", almacen.buscarMaterial(r.materialId()).map(Material::nombre).orElse(""),
                "kilos", r.kilos(),
                "precioKg", r.precioKg(),
                "totalCop", r.totalCop())).toList();
        String usuario = almacen.buscarUsuario(operacion.usuarioId()).map(Usuario::nombre).orElse("");
        return Json.objeto(
                "id", operacion.id(),
                "tipo", operacion.tipo(),
                "fecha", operacion.fecha(),
                "registradoPor", usuario,
                "renglones", new Json.Crudo(Json.lista(renglones)),
                "totalCop", operacion.totalCop());
    }

    private String usuarioJson(Usuario usuario) {
        return Json.objeto("id", usuario.id(), "nombre", usuario.nombre(),
                "email", usuario.email(), "rol", usuario.rol());
    }

    private static List<ChatarreriaService.RenglonSolicitud> renglones(Map<String, String> datos) {
        String cantidadValor = datos.get("cantidadRenglones");
        if (cantidadValor == null) {
            return List.of(new ChatarreriaService.RenglonSolicitud(
                    entero(datos.get("materialId"), "Debes elegir un material"),
                    decimal(datos.get("kilos"), "Los kilos deben ser un número")));
        }
        Integer cantidad = entero(cantidadValor, "La cantidad de renglones no es válida");
        if (cantidad == null || cantidad < 1) {
            throw ErrorNegocio.datoInvalido("Agrega al menos un material");
        }
        List<ChatarreriaService.RenglonSolicitud> renglones = new java.util.ArrayList<>();
        for (int i = 0; i < cantidad; i++) {
            renglones.add(new ChatarreriaService.RenglonSolicitud(
                    entero(datos.get("materialId_" + i), "Debes elegir un material para cada renglón"),
                    decimal(datos.get("kilos_" + i), "Los kilos deben ser un número")));
        }
        return List.copyOf(renglones);
    }

    // ---------- Utilidades HTTP ----------

    /** CORS: deja que el frontend (Live Server, otro puerto) llame al backend. */
    private void permitirFrontend(HttpExchange intercambio) {
        String origen = intercambio.getRequestHeaders().getFirst("Origin");
        if (origen != null && origenesPermitidos.contains(origen)) {
            Headers h = intercambio.getResponseHeaders();
            h.set("Access-Control-Allow-Origin", origen);
            h.set("Access-Control-Allow-Methods", "GET, POST, PUT, OPTIONS");
            h.set("Access-Control-Allow-Headers", "Authorization, Content-Type");
        }
    }

    /** Lee un cuerpo tipo formulario (nombre=Ana&kilos=25) y lo convierte en un Map. */
    private static Map<String, String> leerFormulario(HttpExchange intercambio) throws IOException {
        String cuerpo = new String(intercambio.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> datos = new HashMap<>();
        for (String par : cuerpo.split("&")) {
            int igual = par.indexOf('=');
            if (igual > 0) {
                datos.put(URLDecoder.decode(par.substring(0, igual), StandardCharsets.UTF_8),
                        URLDecoder.decode(par.substring(igual + 1), StandardCharsets.UTF_8));
            }
        }
        return datos;
    }

    private static void enviar(HttpExchange intercambio, int status, String json) throws IOException {
        byte[] cuerpo = json.getBytes(StandardCharsets.UTF_8);
        intercambio.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        intercambio.sendResponseHeaders(status, cuerpo.length);
        try (OutputStream salida = intercambio.getResponseBody()) {
            salida.write(cuerpo);
        }
    }

    /** Convierte texto a número; si viene vacío devuelve null (la regla de negocio avisa). */
    private static Integer entero(String valor, String mensajeError) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return Integer.valueOf(valor.trim());
        } catch (NumberFormatException e) {
            throw ErrorNegocio.datoInvalido(mensajeError);
        }
    }

    private static Long enteroLargo(String valor, String mensajeError) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return Long.valueOf(valor.trim());
        } catch (NumberFormatException e) {
            throw ErrorNegocio.datoInvalido(mensajeError);
        }
    }

    /** Acepta punto o coma decimal: "0.5" o "0,5". */
    private static Double decimal(String valor, String mensajeError) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return Double.valueOf(valor.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw ErrorNegocio.datoInvalido(mensajeError);
        }
    }
}
