import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/**
 * Guarda la información en archivos de texto dentro de una carpeta (por defecto "data"):
 * usuarios.txt, materiales.txt, cotizaciones.txt y precios.txt.
 * Una línea por registro, con los campos separados por tabulador.
 *
 * Al arrancar se leen los archivos y cada cambio se escribe de inmediato,
 * por eso los datos siguen ahí al cerrar y volver a iniciar el producto.
 * Los métodos son "synchronized" porque la actualización de precios corre en otro hilo.
 */
final class Almacen {

    private final Path carpeta;
    private final List<Usuario> usuarios;
    private final List<Material> materiales;
    private final List<Cotizacion> cotizaciones;
    private final List<Operacion> operaciones;
    private final List<PrecioInternacional> precios;

    Almacen(Path carpeta) {
        this.carpeta = carpeta;
        try {
            Files.createDirectories(carpeta); // la carpeta se crea sola si no existe
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo crear la carpeta de datos " + carpeta, e);
        }
        usuarios = leer("usuarios.txt", Usuario::desdeLinea);
        materiales = leer("materiales.txt", Material::desdeLinea);
        cotizaciones = leer("cotizaciones.txt", Cotizacion::desdeLinea);
        operaciones = leer("operaciones.txt", Operacion::desdeLinea);
        precios = leer("precios.txt", PrecioInternacional::desdeLinea);
    }

    /** Para /health: la carpeta de datos existe y se puede escribir. */
    boolean disponible() {
        return Files.isDirectory(carpeta) && Files.isWritable(carpeta);
    }

    // ---------- Usuarios ----------

    synchronized Usuario agregarUsuario(String nombre, String email, String hash, String sal, String rol) {
        int id = usuarios.stream().mapToInt(Usuario::id).max().orElse(0) + 1;
        Usuario usuario = new Usuario(id, nombre, email, hash, sal, rol);
        usuarios.add(usuario);
        escribir("usuarios.txt", usuarios, Usuario::aLinea);
        return usuario;
    }

    synchronized Optional<Usuario> buscarUsuario(int id) {
        return usuarios.stream().filter(u -> u.id() == id).findFirst();
    }

    synchronized Optional<Usuario> buscarUsuarioPorEmail(String email) {
        return usuarios.stream().filter(u -> u.email().equalsIgnoreCase(email)).findFirst();
    }

    synchronized int contarUsuarios() {
        return usuarios.size();
    }

    synchronized List<Usuario> usuarios() {
        return List.copyOf(usuarios);
    }

    // ---------- Materiales ----------

    synchronized Material agregarMaterial(String nombre, String categoria, String referencia,
                                          int porcentajePago, long precioManualKg, LocalDateTime fecha) {
        Material material = new Material(materiales.size() + 1, nombre, categoria, referencia,
                porcentajePago, precioManualKg, null, fecha);
        materiales.add(material);
        escribir("materiales.txt", materiales, Material::aLinea);
        return material;
    }

    synchronized void actualizarMaterial(Material material) {
        materiales.replaceAll(m -> m.id() == material.id() ? material : m);
        escribir("materiales.txt", materiales, Material::aLinea);
    }

    synchronized Optional<Material> buscarMaterial(int id) {
        return materiales.stream().filter(m -> m.id() == id).findFirst();
    }

    synchronized List<Material> materiales() {
        return List.copyOf(materiales);
    }

    // ---------- Cotizaciones ----------

    synchronized Cotizacion agregarCotizacion(int usuarioId, int materialId, double kilos,
                                              long precioKg, long totalCop, LocalDateTime fecha) {
        Cotizacion cotizacion = new Cotizacion(cotizaciones.size() + 1, usuarioId, materialId,
                kilos, precioKg, totalCop, fecha);
        cotizaciones.add(cotizacion);
        escribir("cotizaciones.txt", cotizaciones, Cotizacion::aLinea);
        return cotizacion;
    }

    synchronized List<Cotizacion> cotizaciones() {
        return List.copyOf(cotizaciones);
    }

    // ---------- Operaciones de compra y venta ----------

    synchronized Operacion agregarOperacion(int usuarioId, String tipo, long totalCop,
                                            List<OperacionDetalle> renglones, LocalDateTime fecha) {
        int id = operaciones.stream().mapToInt(Operacion::id).max().orElse(0) + 1;
        Operacion operacion = new Operacion(id, usuarioId, tipo, fecha, totalCop, List.copyOf(renglones));
        operaciones.add(operacion);
        escribir("operaciones.txt", operaciones, Operacion::aLinea);
        return operacion;
    }

    synchronized List<Operacion> operaciones() {
        return List.copyOf(operaciones);
    }

    // ---------- Precios internacionales (caché de la API externa) ----------

    synchronized void guardarPrecio(PrecioInternacional precio) {
        precios.removeIf(p -> p.referencia().equals(precio.referencia()));
        precios.add(precio);
        escribir("precios.txt", precios, PrecioInternacional::aLinea);
    }

    synchronized Optional<PrecioInternacional> buscarPrecio(String referencia) {
        return precios.stream().filter(p -> p.referencia().equals(referencia)).findFirst();
    }

    synchronized List<PrecioInternacional> precios() {
        return List.copyOf(precios);
    }

    // ---------- Lectura y escritura de archivos ----------

    private <T> List<T> leer(String archivo, Function<String, T> convertir) {
        Path ruta = carpeta.resolve(archivo);
        List<T> lista = new ArrayList<>();
        if (!Files.exists(ruta)) {
            return lista; // primera vez: todavía no hay datos
        }
        try {
            for (String linea : Files.readAllLines(ruta)) {
                if (!linea.isBlank()) {
                    lista.add(convertir.apply(linea));
                }
            }
            return lista;
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer " + ruta, e);
        }
    }

    private <T> void escribir(String archivo, List<T> lista, Function<T, String> aLinea) {
        try {
            Files.write(carpeta.resolve(archivo), lista.stream().map(aLinea).toList());
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo guardar " + archivo, e);
        }
    }
}
