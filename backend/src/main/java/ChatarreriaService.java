import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.ArrayList;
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

    record RenglonSolicitud(Integer materialId, Double kilos) {
    }

    record CotizacionEstimada(MaterialConPrecio material, double kilos, long totalCop) {
    }

    record Estimacion(List<CotizacionEstimada> renglones, long totalCop) {
    }

    record ResumenOperaciones(int totalOperaciones, long totalComprasCop, long totalVentasCop,
                              double kilosOperados) {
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
    MaterialConPrecio editarMaterial(Integer id, Integer porcentajePago, Long precioManualKg, Long precioVentaKg) {
        Material material = buscarMaterial(id);
        ReglasNegocio.validarPrecioManual(precioManualKg); // R1
        int porcentaje = 0;
        if (material.tieneReferencia()) {
            ReglasNegocio.validarPorcentaje(porcentajePago); // R3
            porcentaje = porcentajePago;
        }
        if (precioVentaKg != null) {
            ReglasNegocio.validarPrecioVenta(precioVentaKg);
        }
        Material editado = new Material(material.id(), material.nombre(), material.categoria(),
                material.referencia(), porcentaje, precioManualKg,
                precioVentaKg == null ? material.precioVentaKg() : precioVentaKg, ahora());
        almacen.actualizarMaterial(editado);
        log.info("Material editado: " + editado.nombre() + " (id=" + editado.id() + ")");
        return conPrecio(editado);
    }

    Estimacion estimar(List<RenglonSolicitud> solicitud) {
        if (solicitud == null || solicitud.isEmpty()) {
            throw ErrorNegocio.datoInvalido("Agrega al menos un material a la cotización");
        }
        List<CotizacionEstimada> renglones = new ArrayList<>();
        long total = 0;
        for (RenglonSolicitud renglon : solicitud) {
            ReglasNegocio.validarKilos(renglon.kilos()); // R2: aplica a cada material
            MaterialConPrecio precio = conPrecio(buscarMaterial(renglon.materialId()));
            long totalRenglon = ReglasNegocio.calcularTotal(precio.precioKg(), renglon.kilos());
            renglones.add(new CotizacionEstimada(precio, renglon.kilos(), totalRenglon));
            total = Math.addExact(total, totalRenglon);
        }
        return new Estimacion(List.copyOf(renglones), total);
    }

    Operacion crearOperacion(Usuario usuario, String tipo, List<RenglonSolicitud> solicitud) {
        if (usuario == null || !usuario.esPersonal()) {
            throw ErrorNegocio.sinPermiso("Solo el personal puede registrar operaciones");
        }
        if (!"COMPRA".equals(tipo) && !"VENTA".equals(tipo)) {
            throw ErrorNegocio.datoInvalido("El tipo debe ser COMPRA o VENTA");
        }
        if (solicitud == null || solicitud.isEmpty()) {
            throw ErrorNegocio.datoInvalido("Agrega al menos un material a la operación");
        }
        List<OperacionDetalle> detalles = new ArrayList<>();
        long total = 0;
        for (RenglonSolicitud renglon : solicitud) {
            ReglasNegocio.validarKilos(renglon.kilos());
            Material material = buscarMaterial(renglon.materialId());
            long precioKg;
            if ("COMPRA".equals(tipo)) {
                precioKg = conPrecio(material).precioKg();
            } else {
                if (material.precioVentaKg() == null) {
                    throw ErrorNegocio.datoInvalido("El material " + material.nombre()
                            + " no tiene un precio de venta configurado");
                }
                precioKg = material.precioVentaKg();
            }
            long totalRenglon = ReglasNegocio.calcularTotal(precioKg, renglon.kilos());
            detalles.add(new OperacionDetalle(material.id(), renglon.kilos(), precioKg, totalRenglon));
            total = Math.addExact(total, totalRenglon);
        }
        Operacion operacion = almacen.agregarOperacion(usuario.id(), tipo, total, detalles, ahora());
        log.info("Operación id=" + operacion.id() + " tipo=" + tipo + " total=" + total + " COP");
        return operacion;
    }

    List<Operacion> listarOperaciones() {
        return almacen.operaciones().stream()
                .sorted(Comparator.comparingInt(Operacion::id).reversed())
                .toList();
    }

    ResumenOperaciones resumenOperaciones() {
        long compras = 0;
        long ventas = 0;
        double kilos = 0;
        for (Operacion operacion : almacen.operaciones()) {
            if ("COMPRA".equals(operacion.tipo())) compras += operacion.totalCop();
            if ("VENTA".equals(operacion.tipo())) ventas += operacion.totalCop();
            for (OperacionDetalle renglon : operacion.renglones()) kilos += renglon.kilos();
        }
        return new ResumenOperaciones(almacen.operaciones().size(), compras, ventas, redondear(kilos));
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
