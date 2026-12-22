# Changelog

Todos los cambios notables de este proyecto se documentarán en este archivo.

El formato está basado en [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/)
y este proyecto adhiere a [Versionado Semántico](https://semver.org/lang/es/).

## [Sin publicar]

### Por hacer
- Implementar la pantalla de **Dibujar**.
- Reemplazar los placeholders de **Leer** con datos reales de kanji e hiragana.

## [0.1.0] - 2026-12-22

### Agregado
- **Tema crema moderno** en `Color.kt` y `Theme.kt`:
  - Paleta clara en tonos crema cálidos (`#F6F1E7` fondo, `#FFFCF7` superficies, `#DCD2C0` bordes, `#2B2620` texto principal y acento terracota `#A8462C`).
  - Paleta oscura cálida acorde (`#1B1814` fondo, `#26221D` superficies, `#F2ECE1` texto).
  - Desactivado `dynamicColor` por defecto en `JapponTheme` para preservar la identidad visual.
- **Pantalla inicial (`Home`)** en `ui/screens/home/`:
  - `HomeScreen`, `HomeRoute`, `HomeUiState` y `HomeViewModel`.
  - Dos cards clickeables centradas (**Leer** y **Dibujar**) con bordes redondeados de `24.dp`, borde sutil y elevación suave.
  - Previews en modo claro y oscuro.
- **Pantalla de Leer (`Read`)** en `ui/screens/read/`:
  - `ReadScreen`, `ReadRoute`, `ReadUiState` y `ReadViewModel`.
  - Card central clickeable con animación de giro 3D en el eje Y (450 ms) y contrarrotación del contenido trasero.
  - Placeholders iniciales: `Kanji` en el frente (`surface`) e `Hiragana` en el reverso (`surfaceVariant`).
  - La card se puede voltear todas las veces que se desee.
  - Botón **Siguiente** en la parte inferior que aparece animado (`AnimatedVisibility`) recién después del primer tap en la card, con ancho máximo de `320.dp` y sin desplazar la posición central de la card.
  - Previews del estado inicial, volteado y modo oscuro.
- **Arquitectura MVVM con flujo unidireccional de datos (UDF)**:
  - `MainUiState` y `MainViewModel` con `StateFlow` y `SavedStateHandle` para persistir la pantalla activa ante cambios de configuración y muerte de proceso.
  - Dependencias agregadas en `gradle/libs.versions.toml` y `app/build.gradle.kts`: `lifecycle-viewmodel-compose` y `lifecycle-runtime-compose` (`2.11.1`), actualizando `lifecycle-runtime-ktx` a `2.11.1`.
- **Navegación y recursos**:
  - Navegación con transición `AnimatedContent` (fade) y manejo del botón atrás con `BackHandler` en `MainActivity.kt`.
  - Pantalla placeholder temporal para **Dibujar** en `PlaceholderScreen.kt`.
  - Ícono vectorial de retroceso `ic_arrow_back.xml`.
  - Textos en español centralizados en `strings.xml`.
- **Preparación para GitHub**:
  - `README.md`, `CHANGELOG.md`, `.gitattributes`, `.gitignore` actualizado y workflow de CI en `.github/workflows/android-ci.yml`.

### Mejorado
- **Accesibilidad y contraste**: se ajustó `TerracottaPrimary` de `#C45B3E` a `#A8462C` para cumplir contraste WCAG AA con texto blanco (incluyendo simulaciones de daltonismo).
- **Diseño adaptativo**: se limitó el ancho máximo del botón **Siguiente** a `320.dp` para mantener consistencia en pantallas grandes, tablets y modo horizontal.

### Eliminado
- Pantalla placeholder temporal de `ReadScreen` en `PlaceholderScreen.kt` (reemplazada por la implementación en `ui/screens/read/`).
- Archivo inicial `ui/screens/HomeScreen.kt` (movido a `ui/screens/home/`).
