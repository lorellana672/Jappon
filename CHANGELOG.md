# Changelog

Todos los cambios notables de este proyecto se documentarán en este archivo.

El formato está basado en [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/)
y este proyecto adhiere a [Versionado Semántico](https://semver.org/lang/es/).

## [Sin publicar]

### Agregado
- **Lista de prueba de kanjis y capa de datos** para la pantalla **Leer**:
  - `app/src/main/assets/kanji_list.json` con 10 entradas iniciales (`kanji`, `furigana`, `book`, `lesson`).
  - `KanjiEntry` y `KanjiRepository` / `AssetsKanjiRepository` (carga en `Dispatchers.IO` con `org.json` y caché en memoria).
  - `ReadViewModel` conectado a `KanjiRepository` mediante `factory(context)` y avance circular con botón **Siguiente**.
  - Contador de progreso (`1 / 10`) en la barra superior de `ReadScreen` y estados de carga, lista vacía y error.
- **Lista real de 193 kanjis en formato TSV** (`app/src/main/assets/kanji_list.tsv`, ~3,7 KB raw / ~1,5 KB comprimido) en reemplazo del JSON placeholder.
- **Orden aleatorio por sesión en Leer**:
  - `ReadViewModel` mezcla la lista (`entries.shuffled()`) al iniciar y al completar cada vuelta sin repetir inmediatamente la última card vista.
  - `readSessionId` en `MainUiState` / `MainViewModel` para iniciar un nuevo mazo aleatorio al volver a entrar a **Leer** desde **Home**, conservando la card actual ante rotaciones de pantalla.
- **Pantalla de Dibujar (`Draw`)** en `ui/screens/draw/`:
  - `DrawScreen`, `DrawRoute`, `DrawUiState` y `DrawViewModel` reutilizando `KanjiRepository` (`kanji_list.tsv`) con orden aleatorio por sesión (`drawSessionId`).
  - Furigana mostrado por encima y fuera de la card central, con contador de progreso en la barra superior.
  - Lienzo de dibujo libre con el dedo dentro de la card (`DrawingCanvasCard`) con trazos suavizados (`quadraticTo`) y puntas redondeadas.
  - Botón **Pista** (secundario) que muestra/oculta el kanji como guía tenue dentro de la card con fuente autoajustable (`TextAutoSize.StepBased`) para aprovechar el máximo espacio legible (1 kanji hasta 5 caracteres).
  - Botón **Borrar** (`EraseHoldButton`) junto a **Pista**: tap corto deshace el último trazo continuo; mantener presionado 3 segundos muestra progreso, vibra y borra todo el dibujo.
  - Botón **Siguiente** (`8.dp` debajo de **Pista** y **Borrar**) que avanza al siguiente kanji al azar y limpia los trazos.
  - Previews para estado vacío, con pista y trazo, 1 kanji, 5 caracteres y modo oscuro.
- **Ícono oficial de la app**:
  - Ícono adaptativo (`mipmap-anydpi-v26/`) con fondo crema `#FFF7F3E8`, frente transparente (`drawable-nodpi/ic_launcher_foreground.png`) y capa monocromática para Android 13+ (`drawable-nodpi/ic_launcher_monochrome.png`).
  - Íconos legacy (`ic_launcher.png` e `ic_launcher_round.png`) con bordes anti-aliasing en `mdpi`, `hdpi`, `xhdpi`, `xxhdpi` y `xxxhdpi`.

### Mejorado
- **Rendimiento y tamaño**: `AssetsKanjiRepository` ahora lee y parsea en streaming con `useLines` + `indexOf('\t')` (sin `JSONArray`/`JSONObject` ni regex), y `KanjiEntry` se simplificó a `kanji` y `furigana`.
- **Calidad de datos**: se eliminaron 5 duplicados exactos (`学生`, `今週`, `今年`, `来週`, `来年`) y se corrigieron 10 errores de tipeo/kanji en la copia dentro de la app (`ちゅうごく`, `昼休み`/`ひるやすみ`, `がっこう`, `来月`/`らいげつ`, `じどうしゃ`, `おおきい`, `ふるい`, `上手`, `下手`, `歩いて`).
- **UX de la card en Leer**:
  - `FlippableReadCard` se envuelve en `key(currentEntry)` para mostrar siempre el frente (`kanji`) de la nueva card sin filtrar el furigana durante la animación de vuelta.
  - Padding horizontal de `24.dp`, `TextAlign.Center` y estilo `headlineLarge` en el reverso para lecturas largas como `まいとし/まいねん`.
  - El botón **Siguiente** ahora está siempre visible: antes del primer tap en la card se muestra transparente con borde y texto en `onSurfaceVariant`, y tras girar la card anima suavemente al estado relleno en `primary`.
- **Flujo `Revelar` → `Siguiente` en Dibujar**:
  - El botón principal inicia como **Revelar**; al tocarlo muestra el kanji en opacidad completa debajo de la card (en un espacio fijo de `64.dp` sin mover el lienzo) para compararlo con el dibujo y cambia a **Siguiente**.
  - Al tocar **Siguiente** avanza a otra card aleatoria limpiando trazos, pista y estado de revelado.
  - Se agregó `action_reveal` (`Revelar`) en `strings.xml` y el preview `DrawScreenRevealedPreview`.
- **Contraste y accesibilidad**: se ajustó `InkSecondary` de `#6B6257` a `#5F564C` para pasar WCAG AA en simulaciones de daltonismo (`Tritanopes` / `Tritanomaly`) sobre el contador de progreso.

### Corregido
- **Flash del kanji al avanzar de card en Dibujar**: se envolvió el `AnimatedVisibility` del kanji revelado en `key(uiState.currentIndex, currentEntry)` dentro de `DrawScreen` para evitar que el texto de la siguiente card se muestre brevemente durante la animación de salida (`fadeOut`) antes de pulsar **Revelar**.

### Eliminado
- `app/src/main/assets/kanji_list.json` (reemplazado por `kanji_list.tsv`).
- `PlaceholderScreen.kt` y `placeholder_coming_soon` (reemplazados por la implementación real de **Dibujar**).
- Íconos de plantilla por defecto (`drawable/ic_launcher_*.xml` y `mipmap-*/ic_launcher*.webp`).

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
