package ejercicio2;

import ejercicio2.excepciones.CuentaBloqueadaException;
import ejercicio2.interfaces.Auditable;
import ejercicio2.interfaces.Autenticable;
import ejercicio2.interfaces.MultiFactor;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class AutenticacionOTP implements Autenticable, MultiFactor, Auditable {
    private static final int MAX_INTENTOS = 3;
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private String usuario;
    private String password;
    private String codigoOTP;
    private int intentosRestantes;
    private int intentosFallidos;
    private boolean credencialesValidadas;
    private boolean sesionActiva;
    private final List<String> historial;
    private final Random random;

    public AutenticacionOTP(String usuario, String password) {
        setUsuario(usuario);
        setPassword(password);
        this.codigoOTP = null;
        this.intentosRestantes = MAX_INTENTOS;
        this.intentosFallidos = 0;
        this.credencialesValidadas = false;
        this.sesionActiva = false;
        this.historial = new ArrayList<>();
        this.random = new Random();
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        if (usuario == null || usuario.trim().isEmpty()) {
            throw new IllegalArgumentException("El usuario no puede estar vacío");
        }
        this.usuario = usuario;
    }

    public void setPassword(String password) {
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 8 caracteres");
        }
        this.password = password;
    }

    @Override
    public boolean autenticar(String usuario, String credencial) throws CuentaBloqueadaException {
        if (intentosFallidos >= MAX_INTENTOS) {
            throw new CuentaBloqueadaException(
                    "CUENTA BLOQUEADA (" + this.usuario + ") - Contacte al administrador");
        }
        boolean exitoso = this.usuario.equals(usuario) && this.password.equals(credencial);
        if (exitoso) {
            intentosFallidos = 0;
            credencialesValidadas = true;
        } else {
            intentosFallidos++;
            credencialesValidadas = false;
        }
        return exitoso;
    }

    @Override
    public String generarCodigoVerificacion() {
        if (!credencialesValidadas) {
            throw new IllegalStateException(
                    "Debe validar usuario y contraseña antes de generar el código OTP");
        }
        int numero = random.nextInt(1_000_000);
        this.codigoOTP = String.format("%06d", numero);
        this.intentosRestantes = MAX_INTENTOS;
        return this.codigoOTP;
    }

    @Override
    public boolean verificarCodigo(String codigo) throws CuentaBloqueadaException {
        if (codigoOTP == null) {
            throw new IllegalStateException("No se ha generado ningún código OTP");
        }
        if (codigo == null || !codigo.matches("\\d{6}")) {
            throw new IllegalArgumentException("El código debe tener 6 dígitos: " + codigo);
        }
        if (intentosRestantes <= 0) {
            throw new CuentaBloqueadaException("Sin intentos OTP - Cuenta bloqueada");
        }
        intentosRestantes--;
        boolean exitoso = this.codigoOTP.equals(codigo);
        if (exitoso) {
            sesionActiva = true;
        }
        registrarIntento(this.usuario, exitoso);
        return exitoso;
    }

    @Override
    public int intentosRestantes() {
        return intentosRestantes;
    }

    @Override
    public void cerrarSesion() {
        if (!sesionActiva) {
            throw new IllegalStateException("No existe una sesión activa para cerrar");
        }
        sesionActiva = false;
        credencialesValidadas = false;
        codigoOTP = null;
        System.out.println("Sesión cerrada: " + usuario);
    }

    @Override
    public boolean sesionActiva() {
        return sesionActiva;
    }

    @Override
    public void registrarIntento(String usuario, boolean exitoso) {
        String fecha = LocalDateTime.now().format(FORMATO_FECHA);
        String estadoTexto = exitoso ? "OTP EXITOSO" : "OTP FALLIDO";
        String tipoAudit = exitoso ? "Intento exitoso" : "Intento fallido";

        if (this.usuario.equals(usuario)) {
            historial.add("[" + fecha + "] " + estadoTexto);
        }
        System.out.println("[AUDIT] " + tipoAudit + ": " + usuario + " (OTP) - " + fecha);
    }

    @Override
    public List<String> obtenerHistorial(String usuario) {
        if (!this.usuario.equals(usuario)) {
            return Collections.emptyList();
        }
        return new ArrayList<>(historial);
    }
}
