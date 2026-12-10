# ShotCheck

App Android con Jetpack Compose y Material 3, organizada por features y preparada
para crecer con MVVM + Clean Architecture.

## Stack

| Área | Tecnología |
| --- | --- |
| UI | Jetpack Compose + Material 3 (sin XML de pantallas) |
| Arquitectura | MVVM + Clean Architecture + SOLID, features aislados |
| Navegación | Navigation Compose |
| Estado | ViewModel + StateFlow (`UiState` inmutable + `collectAsStateWithLifecycle`) |
| Asincronía | Corrutinas de Kotlin |
| Red | Retrofit 3 + kotlinx.serialization + OkHttp 5 (interceptor de auth) |
| Sesión | DataStore detrás de `SessionManager` |
| DI | Hilt (KSP) |
| Persistencia | Room (SQLite) |
| Notificaciones | Firebase Cloud Messaging |
| Dependencias | Version Catalog (`gradle/libs.versions.toml`) |

Versiones principales: AGP 9.5.3, Gradle 9.6.0, Kotlin 2.2.10, KSP 2.3.15,
Hilt 2.61, Compose BOM 2026.02.01, Retrofit 3.0.0, OkHttp 5.2.3, Room 2.8.3,
DataStore 1.2.0, Navigation Compose 2.9.5, Firebase BOM 34.7.0.

> AGP 9 usa Kotlin integrado (built-in Kotlin). Por eso no se aplica el plugin
> `org.jetbrains.kotlin.android`; KSP 2.3.15 es la versión que soporta este modo.

## Estructura

```
com.shotcheck.app
├── ShotCheckApplication.kt      # @HiltAndroidApp
├── MainActivity.kt              # @AndroidEntryPoint, hospeda AppNavigation
├── core
│   ├── database                 # Room: ShotCheckDatabase, AppCacheEntity, AppCacheDao
│   ├── di                       # NetworkModule, DatabaseModule, SessionModule
│   ├── navigation               # AppRoute (rutas centralizadas)
│   ├── network                  # AuthInterceptor + api/AuthApiService
│   ├── notifications            # ShotCheckMessagingService (FCM, stub)
│   ├── session                  # SessionManager, LogoutViewModel
│   └── ui/components            # Componentes compartidos (campos, botones, scaffold)
├── features
│   ├── auth                     # Login, Registro y OTP
│   ├── events                   # Home y Agregar evento
│   └── equipment                # Listado y detalle de equipamiento
├── navigation                   # AppNavigation + AuthNavGraph + MainNavGraph
└── ui/theme                     # Tokens y tipografía
```

Cada feature usa la misma base de capas:

```
features/<feature>
├── data
│   ├── local                    # Room / DataStore del feature
│   ├── remote                   # DTOs y APIs Retrofit
│   └── repository               # Implementaciones de repositorio
├── di                           # Módulos Hilt del feature
├── domain
│   ├── model                    # Modelos de dominio
│   ├── repository               # Contratos de repositorio
│   └── usecase                  # Casos de uso
└── presentation
    ├── screen                   # Composables
    └── viewmodel                # ViewModels + UiState
```

## Infraestructura incluida

- **Hilt**: `ShotCheckApplication`, `MainActivity`, módulos de red, base de datos y sesión.
- **Red**: `OkHttpClient` con `AuthInterceptor`, `Retrofit` con conversor
  `kotlinx.serialization` y `Json` configurado.
- **Sesión**: `SessionManager` como abstracción; `DataStoreSessionManager` guarda el token.
- **Room**: base de datos con una entidad genérica de caché (`app_cache`) y su DAO.
  Los esquemas se exportan a `app/schemas/`.
- **Firebase**: dependencia de `firebase-messaging` y servicio FCM registrado en el manifest.

## Auth (Quién Soy)

Flujo completo implementado:

- `core/network/api/AuthApiService` con `POST /api/v1/auth/login`,
  `POST /api/v1/auth/register` y `POST /api/v1/auth/verify-otp`.
