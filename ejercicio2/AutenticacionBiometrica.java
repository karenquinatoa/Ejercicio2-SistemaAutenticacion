package ejercicio2;

import ejercicio2.excepciones.CuentaBloqueadaException;
import ejercicio2.interfaces.Auditable;
import ejercicio2.interfaces.Autenticable;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AutenticacionBiometrica implements Autenticable, Auditable {
    private static final int MAX_INTENTOS = 3;
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private String usuario;
    private String huellaDactilar;
    private String reconocimientoFacial;
    private boolean sesionActiva;
    private int intentosFallidos;
    private String ultimoNivelConfianza;
    private final List<String> historial;

    public AutenticacionBiometrica(String usuario, String huellaDactilar, String reconocimientoFacial) {
        setUsuario(usuario);
        setHuellaDactilar(huellaDactilar);
        setReconocimientoFacial(reconocimientoFacial);
        this.sesionActiva = false;
        this.intentosFallidos = 0;
        this.ultimoNivelConfianza = "Baja";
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

    public String getHuellaDactilar() {
        return huellaDactilar;
    }

    public void setHuellaDactilar(String huellaDactilar) {
        if (huellaDactilar == null || huellaDactilar.trim().isEmpty()) {
            throw new IllegalArgumentException("La huella dactilar no puede estar vacía");
        }
        this.huellaDactilar = huellaDactilar;
    }

    public String getReconocimientoFacial() {
        return reconocimientoFacial;
    }

    public void setReconocimientoFacial(String reconocimientoFacial) {
        if (reconocimientoFacial == null || reconocimientoFacial.trim().isEmpty()) {
            throw new IllegalArgumentException("El reconocimiento facial no puede estar vacío");
        }
        this.reconocimientoFacial = reconocimientoFacial;
    }

    public String getUltimoNivelConfianza() {
        return ultimoNivelConfianza;
    }

    @Override
    public boolean autenticar(String usuario, String credencial) throws CuentaBloqueadaException {
        if (intentosFallidos >= MAX_INTENTOS) {
            throw new CuentaBloqueadaException(
                    "CUENTA BLOQUEADA (" + this.usuario + ") - Contacte al administrador");
        }

        boolean usuarioValido = this.usuario.equals(usuario);
        boolean exitoso = false;

        if (usuarioValido && this.huellaDactilar.equals(credencial)) {
            ultimoNivelConfianza = "Alta";
            exitoso = true;
            sesionActiva = true;
            intentosFallidos = 0;
        } else if (usuarioValido && this.reconocimientoFacial.equals(credencial)) {
            ultimoNivelConfianza = "Media";
            exitoso = true;
            sesionActiva = true;
            intentosFallidos = 0;
        } else {
            ultimoNivelConfianza = "Baja";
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
        String estadoTexto = exitoso ? "BIOMÉTRICA EXITOSA" : "BIOMÉTRICA FALLIDA";
        String tipoAudit = exitoso ? "Intento exitoso" : "Intento fallido";

        if (this.usuario.equals(usuario)) {
            historial.add("[" + fecha + "] " + estadoTexto + " (Confianza: " + ultimoNivelConfianza + ")");
        }
        System.out.println("[AUDIT] " + tipoAudit + ": " + usuario
                + " (Biométrica/" + ultimoNivelConfianza + ") - " + fecha);
    }

    @Override
    public List<String> obtenerHistorial(String usuario) {
        if (!this.usuario.equals(usuario)) {
            return Collections.emptyList();
        }
        return new ArrayList<>(historial);
    }
}
