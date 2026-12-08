# CustomTrader - plugin para Purpur 26.3

Aldeano comerciante regional con armaduras de efecto infinito, ahora como
plugin de verdad en Java (no datapack).

## Por que te doy el codigo fuente y no el .jar ya compilado

Mi entorno de trabajo esta restringido por seguridad y no tiene acceso al
repositorio de Maven de PaperMC (de ahi se descarga la libreria necesaria
para compilar cualquier plugin). Por eso no puedo generar el .jar yo mismo
ahora. Lo que si puedo garantizarte es el codigo bien escrito y revisado
contra la documentacion oficial de Paper 26.3. Compilarlo en tu PC es el
mismo paso que haria cualquier desarrollador de plugins, lleva un par de
minutos y te lo explico abajo con todo el detalle.

## OPCION A (recomendada): compilar con GitHub Actions, sin instalar nada

No necesitas instalar Java ni Maven en tu PC. Los servidores de GitHub lo
compilan por vos. Ya te deje armado el archivo `.github/workflows/build.yml`
que hace todo el trabajo.

1. Entra a https://github.com y crea una cuenta gratis si no tenes.
2. Boton verde "New" (o "+" arriba a la derecha > "New repository").
   - Nombre: `customtrader-plugin` (o el que quieras).
   - Puede ser Privado o Publico, no importa.
   - NO marques "Add a README" (ya tenemos uno).
   - Click en "Create repository".
3. En la pagina del repo recien creado, click en "uploading an existing
   file" (o "Add file" > "Upload files").
4. Arrastra TODA la carpeta `customtrader-plugin` (la que descomprimiste
   de este zip) directo al navegador. GitHub conserva las subcarpetas
   (`src/...`, `.github/workflows/...`) automaticamente.
5. Abajo, click en "Commit changes".
6. Anda a la pestaña **"Actions"** arriba del repo. Deberia aparecer un
   proceso corriendo solo ("Build CustomTrader"). Esperalo (1-2 minutos,
   circulo amarillo girando -> tilde verde = listo).
   - Si no arranca solo, click en "Build CustomTrader" a la izquierda y
     despues en "Run workflow" (boton gris a la derecha).
7. Click en el workflow ya terminado (tilde verde) y abajo de todo vas a
   ver "Artifacts" con un archivo llamado **CustomTrader-jar**. Click ahi
   para descargarlo: es un .zip que adentro tiene el `CustomTrader.jar`
   ya compilado y listo.
8. Ese `CustomTrader.jar` es el que va a la carpeta `plugins/` de tu
   servidor Purpur (segui desde el "Paso 3" de abajo).

Si el proceso en Actions termina con una X roja, click ahi adentro, se
despliegan los pasos y abajo de todo esta el error en rojo. Pegamelo y lo
reviso.

## OPCION B: compilar vos mismo en tu PC

### Paso 1: Instalar lo necesario (una sola vez)

1. **JDK 25** (el motor de Java para compilar). Paper 26.3 pide JDK 25 o
   mas nuevo. Bajalo gratis de: https://adoptium.net (elegi version 25,
   "Temurin").
