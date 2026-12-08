/**
 * Error esperado: dato inválido, sin permiso, no existe...
 * Lleva el código HTTP y un mensaje claro para mostrarle al usuario.
 */
class ErrorNegocio extends RuntimeException {

    private final int status;

    private ErrorNegocio(int status, String mensaje) {
        super(mensaje);
        this.status = status;
    }

    int getStatus() {
        return status;
    }

    static ErrorNegocio datoInvalido(String mensaje) { return new ErrorNegocio(400, mensaje); }
    static ErrorNegocio noAutenticado(String mensaje) { return new ErrorNegocio(401, mensaje); }
    static ErrorNegocio sinPermiso(String mensaje) { return new ErrorNegocio(403, mensaje); }
    static ErrorNegocio noEncontrado(String mensaje) { return new ErrorNegocio(404, mensaje); }
    static ErrorNegocio repetido(String mensaje) { return new ErrorNegocio(409, mensaje); }
}
