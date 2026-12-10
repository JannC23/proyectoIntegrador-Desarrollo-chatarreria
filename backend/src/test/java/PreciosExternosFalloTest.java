import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sun.net.httpserver.HttpServer;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PreciosExternosFalloTest {

    @TempDir
    Path carpeta;

    @Test
    void sinApiKeyOUrlInvalidaUsaManualYHealthNoSeCae() throws Exception {
        Almacen almacen = new Almacen(carpeta);
        PreciosExternos precios = new PreciosExternos(almacen, "http://127.0.0.1:1/no-existe", "");
        assertDoesNotThrow(precios::actualizarPrecios);

        ChatarreriaService chatarreria = new ChatarreriaService(almacen, precios);
        chatarreria.cargarMaterialesIniciales();
        UsuarioService usuarios = new UsuarioService(almacen);

        ChatarreriaHttpServer servidor = new ChatarreriaHttpServer(usuarios, chatarreria, precios, almacen, 0,
                "http://localhost:5500");
        servidor.iniciar();
        try {
            HttpClient cliente = HttpClient.newHttpClient();
            HttpResponse<String> salud = cliente.send(
                    HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + servidor.puerto() + "/health"))
                            .GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(200, salud.statusCode());
            assertTrue(salud.body().contains("\"status\":\"UP\""));
            assertTrue(salud.body().contains("\"preciosExternos\":\"MANUAL\""));

            HttpResponse<String> materiales = cliente.send(
                    HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + servidor.puerto() + "/api/materiales"))
                            .GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(200, materiales.statusCode());
            assertTrue(materiales.body().contains("\"fuentePrecio\":\"MANUAL\""));
        } finally {
            servidor.detener();
        }
    }

    @Test
    void siApiFallaDespuesDeHaberRespondidoUsaCacheYReflejaEnHealth() throws Exception {
        HttpServer mockApi = HttpServer.create(new InetSocketAddress(0), 0);
        mockApi.createContext("/v1/metalsprice", exchange -> {
            String query = exchange.getRequestURI().getQuery();
            String precio = query != null && query.contains("copper") ? "42713.0" : "10000.0";
            byte[] cuerpo = ("{\"price\":" + precio + ",\"unit\":\"kg\",\"currency_unit\":\"COP\"}")
                    .getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, cuerpo.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(cuerpo);
            }
        });
        mockApi.start();

        Almacen almacen = new Almacen(carpeta);
        String urlMock = "http://127.0.0.1:" + mockApi.getAddress().getPort() + "/v1/metalsprice";
        PreciosExternos preciosConApi = new PreciosExternos(almacen, urlMock, "clave-prueba");
        preciosConApi.actualizarPrecios();
        mockApi.stop(0);

        PreciosExternos preciosConFallo = new PreciosExternos(almacen, "http://127.0.0.1:1/caida", "clave-prueba");
        assertDoesNotThrow(preciosConFallo::actualizarPrecios);

        ChatarreriaService chatarreria = new ChatarreriaService(almacen, preciosConFallo);
        chatarreria.cargarMaterialesIniciales();
        UsuarioService usuarios = new UsuarioService(almacen);

        ChatarreriaHttpServer servidor = new ChatarreriaHttpServer(usuarios, chatarreria, preciosConFallo, almacen, 0,
                "http://localhost:5500");
        servidor.iniciar();
        try {
            HttpClient cliente = HttpClient.newHttpClient();
            HttpResponse<String> salud = cliente.send(
                    HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + servidor.puerto() + "/health"))
                            .GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(200, salud.statusCode());
            assertTrue(salud.body().contains("\"preciosExternos\":\"CACHE\""));

            HttpResponse<String> materiales = cliente.send(
                    HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + servidor.puerto() + "/api/materiales"))
                            .GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(200, materiales.statusCode());
            assertTrue(materiales.body().contains("\"fuentePrecio\":\"CACHE\""));
            assertTrue(materiales.body().contains("\"precioInternacionalKg\":42713"));
        } finally {
            servidor.detener();
        }
    }
}