2. **Maven** (la herramienta que compila el proyecto). Bajalo de:
   https://maven.apache.org/download.cgi — o, mas facil: instala
   **IntelliJ IDEA Community Edition** (gratis, https://www.jetbrains.com/idea/download/),
   que ya trae Maven incluido y te ahorra pasos de instalacion manual.

Para confirmar que quedo bien instalado, abri una terminal/simbolo de
sistema y ejecuta:
```
java -version
mvn -version
```
Deberias ver que detecta Java 25.

### Paso 2: Compilar

Desde la carpeta `customtrader-plugin` (donde esta este README y el
`pom.xml`), ejecuta:
```
mvn clean package
```
Si todo sale bien, el .jar queda en:
```
target/CustomTrader.jar
```
Eso es lo unico que necesitas copiar al servidor.

### Si usas IntelliJ en vez de la terminal
Abri la carpeta del proyecto con "Open", dejalo que indexe, y en el panel
lateral derecho "Maven" hace doble click en `Lifecycle > package`. El
.jar sale en el mismo lugar (`target/CustomTrader.jar`).

## Paso 3: Instalar en tu servidor (para las dos opciones)

1. Copia `target/CustomTrader.jar` a la carpeta `plugins/` de tu servidor
   Purpur.
2. Reinicia el servidor (los plugins, a diferencia de los datapacks, SI
   necesitan reinicio para cargar la primera vez).
3. Se va a crear solo `plugins/CustomTrader/config.yml` con los valores
   por defecto (ya con tus coordenadas de spawn X=172 Z=-77 puestas).

## Paso 4: Probar (en este orden)

1. **Diagnostico sin aldeano de por medio:**
   ```
   /customtrader give 1
   ```
   Te da la primera pieza (Coraza de Resistencia) directo al inventario.
   Equipatela y fijate si aparece el efecto infinito en la pantalla de
   efectos (arriba a la derecha, con el simbolo de infinito). Probá
   tambien `give 2`, `give 3`, `give 4` para las otras piezas.
2. **Generar el aldeano real:**
   ```
   /customtrader spawn
   ```
   Esto fuerza un intento de spawn dentro de tu zona configurada (podes
   repetirlo si la primera vez cayo lejos tuyo). Comprale una pieza con
   esmeraldas y repeti la prueba de equipartela.
3. Si todo anda bien, no hace falta hacer nada mas: el sistema automatico
   (spawn cada 60s, despawn fuera de zona, chequeo de efectos cada 1s) ya
   esta corriendo solo desde que el plugin se habilito.

## Comandos

| Comando | Que hace |
|---|---|
| `/customtrader give <numero>` | Te da esa pieza directo (para probar) |
| `/customtrader spawn` | Fuerza un intento de generar un aldeano ya |
| `/customtrader count` | Cuantos aldeanos nuestros hay vivos ahora |
| `/customtrader reload` | Relee config.yml sin reiniciar el servidor |

Requieren el permiso `customtrader.admin` (los operadores lo tienen por
defecto).

## Configuracion (`plugins/CustomTrader/config.yml`)

Editable sin recompilar — despues de guardar el archivo, corre
`/customtrader reload`:

- `spawn.world`, `center-x`, `center-z`: donde esta el centro de tu zona.
- `spawn.half-size`: 500 = zona total de 1000x1000 bloques.
- `spawn.max-traders`: cuantos aldeanos a la vez.
- `spawn.spawn-interval-seconds` / `check-interval-seconds`: frecuencias.
- `trades`: la lista de piezas. Podes agregar, sacar o cambiar precios,
  colores, nivel de Proteccion y el efecto (usa nombres en ingles del
  juego: RESISTANCE, STRENGTH, REGENERATION, SPEED, JUMP_BOOST, etc.)

## Limitacion a tener en cuenta

Los efectos se controlan por TIPO (resistencia, fuerza, etc.), no por
pieza especifica. Si un jugador tiene Resistencia por otra via (una
pocion normal, una baliza) y se saca la armadura a la vez, esa otra
fuente tambien se corta. Es la misma simplificacion que tenia la version
en datapack; evitarla del todo complica bastante el codigo (habria que
rastrear el origen de cada efecto por separado). Avisame si en la
practica te genera problemas y lo revisamos.

## Si `mvn clean package` tira un error

Pegame el mensaje de error completo (las primeras lineas en rojo que
diga "ERROR") y lo reviso. Lo mas probable, si falla, es:
- Que tengas una version de Java mas vieja que la 25 como predeterminada
  (`java -version` te lo confirma).
- Que tu red bloquee `repo.papermc.io` (algunas redes corporativas o de
  VPS lo filtran); en ese caso probamos con otro mirror o te paso el
  .jar compilado de otra forma.
