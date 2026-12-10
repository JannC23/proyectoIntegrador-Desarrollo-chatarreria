/**
 * Reglas de negocio y cálculos. No depende de nada más, así que se prueba fácil
 * (igual que el calculador de la clase 5).
 * La regla R4 "solo el administrador edita" está en UsuarioService.exigirAdmin.
 */
final class ReglasNegocio {

    static final long PRECIO_MIN = 1;
    static final long PRECIO_MAX = 100_000;
    static final double KILOS_MIN = 0.1;
    static final double KILOS_MAX = 1000;
    static final int PORCENTAJE_MIN = 10;
    static final int PORCENTAJE_MAX = 90;
    static final long PRECIO_VENTA_MIN = 1;
    static final long PRECIO_VENTA_MAX = 100_000;

    private ReglasNegocio() {
    }

    /** R1: el precio manual por kg debe estar entre 1 y 100.000 COP. */
    static void validarPrecioManual(Long precioKg) {
        if (precioKg == null || precioKg < PRECIO_MIN || precioKg > PRECIO_MAX) {
            throw ErrorNegocio.datoInvalido("El precio por kg debe estar entre 1 y 100000 COP");
        }
    }

    /** R2: los kilos de una cotización deben estar entre 0,1 y 1000. */
    static void validarKilos(Double kilos) {
        // Se escribe así para que también rechace valores raros como NaN
        if (kilos == null || !(kilos >= KILOS_MIN && kilos <= KILOS_MAX)) {
            throw ErrorNegocio.datoInvalido("Los kilos deben estar entre 0,1 y 1000");
        }
    }

    /** R3: el porcentaje de pago debe estar entre 10 % y 90 %. */
    static void validarPorcentaje(Integer porcentaje) {
        if (porcentaje == null || porcentaje < PORCENTAJE_MIN || porcentaje > PORCENTAJE_MAX) {
            throw ErrorNegocio.datoInvalido("El porcentaje de pago debe estar entre 10 y 90");
        }
    }

    static void validarPrecioVenta(Long precioKg) {
        if (precioKg == null || precioKg < PRECIO_VENTA_MIN || precioKg > PRECIO_VENTA_MAX) {
            throw ErrorNegocio.datoInvalido("El precio de venta por kg debe estar entre 1 y 100000 COP");
        }
    }

    /** Precio que paga la chatarrería = precio internacional × porcentaje (redondeado al peso). */
    static long calcularPrecioCompra(long precioInternacionalKg, int porcentajePago) {
        return Math.round(precioInternacionalKg * porcentajePago / 100.0);
    }

    /** Total de una cotización = precio por kg × kilos (redondeado al peso). */
    static long calcularTotal(long precioKg, double kilos) {
        return Math.round(precioKg * kilos);
    }
}
