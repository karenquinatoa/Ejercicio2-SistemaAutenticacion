package ejercicio2;

import ejercicio2.excepciones.CuentaBloqueadaException;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== SISTEMA DE AUTENTICACIÓN ===");

        // 1. Autenticación Básica
        System.out.println("--- Autenticación Básica ---");
        AutenticacionBasica authBasica = new AutenticacionBasica("admin", "admin123");
        try {
            System.out.println("Usuario: admin / Password: admin123");
            if (authBasica.autenticar("admin", "admin123")) {
                System.out.println("✓ Autenticación exitosa");
            }
            authBasica.cerrarSesion();

            System.out.println("Usuario: admin / Password: wrongpass");
            if (!authBasica.autenticar("admin", "wrongpass")) {
                System.out.println("✗ Autenticación fallida");
            }
        } catch (CuentaBloqueadaException e) {
            System.out.println(e.getMessage());
        }

        System.out.println();

        // 2. Autenticación OTP
        System.out.println("--- Autenticación OTP ---");
        AutenticacionOTP authOTP = new AutenticacionOTP("juan.gonzalez", "secure456");
        try {
            System.out.println("Usuario: juan.gonzalez / Password: secure456");
            if (authOTP.autenticar("juan.gonzalez", "secure456")) {
                String codigo = authOTP.generarCodigoVerificacion();
                System.out.println("Código OTP generado: " + codigo);
                System.out.println("Código enviado por SMS");
                System.out.println("Ingresando código: " + codigo);
                if (authOTP.verificarCodigo(codigo)) {
                    System.out.println("✓ Código verificado correctamente");
                    System.out.println("✓ Autenticación OTP exitosa");
                }
            }
        } catch (CuentaBloqueadaException e) {
            System.out.println(e.getMessage());
        }

        System.out.println();

        // 3. Autenticación Biométrica
        System.out.println("--- Autenticación Biométrica ---");
        AutenticacionBiometrica authBio = new AutenticacionBiometrica(
                "maria.lopez", "HUELLA-MARIA-001", "ROSTRO-MARIA-001");
        try {
            System.out.println("Usuario: maria.lopez");
            System.out.println("Escaneando huella dactilar...");
            if (authBio.autenticar("maria.lopez", "HUELLA-MARIA-001")) {
                System.out.println("✓ Huella verificada - Confianza: "
                        + authBio.getUltimoNivelConfianza().toUpperCase());
                System.out.println("✓ Autenticación biométrica exitosa");
            }
        } catch (CuentaBloqueadaException e) {
            System.out.println(e.getMessage());
        }

        System.out.println();

        // 4. Historial de intentos de admin
        System.out.println("--- Historial de Usuario: admin ---");
        for (String entrada : authBasica.obtenerHistorial("admin")) {
            System.out.println(entrada);
        }

        System.out.println();

        // 5. Prueba de bloqueo con usuario nuevo (carlos / clave2026)
        System.out.println("--- Prueba de Bloqueo (usuario: carlos) ---");
        AutenticacionBasica authCarlos = new AutenticacionBasica("carlos", "clave2026");
        for (int intento = 1; intento <= 4; intento++) {
            try {
                boolean ok = authCarlos.autenticar("carlos", "incorrecta" + intento);
                if (!ok) {
                    System.out.println("Intento " + intento + ": ✗ Fallido - Intentos restantes: "
                            + authCarlos.getIntentosRestantes());
                }
            } catch (CuentaBloqueadaException e) {
                System.out.println("Intento " + intento + ": " + e.getMessage());
            }
        }

        System.out.println();

        // 6. Pruebas de Excepciones
        System.out.println("--- Pruebas de Excepciones ---");

        // Prueba 1: Crear AutenticacionBasica con contraseña "123"
        try {
            new AutenticacionBasica("testUser", "123");
        } catch (IllegalArgumentException e) {
            System.out.println("[IllegalArgumentException] " + e.getMessage());
        }

        // Prueba 2: Cerrar nuevamente la sesión de admin cuando ya está cerrada
        try {
            authBasica.cerrarSesion();
        } catch (IllegalStateException e) {
            System.out.println("[IllegalStateException] " + e.getMessage());
        }

        // Prueba 3: Llamar a verificarCodigo() en un objeto OTP nuevo, antes de generar el código
        try {
            AutenticacionOTP otpSinCodigo = new AutenticacionOTP("ana.perez", "claveSegura1");
            otpSinCodigo.verificarCodigo("123456");
        } catch (IllegalStateException e) {
            System.out.println("[IllegalStateException] " + e.getMessage());
        } catch (CuentaBloqueadaException e) {
            System.out.println("[CuentaBloqueadaException] " + e.getMessage());
        }

        // Prueba 4: Ingresar el código "12a" después de generar un código
        try {
            authOTP.generarCodigoVerificacion();
            authOTP.verificarCodigo("12a");
        } catch (IllegalArgumentException e) {
            System.out.println("[IllegalArgumentException] " + e.getMessage());
        } catch (CuentaBloqueadaException e) {
            System.out.println("[CuentaBloqueadaException] " + e.getMessage());
        }

        System.out.println("Fin del programa");
    }
}
