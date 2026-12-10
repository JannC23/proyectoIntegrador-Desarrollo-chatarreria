import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Registro, inicio de sesión y permisos (R4: solo el administrador edita). */
final class UsuarioService {

    private static final Logger log = Logger.getLogger(UsuarioService.class.getName());
    private static final String FORMATO_EMAIL = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$";

    private final Almacen almacen;
    /** Sesiones abiertas: token → id del usuario. Están en memoria: al reiniciar hay que volver a iniciar sesión. */
    private final Map<String, Integer> sesiones = new ConcurrentHashMap<>();

    record Sesion(String token, Usuario usuario) {
    }

    UsuarioService(Almacen almacen) {
        this.almacen = almacen;
    }

    Usuario crearVendedor(String nombre, String email, String password) {
        return crearUsuario(nombre, email, password, "VENDEDOR");
    }

    private Usuario crearUsuario(String nombre, String email, String password, String rol) {
        nombre = limpiar(nombre);
        email = limpiar(email).toLowerCase();
        if (nombre.isEmpty()) {
            throw ErrorNegocio.datoInvalido("El nombre es obligatorio");
        }
        if (!email.matches(FORMATO_EMAIL)) {
            throw ErrorNegocio.datoInvalido("El correo no tiene un formato válido");
        }
        if (password == null || password.length() < 6) {
            throw ErrorNegocio.datoInvalido("La contraseña debe tener mínimo 6 caracteres");
        }
        if (almacen.buscarUsuarioPorEmail(email).isPresent()) {
            throw ErrorNegocio.repetido("Ya existe una cuenta con ese correo");
        }
        String sal = nuevaSal();
        Usuario usuario = almacen.agregarUsuario(nombre, email, cifrar(password, sal), sal, rol);
        log.info("Usuario creado con id=" + usuario.id() + " y rol " + rol); // sin correo ni contraseña
        return usuario;
    }

    /** Crea el administrador al arrancar, con los datos de ADMIN_EMAIL y ADMIN_PASSWORD. */
    void crearAdminSiNoExiste(String email, String password) {
        if (password == null || password.isBlank()) {
            log.warning("No se creó el administrador: falta la variable ADMIN_PASSWORD");
            return;
        }
        if (almacen.buscarUsuarioPorEmail(email).isPresent()) {
            return;
        }
        String sal = nuevaSal();
        almacen.agregarUsuario("Administrador", email.toLowerCase(), cifrar(password, sal), sal, "ADMIN");
        log.info("Usuario administrador creado");
    }

    Sesion login(String email, String password) {
        Optional<Usuario> usuario = almacen.buscarUsuarioPorEmail(limpiar(email));
        if (usuario.isEmpty() || password == null || !coincide(password, usuario.get())) {
            log.warning("Intento de inicio de sesión fallido");
            throw ErrorNegocio.noAutenticado("Correo o contraseña incorrectos");
        }
        if (!usuario.get().esPersonal()) {
            throw ErrorNegocio.sinPermiso("El acceso al negocio es exclusivo del personal");
        }
        String token = UUID.randomUUID().toString();
        sesiones.put(token, usuario.get().id());
        log.info("Inicio de sesión del usuario id=" + usuario.get().id());
        return new Sesion(token, usuario.get());
    }

    /** Busca al usuario a partir del encabezado "Authorization: Bearer <token>". */
    Usuario usuarioDesdeToken(String encabezado) {
        if (encabezado == null || !encabezado.startsWith("Bearer ")) {
            throw ErrorNegocio.noAutenticado("Debes iniciar sesión");
        }
        Integer id = sesiones.get(encabezado.substring("Bearer ".length()).trim());
        if (id == null) {
            throw ErrorNegocio.noAutenticado("Tu sesión no es válida, inicia sesión de nuevo");
        }
        return almacen.buscarUsuario(id)
                .orElseThrow(() -> ErrorNegocio.noAutenticado("Tu sesión no es válida, inicia sesión de nuevo"));
    }

    /** R4: solo un ADMIN puede pasar. */
    Usuario exigirAdmin(String encabezado) {
        Usuario usuario = usuarioDesdeToken(encabezado);
        if (!usuario.esAdmin()) {
            throw ErrorNegocio.sinPermiso("Solo el administrador puede hacer esto");
        }
        return usuario;
    }

    Usuario exigirPersonal(String encabezado) {
        Usuario usuario = usuarioDesdeToken(encabezado);
        if (!usuario.esPersonal()) {
            throw ErrorNegocio.sinPermiso("Solo el personal puede hacer esto");
        }
        return usuario;
    }

    java.util.List<Usuario> listarVendedores() {
        return almacen.usuarios().stream().filter(u -> "VENDEDOR".equals(u.rol())).toList();
    }

    // ---------- Cifrado de contraseñas (PBKDF2, viene incluido en Java) ----------

    private static String cifrar(String password, String sal) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), Base64.getDecoder().decode(sal), 100_000, 256);
            byte[] hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(hash);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("No se pudo cifrar la contraseña", e);
        }
    }

    private static String nuevaSal() {
        byte[] sal = new byte[16];
        new SecureRandom().nextBytes(sal);
        return Base64.getEncoder().encodeToString(sal);
    }

    private static boolean coincide(String password, Usuario usuario) {
        byte[] calculado = cifrar(password, usuario.sal()).getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(calculado, usuario.hash().getBytes(StandardCharsets.UTF_8));
    }

    /** Quita tabuladores y saltos de línea (romperían el archivo de texto) y espacios de los extremos. */
    private static String limpiar(String texto) {
        return texto == null ? "" : texto.replaceAll("[\\t\\r\\n]", " ").trim();
    }
}
