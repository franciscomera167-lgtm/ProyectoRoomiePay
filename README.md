# RoomiePay

Aplicación Java de consola para registrar gastos entre compañeros de vivienda, calcular saldos pendientes, proponer transferencias, organizar turnos y gestionar una lista de compras.

## Abrir en IntelliJ IDEA

Desde la pantalla inicial, elige **Clone Repository**, pega `https://github.com/franciscomera167-lgtm/ProyectoRoomiePay.git` y abre el proyecto. Selecciona JDK 21 como Project SDK, abre `src/interfaz/Main.java` y ejecuta el método `main` con el triángulo verde. Introduce las opciones en la consola **Run**.

## Ejecutar desde la terminal

Instala un **JDK 21**, comprueba `java -version` y `javac -version`, y abre la terminal en la carpeta que contiene `src`.

```sh
javac -encoding UTF-8 -d out src/interfaz/*.java src/modelo/*.java src/negocio/*.java
java -cp out interfaz.Main
```

En un IDE puedes marcar `src` como carpeta de código fuente y ejecutar `interfaz.Main`. `interfaz.MainConsola` abre la misma consola. Los montos admiten punto o coma decimal y hasta dos decimales significativos.

## Demostración de tres minutos

1. En la opción **3**, escribe `Comida de prueba`, el monto `50` y la categoría `Comida`. Elige a la persona `0` como pagadora y responde `s` para incluir a los cinco compañeros precargados.
2. En la opción **4**, señala las cuatro transferencias de $10 y la suma de saldos de $0. La persona que adelantó $50 también consumió $10, así que tiene $40 por cobrar.
3. En la opción **5**, aprueba la primera transferencia con el comprobante `DEMO-01`. Vuelve a la opción **4** y muestra que quedan tres transferencias. En la opción **5** aparecerá el comprobante en el historial. Aprueba las tres restantes si quieres mostrar el cierre.

### Qué explicar

- `interfaz` lee y valida entradas. `negocio` coordina gastos, turnos, compras y liquidaciones. `modelo` representa los datos y las reglas de cada movimiento.
- El saldo pendiente parte de lo pagado menos lo consumido y se ajusta con las liquidaciones confirmadas. El algoritmo voraz empareja la mayor deuda con el mayor crédito y transfiere el menor de los dos valores. Repite hasta agotar los saldos.
- Para repartir $10 entre tres, se asignan $3.34, $3.33 y $3.33. Los centavos sobrantes se asignan en el orden de los beneficiarios, por lo que las cuotas siempre suman el monto original.
- Los pagos son registros de la simulación. El historial vive en memoria durante la sesión. Cerrar la aplicación reinicia los datos. Al evaluar un turno sin suplente, el programa pide confirmar el cobro inmediato al primer fondo común. Si no hay fondo, rechaza la evaluación y deja el turno pendiente.
