import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ChatarreriaHttpServerTest {

    @TempDir
    Path carpeta;

    private Almacen almacen;
    private UsuarioService usuarios;
    private ChatarreriaService chatarreria;
    private ChatarreriaHttpServer servidor;
    private HttpClient cliente;
    private String adminToken;
    private String vendedorToken;

    @BeforeEach
    void iniciar() throws Exception {
        almacen = new Almacen(carpeta);
        usuarios = new UsuarioService(almacen);
        usuarios.crearAdminSiNoExiste("admin@chatarreria.local", "admin123");
        usuarios.crearVendedor("Vendedora", "vendedora@chatarreria.local", "vende123");
        PreciosExternos precios = new PreciosExternos(almacen, "http://127.0.0.1:1", "");
        chatarreria = new ChatarreriaService(almacen, precios);
        chatarreria.cargarMaterialesIniciales();
        servidor = new ChatarreriaHttpServer(usuarios, chatarreria, precios, almacen, 0,
                "http://localhost:5500");
        servidor.iniciar();
        cliente = HttpClient.newHttpClient();
        adminToken = iniciarSesion("admin@chatarreria.local", "admin123");
        vendedorToken = iniciarSesion("vendedora@chatarreria.local", "vende123");
    }

    @AfterEach
    void detener() {
        if (servidor != null) servidor.detener();
    }

    @Test
    void cotizacionPublicaCalculaVariosRenglonesSinGuardar() throws Exception {
        HttpResponse<String> respuesta = enviar("POST", "/api/cotizaciones", null,
                formulario("cantidadRenglones", "2",
                        "materialId_0", "1", "kilos_0", "2",
                        "materialId_1", "4", "kilos_1", "1"));

        assertEquals(200, respuesta.statusCode());
        assertTrue(respuesta.body().contains("\"estimacion\":true"));
        assertTrue(respuesta.body().contains("\"totalCop\":50900"));
        assertTrue(respuesta.body().contains("\"renglones\":["));
        assertFalse(Files.exists(carpeta.resolve("cotizaciones.txt")));
    }

    @Test
    void vendedorRegistraOperacionesPeroNoAdministraYAdminCreaVendedores() throws Exception {
        HttpResponse<String> sinSesion = enviar("POST", "/api/operaciones", null,
                formulario("tipo", "COMPRA", "cantidadRenglones", "1",
                        "materialId_0", "4", "kilos_0", "2"));
        assertEquals(401, sinSesion.statusCode());

        HttpResponse<String> compra = enviar("POST", "/api/operaciones", vendedorToken,
                formulario("tipo", "COMPRA", "cantidadRenglones", "2",
                        "materialId_0", "1", "kilos_0", "2",
                        "materialId_1", "4", "kilos_1", "1"));
        assertEquals(201, compra.statusCode());
        assertTrue(compra.body().contains("\"renglones\":["));
        assertTrue(compra.body().contains("\"precioKg\":25000"));
        assertTrue(compra.body().contains("\"tipo\":\"COMPRA\""));
        assertTrue(compra.body().contains("\"material\":\"Cobre\""));
        assertTrue(compra.body().contains("\"totalCop\":50900"));

        assertEquals(403, enviar("GET", "/api/admin/metricas", vendedorToken, null).statusCode());
        assertEquals(403, enviar("GET", "/api/admin/operaciones", vendedorToken, null).statusCode());
        assertEquals(403, enviar("PUT", "/api/materiales/4", vendedorToken,
                formulario("porcentajePago", "0", "precioManualKg", "900")).statusCode());
        assertEquals(200, enviar("GET", "/api/admin/operaciones", adminToken, null).statusCode());
        assertEquals(201, enviar("POST", "/api/operaciones", adminToken,
                formulario("tipo", "COMPRA", "cantidadRenglones", "1",
                        "materialId_0", "4", "kilos_0", "1")).statusCode());

        HttpResponse<String> creado = enviar("POST", "/api/admin/vendedores", adminToken,
                formulario("nombre", "Segundo vendedor", "email", "otro@chatarreria.local",
                        "password", "clave123"));
        assertEquals(201, creado.statusCode());
        assertTrue(creado.body().contains("\"rol\":\"VENDEDOR\""));
        assertEquals(403, enviar("POST", "/api/admin/vendedores", vendedorToken,
                formulario("nombre", "No autorizado", "email", "no@chatarreria.local",
                        "password", "clave123")).statusCode());
        assertEquals(403, enviar("POST", "/api/auth/registro", null,
                formulario("nombre", "Publico", "email", "publico@chatarreria.local",
                        "password", "clave123")).statusCode());
    }

    @Test
    void ventaRequiereTarifaYOperacionSobreviveAlReinicio() throws Exception {
        HttpResponse<String> sinTarifa = enviar("POST", "/api/operaciones", vendedorToken,
                formulario("tipo", "VENTA", "cantidadRenglones", "1",
                        "materialId_0", "4", "kilos_0", "2"));
        assertEquals(400, sinTarifa.statusCode());
        assertTrue(sinTarifa.body().contains("no tiene un precio de venta configurado"));

        HttpResponse<String> actualizar = enviar("PUT", "/api/materiales/4", adminToken,
                formulario("porcentajePago", "0", "precioManualKg", "900", "precioVentaKg", "1200"));
        assertEquals(200, actualizar.statusCode());
        assertTrue(actualizar.body().contains("\"precioVentaKg\":1200"));
        assertTrue(enviar("GET", "/api/materiales", null, null).body()
                .contains("\"precioVentaKg\":1200"));

        HttpResponse<String> venta = enviar("POST", "/api/operaciones", vendedorToken,
                formulario("tipo", "VENTA", "cantidadRenglones", "1",
                        "materialId_0", "4", "kilos_0", "2"));
        assertEquals(201, venta.statusCode());
        assertTrue(venta.body().contains("\"precioKg\":1200"));
        assertTrue(venta.body().contains("\"totalCop\":2400"));
        assertTrue(venta.body().contains("\"fecha\":"));

        Almacen trasReinicio = new Almacen(carpeta);
        assertEquals(1, trasReinicio.operaciones().size());
        Operacion guardada = trasReinicio.operaciones().get(0);
        assertEquals("VENTA", guardada.tipo());
        assertEquals(1200, guardada.renglones().get(0).precioKg());
        assertEquals(2400, guardada.totalCop());
        assertTrue(Files.readString(carpeta.resolve("operaciones.txt")).contains("\t4\t2.0\t1200\t2400"));
    }

    private String iniciarSesion(String email, String password) throws Exception {
        HttpResponse<String> respuesta = enviar("POST", "/api/auth/login", null,
                formulario("email", email, "password", password));
        assertEquals(200, respuesta.statusCode());
        return respuesta.body().replaceAll(".*\"token\":\"([^\"]+)\".*", "$1");
    }

    private HttpResponse<String> enviar(String metodo, String ruta, String token, String cuerpo) throws Exception {
        HttpRequest.Builder solicitud = HttpRequest.newBuilder()
                .uri(URI.create("http://127.0.0.1:" + servidor.puerto() + ruta));
        if (token != null) solicitud.header("Authorization", "Bearer " + token);
        if (cuerpo != null) {
            solicitud.header("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
                    .method(metodo, HttpRequest.BodyPublishers.ofString(cuerpo));
        } else if (metodo.equals("GET")) {
            solicitud.GET();
        } else {
            solicitud.method(metodo, HttpRequest.BodyPublishers.noBody());
        }
        return cliente.send(solicitud.build(), HttpResponse.BodyHandlers.ofString());
    }

    private static String formulario(String... campos) {
        StringBuilder formulario = new StringBuilder();
        for (int i = 0; i < campos.length; i += 2) {
            if (!formulario.isEmpty()) formulario.append('&');
            formulario.append(URLEncoder.encode(campos[i], StandardCharsets.UTF_8))
                    .append('=')
                    .append(URLEncoder.encode(campos[i + 1], StandardCharsets.UTF_8));
        }
        return formulario.toString();
    }
}
