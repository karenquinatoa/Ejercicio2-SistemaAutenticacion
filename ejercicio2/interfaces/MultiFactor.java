package ejercicio2.interfaces;

import ejercicio2.excepciones.CuentaBloqueadaException;

public interface MultiFactor {
    String generarCodigoVerificacion();
    boolean verificarCodigo(String codigo) throws CuentaBloqueadaException;
    int intentosRestantes();
}
