import java.time.LocalDateTime;

/**
 * Último precio internacional que trajo la API externa (caché).
 * fuente = "API" si la última consulta funcionó, "CACHE" si falló y se usa el último valor guardado.
 */
record PrecioInternacional(String referencia, long precioKgCop, LocalDateTime actualizado, String fuente) {

    static PrecioInternacional desdeLinea(String linea) {
        String[] c = linea.split("\t", -1);
        return new PrecioInternacional(c[0], Long.parseLong(c[1]), LocalDateTime.parse(c[2]), c[3]);
    }

    String aLinea() {
        return String.join("\t", referencia, String.valueOf(precioKgCop), actualizado.toString(), fuente);
    }
}