- DTOs 1:1 con `openapi.yaml` (`AuthResponse`, `VerifyOtpRequest`, etc.) y
  `ErrorResponseDto` para errores HTTP.
- `AuthRepository` + `LoginUseCase`, `RegisterUseCase` y `VerifyOtpUseCase`.
- `AuthRepositoryImpl` guarda el access token en `SessionManager` (DataStore).
- `AuthInterceptor` inyecta `Authorization: Bearer <token>` en cada petición y,
  ante un 401 con sesión activa, limpia el token y redirige al Login.
- **Login**: email, contraseña con toggle de visibilidad y navegación directa a Home.
- **Registro**: selector ADMIN/MEMBER, email, contraseña, checkbox de términos,
  validaciones del spec, enlace a Términos y Condiciones y navegación a OTP.
- **OTP**: código de 6 dígitos, validación real contra el backend y reenvío visual
  (el contrato OpenAPI no expone endpoint de reenvío).
- **Términos y Condiciones**: pantalla estructurada con títulos y viñetas.

## Eventos

- `HomeScreen`: header `#303030`, búsqueda, botón Agregar y tarjetas de evento
  colapsables con semáforo rojo/amarillo/verde (`#EF4444`, `#F0D400`, `#22C55E`).
- `HomeViewModel`: `StateFlow` con búsqueda, lista y eventos expandidos. Los datos
  se sincronizan desde el backend con `EventApiService` →
  `EventRemoteDataSource` → `EventRepositoryImpl`.
- `AddEventScreen`: nombre, fecha, hora, tipo de equipamiento y notas; al guardar
  el evento se envía con `POST /api/v1/events` y aparece en Home.

## Equipamiento

- `EquipmentScreen`: header `#5F5F66`, búsqueda y tarjetas con imagen placeholder,
  nombre, grupo, cantidad y estado.
- `EquipmentDetailScreen`: imagen grande con paginación, información del equipo,
  renombrar (diálogo) y eliminar (confirmación destructiva `#EC221F`).
- `EquipmentViewModel` y `EquipmentDetailViewModel` manejan todo el estado visual.
- Datos reales mediante `EquipmentApiService` → `EquipmentRemoteDataSource` →
  `EquipmentRepositoryImpl` (GET, POST, PUT y DELETE del contrato).

## Navegación

- Rutas centralizadas en `core/navigation/AppRoute`.
- `AppNavigation` compone dos grafos: `AuthNavGraph` y `MainNavGraph`.
- Flujo: Login → Home, Login → Registro → Términos / OTP → Home,
  Home → Agregar evento, Home ↔ Equipamiento → Detalle.
- El menú hamburguesa abre un drawer con Eventos, Equipamiento y Cerrar sesión
  (el Figma no define BottomNavigationBar).

## Diseño

Tema dark-only con los tokens del `ShotCheck-specs.md`: `#121212`, `#1E1E1E`,
`#303030`, `#5F5F66`, `#A1A1AA`, `#3B82F6`, `#EF4444`, `#F0D400`, `#22C55E`,
`#EC221F` y tipografía Inter (Regular/SemiBold/Bold).

> El título del Login y el logo de cabecera están marcados como `[POR CONFIRMAR]`
> en `ShotCheck-specs.md`; se usó "Iniciar sesión" y un monograma provisional.

## Compilar

```powershell
.\gradlew.bat :app:assembleDebug
```

## Pendientes para los siguientes pasos

1. La URL base está configurada para el emulador (`http://10.0.2.2:8080/`).
   Cambiarla en `app/build.gradle.kts` para dispositivo físico o backend desplegado.
2. Agregar `app/google-services.json` (el plugin de Google Services se aplica
   automáticamente cuando el archivo existe).
3. Implementar el endpoint de reenvío de OTP (no existe en `openapi.yaml`).
4. Implementar el modal de recuperación de contraseña del Figma.
5. Agregar carga real de imágenes (Coil) para las tarjetas y el detalle.
6. Agregar entidades, DAOs y migraciones de Room por feature.
