import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ChatarreriaServiceIntegrationTest {

    @TempDir
    Path carpeta;

    @Test
    void usuariosMaterialesYOperacionesPersistenAlReiniciarAlmacen() {
        Almacen almacenInicial = new Almacen(carpeta);
        UsuarioService usuariosInicial = new UsuarioService(almacenInicial);
        usuariosInicial.crearAdminSiNoExiste("admin@chatarreria.local", "admin123");
        Usuario vendedor = usuariosInicial.crearVendedor("Carlos", "carlos@chatarreria.local", "clave123");

        PreciosExternos preciosInicial = new PreciosExternos(almacenInicial, "http://127.0.0.1:1/no-existe", "");
        ChatarreriaService servicioInicial = new ChatarreriaService(almacenInicial, preciosInicial);
        servicioInicial.cargarMaterialesIniciales();

        servicioInicial.editarMaterial(4, 0, 1_000L, 1_400L);
        ChatarreriaService.Estimacion estimacion = servicioInicial.estimar(
                List.of(new ChatarreriaService.RenglonSolicitud(4, 10.0)));
        assertEquals(10_000L, estimacion.totalCop());

        Operacion compra = servicioInicial.crearOperacion(vendedor, "COMPRA",
                List.of(new ChatarreriaService.RenglonSolicitud(4, 10.0)));
        assertEquals(10_000L, compra.totalCop());

        Almacen almacenReiniciado = new Almacen(carpeta);
        UsuarioService usuariosReiniciado = new UsuarioService(almacenReiniciado);
        PreciosExternos preciosReiniciado = new PreciosExternos(almacenReiniciado, "http://127.0.0.1:1/no-existe", "");
        ChatarreriaService servicioReiniciado = new ChatarreriaService(almacenReiniciado, preciosReiniciado);

        UsuarioService.Sesion sesion = usuariosReiniciado.login("carlos@chatarreria.local", "clave123");
        assertEquals("VENDEDOR", sesion.usuario().rol());
        assertEquals(403, assertThrows(ErrorNegocio.class,
                () -> usuariosReiniciado.exigirAdmin("Bearer " + sesion.token())).getStatus());

        List<Operacion> operaciones = servicioReiniciado.listarOperaciones();
        assertEquals(1, operaciones.size());
        assertEquals(10_000L, operaciones.get(0).totalCop());

        ChatarreriaService.ResumenOperaciones resumen = servicioReiniciado.resumenOperaciones();
        assertEquals(1, resumen.totalOperaciones());
        assertEquals(10_000L, resumen.totalComprasCop());
        assertEquals(10.0, resumen.kilosOperados());

        assertFalse(servicioReiniciado.listarMateriales().isEmpty());
        assertEquals(1_000L, servicioReiniciado.listarMateriales().stream()
                .filter(m -> m.material().id() == 4)
                .findFirst()
                .orElseThrow()
                .precioKg());
    }
}
