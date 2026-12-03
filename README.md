# FotosBX+

App de Android que muestra las fotos de [JSONPlaceholder](https://jsonplaceholder.typicode.com/) (`/photos`) en una lista y permite abrir cada una en su página de detalle. Está hecha con Kotlin y Jetpack Compose.

## Capturas

| Lista | Eliminar y deshacer | Detalle | Zoom | Descargar |
|:---:|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/lista.jpg" width="160" alt="Lista de fotos"> | <img src="docs/screenshots/eliminar.jpg" width="160" alt="Foto deslizada para eliminar, con la opción de deshacer"> | <img src="docs/screenshots/detalle.jpg" width="160" alt="Detalle de una foto"> | <img src="docs/screenshots/zoom.jpg" width="160" alt="Detalle con zoom"> | <img src="docs/screenshots/descargar.jpg" width="160" alt="Aviso de descarga de la imagen"> |

## Funcionalidad solicitada

- **Lista:** muestra todas las fotos, con el título a la izquierda y la imagen a la derecha, redondeada y con borde.
- **Detalle:** muestra la imagen original, sin borde ni esquinas redondeadas y ajustada al tamaño, con el título debajo a la misma anchura.
- **Regresar:** vuelve a la lista en la misma posición.

## Funcionalidades extra

**En la lista**

- Carga por páginas: pide más fotos conforme se baja, en lugar de traer las 5,000 de una vez.
- Deslizar hacia abajo para actualizar.
- Deslizar una foto a la izquierda para eliminarla, con 5 segundos para deshacer.
- Contador con el total de fotos.

**En el detalle**

- Zoom con doble toque o con dos dedos, y arrastre para recorrer la imagen.
- Descargar la imagen a la galería.
- Compartir la foto con otras apps.

**En toda la app**

- Mensajes de error según el problema (sin conexión, servidor, no encontrado), con opción de reintentar.
- Modo oscuro y colores del sistema en Android 12 o superior.
- Acción de eliminar disponible para lectores de pantalla.

## Arquitectura

El proyecto usa **Clean Architecture** para separar responsabilidades y **MVI** para manejar el estado de las pantallas.

### Capas

| Capa | Responsabilidad | Ejemplos |
|---|---|---|
| `domain` | Reglas de la app. No depende de Android. | `Photo`, `ObtainPhotosUseCase`, `PhotosRepositoryContract` |
| `data` | Decide de dónde salen los datos. | `PhotosRepository`, `PhotosDataSourceContract` |
| `framework` | Todo lo que depende de Android o de librerías. | Retrofit, Hilt, reducers, pantallas de Compose |

Las capas se comunican por medio de interfaces (`...Contract`), así que cada una se puede cambiar o probar por separado.

### Flujo de una acción

```text
Pantalla -> ViewModel -> Reducer -> UseCase -> Repository -> DataSource -> API
    ^                       |
    +---- State / Effect ---+
```

1. La pantalla avisa al `ViewModel` lo que hizo el usuario.
2. El `ViewModel` lo envía al `Reducer` como un **Event**.
3. El `Reducer` llama al caso de uso y produce un nuevo **State**, que la pantalla dibuja.
4. Lo que ocurre una sola vez, como navegar o mostrar un mensaje, se envía como **Effect**.

### Carpetas

```text
com.carlosmonjaraz.fotosbx
├── core
│   ├── arch            Clases base: Reducer, BaseViewModel, UseCase, Mapper
│   ├── navigation      Rutas y navegación
│   ├── network         Retrofit y conversión de errores
│   ├── shared/photos   Datos y casos de uso de fotos, usados por ambas pantallas
│   └── ui              Tema y componentes reutilizables
└── modules/photos
    ├── list            Pantalla de lista
    └── detail          Pantalla de detalle
```

## Tecnologías

| Uso | Librería |
|---|---|
| Interfaz | Jetpack Compose, Material 3, Navigation Compose |
| Asincronía | Coroutines y Flow |
| Red | Retrofit, OkHttp, Gson |
| Imágenes | Coil |
| Inyección de dependencias | Hilt |
| Pruebas | JUnit, MockK, Turbine, MockWebServer |

## Decisiones técnicas

- **Eliminar:** JSONPlaceholder responde que eliminó la foto, pero no la borra de verdad. Por eso la app recuerda en memoria las eliminadas para no volver a mostrarlas, y reaparecen al abrirla de nuevo.
- **Deshacer:** la petición de eliminar se envía cuando terminan los 5 segundos. Si la app se cierra antes, la foto no se elimina.
- **Descargar:** usa `DownloadManager`, el servicio de Android, que continúa la descarga aunque se cierre la app. Solo pide permiso de almacenamiento en Android 9 o anterior.

## Cómo ejecutarla

Requiere Android Studio con JDK 17 o superior y un dispositivo o emulador con Android 7.0 (API 24) o superior.

1. Abrir la carpeta del proyecto en Android Studio.
2. Esperar a que termine la sincronización de Gradle.
3. Ejecutar la configuración `app`.

No necesita claves ni configuración adicional.

## Pruebas

El proyecto tiene 119 pruebas unitarias. Cubren casos de uso, repositorio, fuentes de datos, conversión de errores, reducers y el cálculo del zoom.

```bash
./gradlew testDebugUnitTest
```
