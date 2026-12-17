# Veda

**Enfócate. Sin distracciones.**

Veda es una app para Android que bloquea las apps que te distraen. No tiene anuncios, cuentas ni servidores. Las estadísticas se calculan y se guardan solo en tu dispositivo.

![Resumen de Veda](docs/screenshots/resumen.png)

## Qué hace

- **Bloquea apps concretas.** Eliges cuáles proteger y puedes pausar el bloqueo de cada una.
- **Sesiones de foco.** Inicia una de 15, 25, 45 o 60 minutos. Durante la sesión se bloquea todo lo protegido, aunque haya un horario.
- **Horario de bloqueo.** Define desde y hasta qué hora, y qué días. Admite ventanas nocturnas, como 22:00 a 07:00.
- **Estadísticas locales.** Intentos bloqueados por día, minutos en foco, hora del día en que más cedes y ranking de apps. Se ven en periodos de 7 y 30 días.
- **Privacidad.** Todo vive en SQLite y SharedPreferences. La app no usa internet.

## Pantallas

| Inicio | Sesión de foco | Estadísticas |
|:--:|:--:|:--:|
| ![Inicio](docs/screenshots/inicio.png) | ![Sesión de foco](docs/screenshots/inicio-foco.png) | ![Estadísticas](docs/screenshots/estadisticas.png) |

| Apps | Ajustes | Horario |
|:--:|:--:|:--:|
| ![Apps](docs/screenshots/apps.png) | ![Ajustes](docs/screenshots/ajustes.png) | ![Horario](docs/screenshots/horario.png) |

| Pantalla de bloqueo | Estadísticas (detalle) |
|:--:|:--:|
| ![Bloqueo](docs/screenshots/bloqueo.png) | ![Estadísticas, detalle](docs/screenshots/estadisticas-2.png) |

## Cómo funciona

1. `BlockerService` es un **servicio de accesibilidad** que escucha los cambios de ventana (`TYPE_WINDOW_STATE_CHANGED`). Lee solo el nombre del paquete de la app en primer plano. No lee el contenido de la pantalla.
2. `Protection` decide si hay que bloquear: hay una sesión de foco activa, o el bloqueo está activado y el horario lo permite.
3. Si bloquea, registra el intento en SQLite, manda al usuario al inicio del celular y abre `BlockActivity` 250 ms después. Ese retraso evita que la acción de «inicio» tape la pantalla de bloqueo.

## Estructura

```
app/      Lógica y pantallas: servicio de bloqueo, almacenamiento, Inicio, Estadísticas, Apps, Ajustes
shared/   Sistema de diseño reutilizable: tema oscuro, componentes (Fk*) y gráficas
```

El módulo `:shared` contiene el tema, la tipografía (Manrope), la mascota y los componentes como `FkPanel`, `FkRing`, `FkBottomBar`, `FkSwitch` o `FkColumnChart`. No depende de la lógica de la app.

## Tecnologías

- Kotlin 2.2 y Jetpack Compose con Material 3, solo en modo oscuro
- [Vico](https://github.com/patrykandpatrick/vico) 2.1.3 para las gráficas
- SQLite para las estadísticas y SharedPreferences para los ajustes
- `minSdk` 26, `compileSdk` y `targetSdk` 35

## Compilar y ejecutar

Necesitas Android Studio o el SDK de Android, y JDK 17 o superior.

```sh
echo "sdk.dir=/ruta/a/tu/Android/sdk" > local.properties
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Después activa el servicio en **Ajustes → Accesibilidad → Veda**. Sin ese permiso la app no puede detectar qué app abres.

## Permisos

| Permiso | Para qué |
|---|---|
| Servicio de accesibilidad | Detectar la app en primer plano y mostrar la pantalla de bloqueo |
| `QUERY_ALL_PACKAGES` | Listar las apps instaladas en el selector |

## Limitaciones conocidas

- Se puede desactivar el servicio de accesibilidad desde los ajustes del sistema. Todavía no hay una fricción que lo dificulte.
- Las notificaciones solo abren los ajustes del sistema. La app aún no envía ninguna.

## Ideas siguientes

- Una pausa de unos segundos antes de poder desactivar el bloqueo
- Límites diarios por app
- Recordatorios de inicio y fin de sesión

## Versión

0.1.0
