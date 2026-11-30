# Parchís: Configurar partida

Este proyecto implementa el caso de uso del diagrama `CU_ConfigurarPartida_actualizado.mdj`. Las pantallas siguen las imágenes de referencia y el código usa el estilo del proyecto `Parchis_code_Eq2`: clases con atributos, constructores, getters y setters, métodos separados y escuchadores `ActionListener`.

## Abrir la aplicación

En macOS, haz doble clic en **Iniciar Parchis.command**. El lanzador compila el código, inicia el servidor y abre el cliente. Al cerrar el cliente, también detiene ese servidor.

Necesitas **JDK 24 o posterior**. El puerto 5000 debe estar libre. No necesitas instalar bibliotecas ni Maven para usar los scripts.

También puedes ejecutarlos por separado. Desde esta carpeta:

```bash
./scripts/compilar.sh
./scripts/servidor.sh
```

En otra terminal:

```bash
./scripts/cliente.sh
```

Después de cambiar el código, vuelve a ejecutar `compilar.sh`.

## Qué puedes probar

1. Pulsa **Crear Partida** en el inicio.
2. Escribe el nombre de la sala. Usa **+** y **−** para cambiar los valores.
3. Pulsa **Crear Partida** en el formulario.
4. Aparece **¡Partida configurada con éxito!**. Pulsa **OK** para ver la sala y el tablero inicial.
5. Pulsa **Borrar partida y configurar otra** para volver al formulario vacío con los valores **4, 3 y 5**.

**Cancelar** regresa al inicio sin crear una sala. El lápiz permite cambiar el nombre que se muestra en las pantallas de inicio y configuración; ese nombre solo se guarda mientras el cliente está abierto.

Los límites son los del diagrama: **3 a 6 fichas**, **1 a 5 casillas seguras por ala** y **1 a 6 para el dado de salida**. El nombre de la sala es obligatorio y admite hasta 60 caracteres.

**Unirse a Partida** aparece como en la referencia, pero muestra un aviso porque ese caso de uso aún no está implementado. El icono de comunidad es decorativo. Las flechas que conectaban las capturas de referencia no forman parte de las pantallas.

## Dónde está cada parte

Se conservan los tres proyectos de la arquitectura:

| Proyecto | Responsabilidad | Clases principales |
| --- | --- | --- |
| Parchis-Cliente | Pantallas y acciones del usuario | `VistaInicio`, `VistaConfiguracion`, `VistaTablero`, `ControlConfiguracion` |
| Parchis-Cliente | Datos que consultan las pantallas y sus avisos | `ModeloCliente`, `IModeloCliente`, `IObservador`, `ManejadorEventosCliente` |
| Parchis-Servidor | Crear, guardar y borrar las partidas | `ControlPartidaServidor`, `Partida`, `ConfiguracionPartida`, `ServidorJuego` |
| Parchis-Comunes | Datos y eventos que comparten ambos | `ConfiguracionDTO`, `EventoBase` y los cinco eventos del diagrama |

Los buses y los proxies también se conservan. El recorrido es:

**Vista → controlador → bus del cliente → proxy y socket → bus del servidor → controlador del servidor → partida.**

La respuesta regresa por la red. `ManejadorEventosCliente` la guarda en `ModeloCliente`, y este avisa a las vistas mediante `IObservador`. El tablero solo aparece después de presionar OK.

Para seguir el código, empieza por `ParchisCliente`, después revisa `VentanaPrincipal` y `ControlConfiguracion`. Las clases de la carpeta `vista` contienen la apariencia; las clases de `dominio` contienen los datos y las reglas del servidor.

Se usan `if`, `for`, `ArrayList`, `HashMap`, clases normales y conversiones de tipo explícitas. La red y el bus necesitan hilos para mantener la ventana disponible: esa parte está comentada y concentrada en `ClienteSocket` y `BusEventosAsincrono`. `synchronized` evita que dos hilos cambien la misma lista o registro a la vez. No se usan records, streams, lambdas ni ejecutores en el código de la aplicación.

El proyecto `Parchis_code_Eq2` se utilizó como referencia de estilo. Sus archivos no se modificaron.

## Alcance

La sala se guarda en memoria, en estado `EN_ESPERA`. Solo su creador puede borrarla. Al borrar pasa a `DESCARTADA`; al cerrar la conexión se retira del registro. Los datos se pierden al cerrar el servidor.

El tablero reutiliza los métodos de dibujo de `VistaJuego` de Eq2: sus 68 casillas numeradas, pasillos, bases circulares, fichas y avatares. Se adaptó el panel para mostrar la sala en espera y admitir de 3 a 6 fichas por color; solo se muestra el avatar del usuario que creó la sala. Los lugares libres no muestran avatares; los demás se agregarán cuando se implemente el ingreso de jugadores. Los datos de sala aparecen en un panel lateral pequeño. La ventana se amplía al entrar al tablero y recupera su tamaño al regresar al formulario.

Se reutiliza la apariencia del tablero, sin copiar la partida de Eq2 al cliente ni activar sus controles de juego. Los movimientos, los turnos y la opción de unirse pertenecen a otros casos de uso. Las casillas seguras se señalan en gris siguiendo la distribución visual de Eq2 y la cantidad configurada. El dado de salida se muestra entre los datos de sala. Su efecto durante una partida no está implementado aquí.

Si se pierde la conexión, el cliente muestra un aviso. Cierra y abre el cliente para reconectar. Esta comunicación TCP de ejercicio no incluye cuentas de usuario, cifrado ni base de datos.

## Abrir en NetBeans

Abre el `pom.xml` de la raíz como proyecto Maven. Incluye los tres módulos. Si tienes Maven instalado, puedes compilar con `mvn clean install`.

Ejecuta primero `com.parchis.servidor.ParchisServidor` y después `com.parchis.cliente.ParchisCliente`.

## Pruebas

Para comprobar el caso de uso sin abrir ventanas:

```bash
./scripts/probar.sh
```

Para comprobar los botones y las pantallas, abriendo una ventana temporal:

```bash
./scripts/probar-pantallas.sh
```

La segunda prueba guarda imágenes de inicio, configuración, aviso de éxito y tablero en `build/vistas/`.
