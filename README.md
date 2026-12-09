# CustomTrader 1.1 - plugin para Purpur 26.3

Aldeanos comerciantes temporales que aparecen cerca del spawn con items de
efecto infinito (o cualquier item que configures).

## Como funciona

- Cuando el servidor lleva **2 horas encendido** aparece un aldeano (y luego
  uno cada 2 horas). Si el servidor se reinicia, la cuenta empieza de nuevo.
- Al aparecer se avisa en el chat **sin coordenadas** (el mensaje es editable).
- El aldeano **brilla** (glowing) para que los jugadores lo encuentren.
- Se va solo a los **20 minutos** de haber aparecido.
- Puedes definir **varios aldeanos** en `config.yml`, cada uno con su nombre,
  mensaje, ofertas y precios. En cada aparicion sale uno al azar.

Todos los tiempos, mensajes, precios y ofertas se editan en
`plugins/CustomTrader/config.yml` y se aplican con `/customtrader reload`.

## Compilar (GitHub Actions)

Sube estos archivos al repo (`pom.xml`, `README.md` y la carpeta `src`).
El workflow `.github/workflows/build.yml` ya existente compila solo y deja el
jar en `build-output/CustomTrader.jar`. Si falla, el error queda en
`build-output/build-log.txt`.

## Instalar

1. Copia `CustomTrader.jar` a `plugins/` y reinicia el servidor.
2. **Si ya tenias la version 1.0.0**, borra `plugins/CustomTrader/config.yml`
   antes de arrancar para que se genere el nuevo formato (el viejo todavia
   funciona, pero sin los mensajes nuevos).

## Comandos (permiso `customtrader.admin`, por defecto OP)

| Comando | Que hace |
|---|---|
| `/ct reload` | Recarga el config.yml |
| `/ct spawn [id]` | Genera un aldeano ahora (opcional: de un tipo concreto). Muestra las coordenadas solo a quien lo ejecuta |
| `/ct count` | Cuantos aldeanos hay activos |
| `/ct where` | Coordenadas de los aldeanos activos y cuanto les falta para irse (solo admins) |
| `/ct tp` | Te teletransporta al aldeano activo |
| `/ct next` | Tiempo que falta para el proximo spawn automatico |
| `/ct clear` | Elimina todos los aldeanos activos |
| `/ct list` | Lista los aldeanos definidos |
| `/ct give [n]` | Te da la oferta numero n (para probar efectos) |

## Notas

- Un efecto de armadura se quita al sacar la pieza aunque el mismo efecto
  venga de otra fuente (pocion, baliza): el plugin controla el efecto por tipo.
- Si un aldeano estaba en una zona descargada cuando le toco irse, se elimina
  al volver a cargarse esa zona.
