import java.util.List;
import java.util.StringJoiner;

/** Ayuda mínima para escribir respuestas JSON sin librerías externas. */
final class Json {

    private Json() {
    }

    /** Texto que ya es JSON (por ejemplo una lista) y se pega tal cual. */
    record Crudo(String json) {
    }

    /** Crea un objeto JSON a partir de: clave, valor, clave, valor... */
    static String objeto(Object... clavesYValores) {
        StringJoiner campos = new StringJoiner(",", "{", "}");
        for (int i = 0; i < clavesYValores.length; i += 2) {
            campos.add(texto((String) clavesYValores[i]) + ":" + valor(clavesYValores[i + 1]));
        }
        return campos.toString();
    }

    /** Crea una lista JSON a partir de objetos que ya son JSON. */
    static String lista(List<String> objetos) {
        return "[" + String.join(",", objetos) + "]";
    }

    private static String valor(Object v) {
        if (v == null) {
            return "null";
        }
        if (v instanceof Number || v instanceof Boolean) {
            return v.toString();
        }
        if (v instanceof Crudo crudo) {
            return crudo.json();
        }
        return texto(v.toString()); // textos y fechas
    }

    /** Pone el texto entre comillas y escapa los caracteres especiales. */
    static String texto(String s) {
        StringBuilder sb = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        return sb.append('"').toString();
    }
}
