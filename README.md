# CustomTrader 1.3 - plugin para Purpur 26.3

Aldeanos comerciantes temporales que aparecen cerca del spawn y venden lo que
tu quieras (por defecto, armaduras con efecto de pocion infinito).

## Lo mas importante: el menu

Escribe **`/ct`** dentro del juego (necesitas ser OP). Desde el menu puedes:

- **Crear aldeanos** con plantillas (mago de armaduras, herrero, mercader de tesoros o en blanco).
- **Editar cada aldeano**: nombre, profesion, probabilidad, mensajes de aparicion y despedida.
- **Editar sus ofertas**: item (usando el que llevas en la mano, con sus encantamientos),
  nombre, color y formato del nombre, cantidad, encantamientos, efecto infinito con su nivel y
  cuando se activa, moneda, precio y usos.
- **Ajustes generales**: cada cuanto aparece, cuanto dura, maximo a la vez, tamano y centro de la
  zona (con un boton "usar mi posicion") y los extras.
- **Probar**: generar un aldeano ahora, ir hasta el, ver sus coordenadas o quitarlos.

Todo se guarda solo y se aplica al instante. No hace falta tocar ningun archivo.

## Buscador de efectos y encantamientos

En el menu de efectos y en el de encantamientos hay un boton **Buscar** (la brujula). Abre un
yunque: escribe lo que buscas en la cajita de arriba y toca el resultado de la derecha (no se
renombra nada ni se gasta nada). Funciona en espanol y en ingles, sin importar mayusculas ni tildes:
`fuerza`, `proteccion`, `resistencia fuego`, `veneno`, `speed`, `mending`...

- En el menu de efectos, sin busqueda se ve la lista basica; al buscar se revisan **todos** los
  efectos del juego (menos los instantaneos, que no sirven como efecto infinito).
- Con `Esc` se cancela, y el boton "Quitar busqueda" vuelve a mostrar todo.

## Efectos infinitos: cuando se activan

Cada oferta con efecto tiene un **Tipo de activacion** (clic izquierdo = siguiente, clic derecho =
anterior). Se revisa cada segundo:

| Tipo | El efecto esta activo si el item esta... |
|---|---|
| **Puesto (armadura)** | puesto como armadura (casco, peto, pantalon o botas). Es el comportamiento de siempre y el valor por defecto |
| **Pasivo** | en cualquier parte: inventario completo, barra rapida, mano secundaria (o puesto) |
| **Empunado** | en una de las 9 casillas de la barra rapida o en la mano secundaria. No cuenta si esta en el resto del inventario |
| **Pasivo con costo** | donde vale Pasivo, y ademas **bloquea slots del inventario** |

**Pasivo con costo**: mientras lleves el item, la cantidad de slots que elijas en el menu ("Slots
bloqueados", de 1 a 27) se llenan con bloques de Barrera, empezando por el ultimo slot del
inventario. Lo que hubiera en esos slots se **tira al piso** antes de ponerlas. Las barreras no se
pueden mover, tirar ni colocar, y no se dropean al morir. Al dejar de llevar el item los slots
quedan vacios (lo que se tiro no se devuelve). Si llevas varios items con costo, los slots se suman.
El slot donde esta el item con costo nunca se bloquea.

## Color y formato del nombre

El boton "Color y formato del nombre" abre un menu con los colores y cinco botones para prender o
apagar **negrita, cursiva, subrayado, tachado y ofuscado (magico)**. Hay una vista previa arriba.
Elegir un color no cierra el menu, asi se puede combinar con el formato; se sale con "Volver".

## Como funciona

- Cuando el servidor lleva 2 horas encendido aparece un aldeano (y luego uno cada 2 horas).
  Si el servidor se reinicia, la cuenta empieza de nuevo.
- Al aparecer se avisa en el chat **sin coordenadas**, con titulo en pantalla y sonido de campana.
- El aldeano **brilla** y hay una **barra de tiempo** arriba con lo que le queda.
- Es invulnerable y se va solo a los 20 minutos.
- En cada aparicion sale uno al azar entre los que hayas creado (el "peso" decide cuales salen mas).

Todos los tiempos y extras se pueden cambiar en el menu (o en `config.yml`).

## Archivos

| Archivo | Para que sirve |
|---|---|
| `plugins/CustomTrader/config.yml` | Tiempos, zona y extras |
| `plugins/CustomTrader/traders.yml` | Los aldeanos y sus ofertas (lo escribe el menu) |
| `plugins/CustomTrader/backups/` | Copias de seguridad automaticas (se guardan las ultimas 15) |

## Instalar

1. Copia `CustomTrader.jar` a `plugins/` y reinicia el servidor.
2. Si venias de la version 1.1, tus aldeanos se pasan solos a `traders.yml`.
3. Abre el menu con `/ct`.

## Comandos (permiso `customtrader.admin`, por defecto OP)

| Comando | Que hace |
|---|---|
| `/ct` o `/ct menu` | Abre el menu |
| `/ct reload` | Recarga config.yml y traders.yml (si los editaste a mano) |
| `/ct spawn [id]` | Genera un aldeano ahora (opcional: de un tipo concreto) |
| `/ct count` | Cuantos aldeanos hay activos |
| `/ct where` | Coordenadas de los aldeanos activos y cuanto les falta para irse |
| `/ct tp` | Te teletransporta al aldeano activo |
| `/ct next` | Tiempo que falta para el proximo spawn automatico |
| `/ct clear` | Elimina todos los aldeanos activos |
| `/ct list` | Lista los aldeanos definidos |
| `/ct give [n]` | Te da la oferta numero n (para probar efectos) |

## Ofertas a mano (traders.yml)

Solo si prefieres editar el archivo en vez del menu. Claves nuevas de cada oferta (todas opcionales):

| Clave | Valores |
|---|---|
| `effect-mode` | `armor` (por defecto), `passive`, `held`, `cost` |
| `block-slots` | 1 a 27: slots que bloquea un item `cost` (por defecto 1) |
| `bold`, `italic`, `underlined`, `strikethrough`, `obfuscated` | `true` para activar esa decoracion del nombre |

## Notas

- Para vender un item con sus encantamientos: sostenlo en la mano **antes** de abrir el menu y
  usa el boton "Item que vende".
- Los textos (nombres, mensajes) se escriben en el chat; lo que escribes solo lo ves tu.
- Un efecto se quita al sacar el item (o al dejar de cumplirse su tipo de activacion) aunque el
  mismo efecto venga de otra fuente (pocion, baliza): el plugin controla el efecto por tipo.
- Los items que ya vendiste antes de la 1.3 siguen funcionando igual: son de tipo "Puesto (armadura)".
- Las barreras de los items con costo se sacan al salir del servidor y al apagar el plugin, para que
  no queden guardadas en el inventario.
- Si un aldeano estaba en una zona descargada cuando le toco irse, se elimina al volver a cargarse.
