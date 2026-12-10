import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class ReglasNegocioTest {

    @Test
    void r1PrecioManualValidoLimitesYRechazados() {
        assertDoesNotThrow(() -> ReglasNegocio.validarPrecioManual(4_500L));
        assertDoesNotThrow(() -> ReglasNegocio.validarPrecioManual(1L));
        assertDoesNotThrow(() -> ReglasNegocio.validarPrecioManual(100_000L));

        assertEquals(400, assertThrows(ErrorNegocio.class, () -> ReglasNegocio.validarPrecioManual(0L)).getStatus());
        assertEquals(400, assertThrows(ErrorNegocio.class, () -> ReglasNegocio.validarPrecioManual(-10L)).getStatus());
        assertEquals(400, assertThrows(ErrorNegocio.class, () -> ReglasNegocio.validarPrecioManual(100_001L)).getStatus());
        assertEquals(400, assertThrows(ErrorNegocio.class, () -> ReglasNegocio.validarPrecioManual(150_000L)).getStatus());
        assertEquals(400, assertThrows(ErrorNegocio.class, () -> ReglasNegocio.validarPrecioManual(null)).getStatus());
    }

    @Test
    void r2KilosValidoLimitesYRechazados() {
        assertDoesNotThrow(() -> ReglasNegocio.validarKilos(25.0));
        assertDoesNotThrow(() -> ReglasNegocio.validarKilos(0.1));
        assertDoesNotThrow(() -> ReglasNegocio.validarKilos(1000.0));

        assertEquals(400, assertThrows(ErrorNegocio.class, () -> ReglasNegocio.validarKilos(0.0)).getStatus());
        assertEquals(400, assertThrows(ErrorNegocio.class, () -> ReglasNegocio.validarKilos(-5.0)).getStatus());
        assertEquals(400, assertThrows(ErrorNegocio.class, () -> ReglasNegocio.validarKilos(0.09)).getStatus());
        assertEquals(400, assertThrows(ErrorNegocio.class, () -> ReglasNegocio.validarKilos(1000.1)).getStatus());
        assertEquals(400, assertThrows(ErrorNegocio.class, () -> ReglasNegocio.validarKilos(1500.0)).getStatus());
        assertEquals(400, assertThrows(ErrorNegocio.class, () -> ReglasNegocio.validarKilos(Double.NaN)).getStatus());
        assertEquals(400, assertThrows(ErrorNegocio.class, () -> ReglasNegocio.validarKilos(null)).getStatus());
    }

    @Test
    void r3PorcentajePagoValidoLimitesYRechazados() {
        assertDoesNotThrow(() -> ReglasNegocio.validarPorcentaje(60));
        assertDoesNotThrow(() -> ReglasNegocio.validarPorcentaje(10));
        assertDoesNotThrow(() -> ReglasNegocio.validarPorcentaje(90));

        assertEquals(400, assertThrows(ErrorNegocio.class, () -> ReglasNegocio.validarPorcentaje(5)).getStatus());
        assertEquals(400, assertThrows(ErrorNegocio.class, () -> ReglasNegocio.validarPorcentaje(9)).getStatus());
        assertEquals(400, assertThrows(ErrorNegocio.class, () -> ReglasNegocio.validarPorcentaje(91)).getStatus());
        assertEquals(400, assertThrows(ErrorNegocio.class, () -> ReglasNegocio.validarPorcentaje(95)).getStatus());
        assertEquals(400, assertThrows(ErrorNegocio.class, () -> ReglasNegocio.validarPorcentaje(null)).getStatus());
    }

    @Test
    void precioVentaValidoLimitesYRechazados() {
        assertDoesNotThrow(() -> ReglasNegocio.validarPrecioVenta(1_200L));
        assertDoesNotThrow(() -> ReglasNegocio.validarPrecioVenta(1L));
        assertDoesNotThrow(() -> ReglasNegocio.validarPrecioVenta(100_000L));

        assertEquals(400, assertThrows(ErrorNegocio.class, () -> ReglasNegocio.validarPrecioVenta(0L)).getStatus());
        assertEquals(400, assertThrows(ErrorNegocio.class, () -> ReglasNegocio.validarPrecioVenta(100_001L)).getStatus());
        assertEquals(400, assertThrows(ErrorNegocio.class, () -> ReglasNegocio.validarPrecioVenta(null)).getStatus());
    }

    @Test
    void calculaPrecioCompraYTotalRedondeadosAlPeso() {
        assertEquals(25_628L, ReglasNegocio.calcularPrecioCompra(42_713L, 60));
        assertEquals(640_700L, ReglasNegocio.calcularTotal(25_628L, 25.0));
        assertEquals(1_350L, ReglasNegocio.calcularTotal(900L, 1.5));
    }
}
