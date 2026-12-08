import java.time.LocalDateTime;

/**
 * Cuánto le pagan a un usuario por X kilos de un material.
 * Relaciona un Usuario (usuarioId) con un Material (materialId).
 * Guarda el precio del momento, porque los precios cambian con el tiempo.
 */
record Cotizacion(int id, int usuarioId, int materialId, double kilos,
                  long precioKg, long totalCop, LocalDateTime fecha) {

    static Cotizacion desdeLinea(String linea) {
        String[] c = linea.split("\t", -1);
        return new Cotizacion(Integer.parseInt(c[0]), Integer.parseInt(c[1]), Integer.parseInt(c[2]),
                Double.parseDouble(c[3]), Long.parseLong(c[4]), Long.parseLong(c[5]), LocalDateTime.parse(c[6]));
    }

    String aLinea() {
        return String.join("\t", String.valueOf(id), String.valueOf(usuarioId), String.valueOf(materialId),
                String.valueOf(kilos), String.valueOf(precioKg), String.valueOf(totalCop), fecha.toString());
    }
}
