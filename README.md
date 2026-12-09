# CustomTrader 1.2 - plugin para Purpur 26.3

Aldeanos comerciantes temporales que aparecen cerca del spawn y venden lo que
tu quieras (por defecto, armaduras con efecto de pocion infinito).

## Lo mas importante: el menu

Escribe **`/ct`** dentro del juego (necesitas ser OP). Desde el menu puedes:

- **Crear aldeanos** con plantillas (mago de armaduras, herrero, mercader de tesoros o en blanco).
- **Editar cada aldeano**: nombre, profesion, probabilidad, mensajes de aparicion y despedida.
- **Editar sus ofertas**: item (usando el que llevas en la mano, con sus encantamientos),
  nombre, color, cantidad, encantamientos, efecto infinito y su nivel, moneda, precio y usos.
- **Ajustes generales**: cada cuanto aparece, cuanto dura, maximo a la vez, tamano y centro de la
  zona (con un boton "usar mi posicion") y los extras.
- **Probar**: generar un aldeano ahora, ir hasta el, ver sus coordenadas o quitarlos.

Todo se guarda solo y se aplica al instante. No hace falta tocar ningun archivo.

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

## Notas

- Para vender un item con sus encantamientos: sostenlo en la mano **antes** de abrir el menu y
  usa el boton "Item que vende".
- Los textos (nombres, mensajes) se escriben en el chat; lo que escribes solo lo ves tu.
- Un efecto de armadura se quita al sacar la pieza aunque el mismo efecto venga de otra fuente
  (pocion, baliza): el plugin controla el efecto por tipo.
- Si un aldeano estaba en una zona descargada cuando le toco irse, se elimina al volver a cargarse.
