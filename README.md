<p align="center">
  <img src="banner.png" alt="TV VMS Lite" width="420">
</p>

# TV VMS Lite

Aplicación para **Android TV, Google TV y Fire TV** que muestra en la tele las cámaras de seguridad de tu red. Funciona con equipos **Dahua**, **Hikvision**, **ONVIF** y con cualquier cámara que dé vídeo por **RTSP**. Se maneja entera con el mando y se conecta directamente a tus cámaras, sin nube ni cuentas.

Es la edición sencilla: solo ver las cámaras, sin complicaciones.

**[Descargar TV VMS Lite (última versión)](https://github.com/fonsirs/tv-vms/releases/latest/download/TV-VMS.apk)**

## Índice

1. [Qué hace](#qué-hace)
2. [Antes de empezar](#antes-de-empezar)
3. [Instalación](#instalación)
4. [Añadir cámaras](#añadir-cámaras)
5. [Uso con el mando](#uso-con-el-mando)
6. [Ajustes recomendados en las cámaras](#ajustes-recomendados-en-las-cámaras)
7. [Seguridad](#seguridad)
8. [Solución de problemas](#solución-de-problemas)
9. [Limitaciones](#limitaciones)

## Qué hace

- **Cuadrículas de 4, 8 y 16 cámaras**, con páginas si tienes más.
- **Mi vista (★)**: una cuadrícula con las cámaras que elijas, hasta 16.
- **Rotación automática** de páginas cada 15 segundos.
- **Pantalla completa** en alta calidad y con sonido, si la cámara lo tiene.
- **Calidad automática**: la cuadrícula usa el flujo secundario (SD) para no saturar la tele y la pantalla completa usa el principal (HD).
- **Reconexión automática** si una cámara se cae, se congela o vuelve la red.
- **Punto de estado** en cada cámara: verde, imagen correcta; ámbar, conectando o con cortes en los últimos 30 segundos; rojo, sin señal.
- **Nombres del equipo**: en Dahua e Hikvision muestra el nombre que tiene cada canal en el propio equipo, si se puede leer.
- **Información técnica (i)**: códec, resolución, imágenes por segundo, IP y canal.
- **PIN de acceso** opcional.

## Antes de empezar

Necesitas:

- Una tele o reproductor con **Android 6.0 o superior**.
- La tele y las cámaras (o el grabador) **en la misma red**.
- La **IP** de cada equipo. Conviene que sea fija: resérvala en el router o configúrala en la cámara, porque si cambia la app dejará de encontrarla.
- **Usuario y contraseña** de la cámara o del grabador.

## Instalación

### Android TV y Google TV

1. En la tele, abre Google Play e instala **Downloader** (de AFTVnews).
2. Abre los ajustes de la tele, busca **Seguridad** y **Fuentes desconocidas** (en algunas teles, *Instalar aplicaciones desconocidas*) y activa **Downloader**.
3. Abre Downloader y escribe esta dirección: `https://github.com/fonsirs/tv-vms/releases/latest/download/TV-VMS.apk`
4. Cuando termine la descarga, pulsa **Instalar**.

### Fire TV y Fire Stick

1. Instala **Downloader** desde la tienda de Amazon.
2. Ve a **Configuración > Mi Fire TV > Opciones para desarrolladores > Instalar aplicaciones desconocidas** y activa **Downloader**.
   - Si no aparecen las opciones para desarrolladores: entra en **Mi Fire TV > Acerca de** y pulsa 7 veces sobre el nombre del dispositivo.
3. Sigue los pasos 3 y 4 de Android TV.

Los nombres de los menús pueden cambiar un poco según la marca y la versión del sistema.

### Actualizar

Repite la descarga con la misma dirección, que siempre apunta a la última versión, e instala encima. **No desinstales antes**: al desinstalar se borran las cámaras guardadas.

## Añadir cámaras

La primera vez, pulsa **Añadir cámaras** en la pantalla de inicio. Después, usa el botón **Cámaras** de la barra superior.

En los formularios, el botón **BUSCAR** explora la red y rellena la IP y la marca del equipo que elijas.

### Grabador NVR o DVR (Dahua o Hikvision)

Es lo más rápido: crea todos los canales de una vez.

1. Elige **Añadir NVR / DVR (varios canales)**.
2. Selecciona la marca.
3. Escribe la IP o pulsa **BUSCAR**.
4. Deja el puerto RTSP en `554`, salvo que lo hayas cambiado en el grabador.
5. Escribe usuario y contraseña.
6. Indica el primer y el último canal (máximo 64 de una vez). Pon solo los que tengan cámara.
7. Pulsa **Crear cámaras**.

### Cámara Dahua o Hikvision suelta

1. Elige **Añadir cámara** y la marca.
2. Rellena nombre, IP, puerto RTSP (`554`), usuario y contraseña.
3. En **Canal** pon `1`. Si la cámara está conectada a un grabador y usas la IP del grabador, pon su número de canal.
4. Pulsa **Guardar**.

### Cámara ONVIF

1. Activa ONVIF en la web de la cámara. Algunas marcas, como Hikvision, lo traen apagado y piden crear un usuario ONVIF aparte.
2. En la app, elige **Añadir cámara** y el tipo **ONVIF**.
3. Escribe IP, puerto ONVIF (suele ser `80`; en otras marcas, `8000`, `8080` o `8899`), usuario y contraseña.
4. Pulsa **Guardar**. La app pregunta a la cámara y obtiene sola las direcciones de vídeo.

### URL RTSP

Para cualquier otra cámara que dé una dirección RTSP.

1. Elige **Añadir cámara** y el tipo **URL RTSP**.
2. Escribe la URL principal **sin usuario ni contraseña**, por ejemplo `rtsp://192.168.1.50:554/stream1`.
3. Si la cámara tiene un flujo de menor calidad, ponlo en la URL secundaria: será el que se use en la cuadrícula.
4. Escribe usuario y contraseña en sus campos. La app los añade al conectar.

### Direcciones que usa la app

Sirven para probar una cámara en VLC desde un ordenador (**Medio > Abrir ubicación de red**). `N` es el número de canal.

| Marca | Principal (HD) | Secundario (SD) |
|---|---|---|
| Dahua | `rtsp://IP:554/cam/realmonitor?channel=N&subtype=0` | `rtsp://IP:554/cam/realmonitor?channel=N&subtype=1` |
| Hikvision | `rtsp://IP:554/Streaming/Channels/N01` | `rtsp://IP:554/Streaming/Channels/N02` |

### Editar, ordenar y borrar

En la lista de cámaras, elige una para **editarla**, **moverla** antes o después, o **eliminarla**. También puedes eliminar varias a la vez o un grabador entero.

## Uso con el mando

| Dónde | Botón | Qué hace |
|---|---|---|
| Cuadrícula | Flechas | Moverse entre cámaras |
| Cuadrícula | OK | Abrir la cámara a pantalla completa |
| Cuadrícula | ▲ en la fila de arriba, o Menú | Mostrar la barra superior |
| Pantalla completa | ◀ ▶ o canal − / + | Cámara anterior o siguiente |
| Pantalla completa | OK o Atrás | Volver a la cuadrícula |

| Botón de la barra | Qué hace |
|---|---|
| 4, 8, 16 | Tamaño de la cuadrícula |
| ★ | Mi vista, con las cámaras que elijas |
| ‹ › | Página anterior o siguiente |
| Auto | Cambia de página cada 15 segundos |
| i | Información técnica de cada cámara |
| Cámaras | Añadir, editar, borrar y poner el PIN |

La barra superior se oculta sola a los 10 segundos. Las flechas de página aparecen solo si hay más de una página.

Para cambiar las cámaras de **Mi vista**, vuelve a pulsar **★** cuando ya la tengas en pantalla.

## Ajustes recomendados en las cámaras

Se cambian en la web de la cámara o del grabador.

| Ajuste | Recomendación |
|---|---|
| Flujo secundario | Activado. Es el que usa la cuadrícula |
| Códec del secundario | H.264, el más compatible |
| Resolución del secundario | Baja, por ejemplo 640×360 o 704×576 |
| Imágenes por segundo del secundario | De 10 a 15 |
| Intervalo de fotograma clave | De 1 a 2 segundos, para que la imagen aparezca antes |
| Códec del principal | H.264, o H.265 si tu tele lo admite |
| H.264+ / H.265+ / Smart Codec | Desactivado si ves cortes o la imagen tarda en salir |
| RTSP | Activado, puerto `554` |
| HTTP | Activado en el puerto `80` (Dahua e Hikvision). Solo se usa para leer los nombres de los canales |

Con 16 cámaras, mejor la tele o el reproductor por cable de red que por wifi. Si el dispositivo es modesto y va a tirones, usa la cuadrícula de 4 u 8.

## Seguridad

- **Crea un usuario solo para la tele**, no uses el administrador. Con permiso para ver en directo es suficiente.
- **No abras los puertos de las cámaras a Internet.** Para verlas desde fuera de casa, usa una VPN.
- Las cámaras y sus contraseñas se guardan **cifradas** en el dispositivo (AES-256, con la clave en el almacén seguro de Android).
- Puedes poner un **PIN de 4 a 8 cifras** desde la lista de cámaras. Se vuelve a pedir tras más de un minuto fuera de la app y se bloquea un tiempo después de 5 fallos.
- La app no permite capturas de pantalla, para proteger la imagen de las cámaras.
- El vídeo RTSP viaja sin cifrar por la red local, como es habitual en estos equipos.

## Solución de problemas

| Qué ves | Qué hacer |
|---|---|
| **Sin señal** con un 401 | Usuario o contraseña incorrectos. Muchos equipos se bloquean unos minutos tras varios fallos: espera antes de volver a probar |
| **Sin señal** con un 404 | El canal no existe o la URL está mal. Pruébala en VLC |
| **Sin señal** con un error de conexión o de tiempo | Comprueba que la cámara está encendida, en la misma red y con la misma IP |
| **Sin señal** con un error de decodificación | Cambia el códec de ese flujo a H.264 o baja la resolución |
| Se ve en la cuadrícula, pero no a pantalla completa | Es el flujo principal: pásalo a H.264 o baja su resolución |
| Se ve a pantalla completa, pero no en la cuadrícula | Activa el flujo secundario en la cámara |
| **BUSCAR** no encuentra nada | Comprueba que los tres primeros números de la red son los tuyos y que no estás en una wifi de invitados. También puedes escribir la IP a mano |
| Error al guardar una cámara ONVIF | Comprueba que ONVIF está activado, el puerto y el usuario ONVIF |

## Limitaciones

- No graba ni reproduce grabaciones: solo muestra vídeo en directo.
- No tiene eventos, avisos ni control PTZ.
- Los nombres de los canales Dahua e Hikvision se leen por el puerto HTTP `80`. Si el tuyo es otro, el vídeo funciona igual y se usa el nombre que pongas en la app.
- Cada tele puede con un número máximo de vídeos a la vez. Depende del modelo.
- El vídeo siempre va por TCP.

## Licencia

Copyright © Fonsi. Proyecto de uso privado. Incluye software de terceros con sus propias licencias: consulta [NOTICE](NOTICE).

TV VMS es un proyecto independiente, sin relación con Dahua, Hikvision ni ONVIF.
