# Jappon

Aplicación Android para practicar lectura y escritura de japonés, construida con **Kotlin**, **Jetpack Compose**, **Material 3** y arquitectura **MVVM**.

## Pantallas actuales

- **Inicio (`Home`)**: menú principal en paleta crema moderna con dos cards clickeables: **Leer** y **Dibujar**.
- **Leer (`Read`)**: flashcard central con animación de giro 3D (`Kanji` / `Hiragana` como placeholders por ahora) y botón **Siguiente** que aparece tras el primer tap.
- **Dibujar (`Draw`)**: pantalla placeholder lista para implementar.

## Arquitectura y tecnologías

- **UI**: Jetpack Compose + Material 3 (con soporte para modo claro crema y modo oscuro cálido).
- **Arquitectura**: MVVM con flujo unidireccional de datos (UDF).
  - `StateFlow` + `collectAsStateWithLifecycle()`
  - `ViewModel` + `SavedStateHandle` para conservar el estado ante rotación y muerte de proceso
- **Navegación**: gestionada por `MainViewModel` con transiciones `AnimatedContent` y `BackHandler`.

### Estructura principal

```text
app/src/main/java/com/example/jappon/
├── MainActivity.kt
└── ui/
    ├── MainUiState.kt
    ├── MainViewModel.kt
    ├── screens/
    │   ├── home/
    │   │   ├── HomeScreen.kt
    │   │   ├── HomeUiState.kt
    │   │   └── HomeViewModel.kt
    │   ├── read/
    │   │   ├── ReadScreen.kt
    │   │   ├── ReadUiState.kt
    │   │   └── ReadViewModel.kt
    │   └── PlaceholderScreen.kt
    └── theme/
        ├── Color.kt
        ├── Theme.kt
        └── Type.kt
```

## Requisitos

- Android Studio reciente con soporte para Gradle 9.6 / AGP 9.5
- JDK 25 (configurado mediante Gradle Daemon JVM toolchain)
- Android SDK API 37 (`minSdk 24`, `targetSdk 37`)

## Cómo compilar y ejecutar

1. Cloná el repositorio:
   ```bash
   git clone <url-del-repositorio>
   cd Jappon
   ```
2. Abrí la carpeta en Android Studio y dejá que sincronice Gradle.
3. Ejecutá la app en un emulador o dispositivo físico, o compilá desde terminal:
   ```bash
   ./gradlew :app:assembleDebug
   ```

## Historial de cambios

Consultá [CHANGELOG.md](CHANGELOG.md) para ver el detalle de cada versión.
