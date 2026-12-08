import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.logging.Logger;

/** El recorrido principal: ver precios, cotizar, consultar cotizaciones y métricas del admin. */
final class ChatarreriaService {

    private static final Logger log = Logger.getLogger(ChatarreriaService.class.getName());

    private final Almacen almacen;
    private final PreciosExternos preciosExternos;

    /** Un material junto con el precio que paga hoy la chatarrería y de dónde salió. */
    record MaterialConPrecio(Material material, Long precioInternacionalKg, long precioKg,
                             String fuentePrecio, LocalDateTime actualizado) {
    }

    /** Una cotización con los nombres del usuario y del material. */
    record CotizacionDetalle(Cotizacion cotizacion, String usuario, String material) {
    }

    record Metricas(int totalUsuarios, int totalCotizaciones, double kilosCotizados,
                    Map<String, Double> kilosPorMaterial) {
    }

    ChatarreriaService(Almacen almacen, PreciosExternos preciosExternos) {
        this.almacen = almacen;
        this.preciosExternos = preciosExternos;
    }

    /** La primera vez que arranca, carga los materiales con precios de referencia. */
    void cargarMaterialesIniciales() {
        if (!almacen.materiales().isEmpty()) {
            return;
        }
        LocalDateTime ahora = ahora();
        almacen.agregarMaterial("Cobre", "No ferroso", "COBRE", 60, 25_000, ahora);
        almacen.agregarMaterial("Bronce", "No ferroso", "COBRE", 40, 18_000, ahora);
        almacen.agregarMaterial("Aluminio", "No ferroso", "ALUMINIO", 45, 4_500, ahora);
        almacen.agregarMaterial("Hierro / chatarra", "Ferroso", "", 0, 900, ahora);
        almacen.agregarMaterial("Cartón", "Papel", "", 0, 500, ahora);
        almacen.agregarMaterial("PET", "Plástico", "", 0, 1_200, ahora);
        log.info("Se cargaron los materiales iniciales");
    }

    List<MaterialConPrecio> listarMateriales() {
        return almacen.materiales().stream().map(this::conPrecio).toList();
    }

    /** Solo el admin (lo revisa el servidor). Cambia el precio manual y, si tiene referencia, el porcentaje. */
    MaterialConPrecio editarMaterial(Integer id, Integer porcentajePago, Long precioManualKg) {
        Material material = buscarMaterial(id);
        ReglasNegocio.validarPrecioManual(precioManualKg); // R1
        int porcentaje = 0;
        if (material.tieneReferencia()) {
            ReglasNegocio.validarPorcentaje(porcentajePago); // R3
            porcentaje = porcentajePago;
        }
        Material editado = new Material(material.id(), material.nombre(), material.categoria(),
                material.referencia(), porcentaje, precioManualKg, ahora());
        almacen.actualizarMaterial(editado);
        log.info("Material editado: " + editado.nombre() + " (id=" + editado.id() + ")");
        return conPrecio(editado);
    }

    CotizacionDetalle cotizar(Usuario usuario, Integer materialId, Double kilos) {
        ReglasNegocio.validarKilos(kilos); // R2
        Material material = buscarMaterial(materialId);
        long precioKg = conPrecio(material).precioKg();
        long total = ReglasNegocio.calcularTotal(precioKg, kilos);
        Cotizacion cotizacion = almacen.agregarCotizacion(usuario.id(), material.id(), kilos, precioKg, total, ahora());
        log.info("Cotización id=" + cotizacion.id() + ": " + kilos + " kg de " + material.nombre() + " = " + total + " COP");
        return detalle(cotizacion);
    }

    /** El admin ve todas las cotizaciones; el cliente solo las suyas. Las más recientes primero. */
    List<CotizacionDetalle> listarCotizaciones(Usuario usuario) {
        return almacen.cotizaciones().stream()
                .filter(c -> usuario.esAdmin() || c.usuarioId() == usuario.id())
                .sorted(Comparator.comparingInt(Cotizacion::id).reversed())
                .map(this::detalle)
                .toList();
    }

    /** Las 3 métricas de éxito: usuarios registrados, cotizaciones y kilos cotizados. */
    Metricas metricas() {
        List<Cotizacion> todas = almacen.cotizaciones();
        double kilosTotales = 0;
        Map<String, Double> kilosPorMaterial = new TreeMap<>();
        for (Cotizacion c : todas) {
            kilosTotales += c.kilos();
            kilosPorMaterial.merge(nombreMaterial(c.materialId()), c.kilos(), Double::sum);
        }
        kilosPorMaterial.replaceAll((material, kilos) -> redondear(kilos));
        return new Metricas(almacen.contarUsuarios(), todas.size(), redondear(kilosTotales), kilosPorMaterial);
    }

    /**
     * Calcula el precio de un material:
     * - con referencia y precio internacional guardado → internacional × porcentaje (fuente API o CACHE);
     * - sin referencia, o si la API nunca ha respondido → precio manual (fuente MANUAL).
     */
    private MaterialConPrecio conPrecio(Material m) {
        Optional<PrecioInternacional> internacional = m.tieneReferencia()
                ? preciosExternos.precioDe(m.referencia())
                : Optional.empty();
        if (internacional.isEmpty()) {
            return new MaterialConPrecio(m, null, m.precioManualKg(), "MANUAL", m.actualizado());
        }
        PrecioInternacional p = internacional.get();
        long precioKg = ReglasNegocio.calcularPrecioCompra(p.precioKgCop(), m.porcentajePago());
        // Se muestra la fecha más reciente: cambio del material o cambio del precio internacional
        LocalDateTime actualizado = p.actualizado().isAfter(m.actualizado()) ? p.actualizado() : m.actualizado();
        return new MaterialConPrecio(m, p.precioKgCop(), precioKg, p.fuente(), actualizado);
    }

    private Material buscarMaterial(Integer id) {
        if (id == null) {
            throw ErrorNegocio.datoInvalido("Debes elegir un material");
        }
        return almacen.buscarMaterial(id)
                .orElseThrow(() -> ErrorNegocio.noEncontrado("No existe el material con id " + id));
    }

    private CotizacionDetalle detalle(Cotizacion c) {
        String usuario = almacen.buscarUsuario(c.usuarioId()).map(Usuario::nombre).orElse("");
        return new CotizacionDetalle(c, usuario, nombreMaterial(c.materialId()));
    }

    private String nombreMaterial(int id) {
        return almacen.buscarMaterial(id).map(Material::nombre).orElse("");
    }

    /** Deja 2 decimales (evita números como 0.30000000000000004). */
    private static double redondear(double valor) {
        return Math.round(valor * 100) / 100.0;
    }

    private static LocalDateTime ahora() {
        return LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
    }
}
