package ejercicio2.interfaces;

import ejercicio2.excepciones.CuentaBloqueadaException;

public interface Autenticable {
    boolean autenticar(String usuario, String credencial) throws CuentaBloqueadaException;
    void cerrarSesion();
    boolean sesionActiva();
}
