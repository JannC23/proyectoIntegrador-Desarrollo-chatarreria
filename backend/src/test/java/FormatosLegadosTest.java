import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class FormatosLegadosTest {

    @Test
    void materialYUsuarioAceptanRegistrosAnterioresAlPrecioDeVentaYAlVendedor() {
        Material material = Material.desdeLinea(
                "4\tHierro / chatarra\tFerroso\t\t0\t900\t2026-12-08T16:55:27");
        Usuario cliente = Usuario.desdeLinea(
                "2\tAna\tana@mail.com\thash\tsal\tCLIENTE");

        assertEquals(900, material.precioManualKg());
        assertNull(material.precioVentaKg());
        assertEquals("CLIENTE", cliente.rol());
        assertEquals("4\tHierro / chatarra\tFerroso\t\t0\t900\t2026-12-08T16:55:27\t",
                material.aLinea());
    }
}
