import java.time.LocalDateTime;

/**
 * Material que compra la chatarrería.
 * - Con referencia ("COBRE" o "ALUMINIO"): su precio = precio internacional × porcentajePago.
 * - Sin referencia (texto vacío): su precio es precioManualKg.
 * El precio manual también se usa si la API externa nunca ha respondido.
 */
record Material(int id, String nombre, String categoria, String referencia,
                int porcentajePago, long precioManualKg, Long precioVentaKg, LocalDateTime actualizado) {

    boolean tieneReferencia() {
        return !referencia.isEmpty();
    }

    static Material desdeLinea(String linea) {
        String[] c = linea.split("\t", -1);
        Long precioVentaKg = c.length > 7 && !c[7].isBlank() ? Long.parseLong(c[7]) : null;
        return new Material(Integer.parseInt(c[0]), c[1], c[2], c[3],
                Integer.parseInt(c[4]), Long.parseLong(c[5]), precioVentaKg, LocalDateTime.parse(c[6]));
    }

    String aLinea() {
        return String.join("\t", String.valueOf(id), nombre, categoria, referencia,
                String.valueOf(porcentajePago), String.valueOf(precioManualKg), actualizado.toString(),
                precioVentaKg == null ? "" : precioVentaKg.toString());
    }
}
