# Ejercicio 2: Sistema de Autenticación Multi-Factor

Estructura: `excepciones/`, `interfaces/`, `modelo/` y `app/Main.java`.

## Preguntas de repaso

**a) ¿Por qué una contraseña incorrecta devuelve false y no lanza una excepción?**
Porque equivocarse de contraseña es un resultado esperado y frecuente de autenticar, no una situación excepcional. `false` comunica ese resultado sin obligar a quien llama a usar un try-catch en cada login. Lo excepcional es intentar autenticarse cuando la cuenta ya está bloqueada; por eso solo ese caso lanza excepción.

**b) Diferencia entre IllegalStateException e IllegalArgumentException en verificarCodigo().**
`IllegalStateException` se lanza cuando el objeto no está en el estado adecuado: si no se generó ningún código, `verificarCodigo()` no puede funcionar sin importar qué código se le pase. `IllegalArgumentException` se lanza cuando el argumento recibido es incorrecto: "12a" no tiene 6 dígitos, aunque el objeto esté en buen estado. En el primer caso el problema es el momento de la llamada; en el segundo, el dato enviado.

**c) Si CuentaBloqueadaException heredara de RuntimeException, ¿qué cambiaría? ¿Qué se perdería?**
Se podrían quitar los `throws` de las interfaces y el main ya no estaría obligado a usar try-catch. Se perdería que el compilador fuerce a quien llama a decidir qué hacer con una cuenta bloqueada (por ejemplo avisar al administrador): sería fácil olvidarlo y el error aparecería recién al ejecutar, terminando el programa.

**d) ¿Por qué es mejor que el setter lance la excepción y no que tenga un try-catch dentro que imprima el error?**
Si el setter solo imprime el error, el programa continúa con un objeto con datos inválidos (por ejemplo usuario nulo) y falla más adelante, lejos de la causa. Al lanzar la excepción, el objeto no se crea con datos incorrectos y quien llama decide cómo reaccionar. Además, imprimir dentro del setter mezcla la lógica de la clase con la consola y la hace menos reutilizable.
