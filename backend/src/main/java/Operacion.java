import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Compra o venta de la chatarrería, persistida junto con sus precios históricos. */
record Operacion(int id, int usuarioId, String tipo, LocalDateTime fecha,
                 long totalCop, List<OperacionDetalle> renglones) {

    static Operacion desdeLinea(String linea) {
        String[] campos = linea.split("\t", -1);
        List<OperacionDetalle> renglones = new ArrayList<>();
        for (int i = 5; i < campos.length; i += 4) {
            renglones.add(new OperacionDetalle(Integer.parseInt(campos[i]),
                    Double.parseDouble(campos[i + 1]), Long.parseLong(campos[i + 2]),
                    Long.parseLong(campos[i + 3])));
        }
        return new Operacion(Integer.parseInt(campos[0]), Integer.parseInt(campos[1]),
                campos[2], LocalDateTime.parse(campos[3]), Long.parseLong(campos[4]), List.copyOf(renglones));
    }

    String aLinea() {
        List<String> campos = new ArrayList<>(List.of(String.valueOf(id), String.valueOf(usuarioId),
                tipo, fecha.toString(), String.valueOf(totalCop)));
        for (OperacionDetalle r : renglones) {
            campos.add(String.valueOf(r.materialId()));
            campos.add(String.valueOf(r.kilos()));
            campos.add(String.valueOf(r.precioKg()));
            campos.add(String.valueOf(r.totalCop()));
        }
        return String.join("\t", campos);
    }
}
