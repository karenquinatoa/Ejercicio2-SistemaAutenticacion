package ejercicio2;

import ejercicio2.excepciones.CuentaBloqueadaException;
import ejercicio2.interfaces.Auditable;
import ejercicio2.interfaces.Autenticable;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AutenticacionBasica implements Autenticable, Auditable {
    private static final int MAX_INTENTOS = 3;
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private String usuario;
    private String password;
    private boolean sesionActiva;
    private int intentosFallidos;
    private final List<String> historial;

    public AutenticacionBasica(String usuario, String password) {
        setUsuario(usuario);
        setPassword(password);
        this.sesionActiva = false;
        this.intentosFallidos = 0;
        this.historial = new ArrayList<>();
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

    public int getIntentosFallidos() {
        return intentosFallidos;
    }

    public int getIntentosRestantes() {
        return Math.max(0, MAX_INTENTOS - intentosFallidos);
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
            sesionActiva = true;
        } else {
            intentosFallidos++;
        }
        registrarIntento(usuario, exitoso);
        return exitoso;
    }

    @Override
    public void cerrarSesion() {
        if (!sesionActiva) {
            throw new IllegalStateException("No existe una sesión activa para cerrar");
        }
        sesionActiva = false;
        System.out.println("Sesión cerrada: " + usuario);
    }

    @Override
    public boolean sesionActiva() {
        return sesionActiva;
    }

    @Override
    public void registrarIntento(String usuario, boolean exitoso) {
        String fecha = LocalDateTime.now().format(FORMATO_FECHA);
        String estadoTexto = exitoso ? "LOGIN EXITOSO" : "LOGIN FALLIDO";
        String tipoAudit = exitoso ? "Intento exitoso" : "Intento fallido";

        if (this.usuario.equals(usuario)) {
            historial.add("[" + fecha + "] " + estadoTexto);
        }
        System.out.println("[AUDIT] " + tipoAudit + ": " + usuario + " - " + fecha);
    }

    @Override
    public List<String> obtenerHistorial(String usuario) {
        if (!this.usuario.equals(usuario)) {
            return Collections.emptyList();
        }
        return new ArrayList<>(historial);
    }
}
