/**
 * Persona registrada. La contraseña se guarda cifrada (hash + sal), nunca en texto plano.
 * rol es "ADMIN", "VENDEDOR" o un rol legado "CLIENTE".
 */
record Usuario(int id, String nombre, String email, String hash, String sal, String rol) {

    boolean esAdmin() {
        return "ADMIN".equals(rol);
    }

    boolean esPersonal() {
        return esAdmin() || "VENDEDOR".equals(rol);
    }

    /** Convierte una línea del archivo usuarios.txt en un Usuario. */
    static Usuario desdeLinea(String linea) {
        String[] c = linea.split("\t", -1);
        return new Usuario(Integer.parseInt(c[0]), c[1], c[2], c[3], c[4], c[5]);
    }

    /** Convierte el Usuario en una línea para guardar en usuarios.txt. */
    String aLinea() {
        return String.join("\t", String.valueOf(id), nombre, email, hash, sal, rol);
    }
}
