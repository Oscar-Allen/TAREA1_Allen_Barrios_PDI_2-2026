# Tarea #1 — Procesamiento Digital de Imágenes (6232)

**Universidad Central de Venezuela**  
Facultad de Ciencias · Escuela de Computación  
Semestre 2-2026 · **Fecha límite de entrega:** `13/01/2027 — 11:59:59 am (GMT-4)`

---

## 1. Integrantes del Equipo

| Nombre | Cédula | Correo |
| :--- | :--- | :--- |
| **Oscar Allen** | *(por completar)* | oscaraac1410@gmail.com |
| **José Barrios** | *(por completar)* | *Jose.perrote9@gmail.com* |

---

## 2. Objetivos del Proyecto

### Objetivo General
Diseñar, implementar y verificar desde cero una aplicación de escritorio en **Kotlin y JavaFX (JDK 21 LTS)** para la carga, análisis, procesamiento no destructivo multicapa y almacenamiento óptimo de imágenes digitales en formatos **BMP, PNG y Netpbm ASCII (`P1`, `P2`, `P3`)**, aplicando una arquitectura **MVC estricta** y algoritmos matriciales propios.

### Objetivos Específicos
1. **Pureza Algorítmica Matricial:** Implementar todas las transformaciones puntuales, estadísticas, geométricas, espaciales (convoluciones y filtros no lineales) y de composición de capas operando directamente sobre estructuras matriciales propias, sin librerías externas ni atajos del framework gráfico.
2. **Desacoplamiento Arquitectónico (MVC):** Garantizar que la capa `model` tenga **cero dependencias de `javafx.*`**, permitiendo verificar matemáticamente cada algoritmo mediante pruebas unitarias automatizadas (JUnit 5) con matrices sintéticas pequeñas.
3. **Edición No Destructiva por Capas:** Construir un motor de composición basado en una pila jerárquica de capas con desplazamiento `(dx, dy)`, escalado independiente, visibilidad, opacidad `α ∈ [0, 1]`, al menos **5 modos de fusión oficiales W3C/Adobe** y acoplamiento (`flatten`).
4. **Almacenamiento con Mínimo Desperdicio de Bits:** Clasificar dinámicamente la imagen resultante (binaria `1 bpp`, escala de grises `8 bpp`, color) para escribir archivos `BMP`, `PNG` y `Netpbm` (`P1`/`P2`/`P3`) empleando la menor profundidad de bits por píxel posible sin pérdida de información.
5. **Documentación Continua de Ingeniería:** Mantener documentadas en tiempo real todas las decisiones matemáticas, casos borde y criterios de diseño para evitar deuda documental al cierre del proyecto y mantener sincronizado el `README.txt` exigido para la entrega final.

---

## 3. Restricciones Innegociables de la Cátedra

- **Stack exclusivo:** Kotlin + JavaFX 21 + biblioteca estándar de JDK 21 (Eclipse Temurin) sobre Gradle (`build.gradle.kts`). **Prohibido** OpenCV o librerías de terceros para procesamiento de imágenes.
- **Prohibición absoluta de atajos gráficos/geométricos:** No está permitido resolver zoom, rotaciones, espejos, filtros o convoluciones mediante utilidades ya construidas (`ImageView.scaleX/Y`, `ImageView.rotate`, `AffineTransform`, `BufferedImageOp`, `ConvolveOp`, etc.). Incluso el escalado por capa del sistema multicapa debe ejecutarse con nuestro propio algoritmo de remuestreo.
- **Modalidad en Pareja:** Es **obligatorio** implementar y declarar explícitamente al menos **tres (3)** de los cinco requerimientos avanzados/opcionales (`18` al `22`), además de los `17` requerimientos obligatorios.
- **Entregable limpio:** El archivo `.zip` final (`Tarea1-<CI1>-<NombreApellido1>-<CI2>-<NombreApellido2>.zip`) contendrá únicamente el proyecto limpio y el archivo `README.txt` con todas las aclaratorias técnicas.

---

## 4. Arquitectura MVC y Organización de Paquetes

```text
src/
├── main/
│   ├── kotlin/pdi/tarea1/
│   │   ├── MainApp.kt                      # Punto de entrada JavaFX (1360x840 Dark Studio)
│   │   ├── model/                          # PROHIBIDO importar javafx.* aquí (verificado por JUnit)
│   │   │   ├── ContratoMotorPDI.kt         # Interfaz maestra MotorPDI (Req. 01-22) + MotorPDIStub
│   │   │   ├── image/ImagenMatriz.kt       # Buffer ARGB fila-mayor inmutable/clonable + InfoImagen DTO
│   │   │   ├── layers/ContratosCapas.kt    # CapaDocumento y catálogo ModoFusionW3C
│   │   │   ├── tonal/LUT.kt                # MotorTonal: aplicarLut universal O(W·H) y Brillo/Contraste (Req. 06)
│   │   │   ├── analytics/histograma.kt     # AnalizadorHistograma: frecuencias R, G, B y Luminancia (Req. 05)
│   │   │   ├── geometry/                   # [Por implementar] Zoom (NN, Bilineal, [Bicúbico]), Rotaciones 90°, Espejos
│   │   │   ├── spatial/                    # [Por implementar] Convolución 1x2..7x7, Filtros, Bordes, Gradiente, Perfilado
│   │   │   └── io/                         # [Por implementar] BMP, PNG, Netpbm ASCII (P1/P2/P3) mínimo bpp [+ RLE]
│   │   ├── view/                           # Estación visual JavaFX desacoplada
│   │   │   ├── VentanaEstudioFX.kt         # Layout raíz BorderPane, menús, toolbar y barra de estado (Req. 02)
│   │   │   ├── VisorLienzoFX.kt            # Renderizador 1:1 WritableImage + damero alfa + guía interactiva Req. 15
│   │   │   ├── PanelHerramientasPDIFX.kt   # Controles de Tono/Color, Geometría, Grilla Kernel 1x2..7x7 y Lógicas
│   │   │   ├── PanelAnaliticaFX.kt         # Gráficos LineChart: Histograma, Curva Tonal en vivo y Perfil de Línea
│   │   │   └── PanelCapasFX.kt             # Pila visual de capas, visibilidad (👁), opacidad α, W3C y (dx, dy, escala)
│   │   └── controller/
│   │       └── ControladorEstudioFX.kt     # Orquestación asíncrona (hilo trabajador + Platform.runLater)
│   └── resources/styles/
│       └── studio-dark.css                 # Hoja de estilos oscura tipo estudio profesional
└── test/
    └── kotlin/pdi/tarea1/model/
        ├── ArquitecturaMVCSanityTest.kt    # Guardia automatizada anti-JavaFX/atajos en model + clonación de matriz
        ├── tonal/MotorTonalTest.kt         # Pruebas unitarias de LUT, saturación [0,255] y preservación de Alpha
        └── analytics/AnalizadorHistogramaTest.kt # Pruebas de invariante ΣH[v]=W·H y luminancia perceptual
```

---

## 5. Roadmap de Implementación por Etapas (Hitos)

El desarrollo se divide en **7 etapas incrementales** diseñadas para que ambos integrantes puedan trabajar en paralelo sobre paquetes desacoplados sin conflictos de `merge`, dejando un colchón de 48 horas antes de la fecha límite (`13/01/2027`).

---

### Etapa 0 — Nivelación Teórica, Acuerdos de Equipo y Esqueleto Base
*Sugerido: 20/12/2026 – 23/12/2026*

- **Objetivo General:** Consolidar los fundamentos matemáticos de los Temas 1 al 4, acordar en pareja los **≥ 3 requerimientos opcionales** y dejar compilando el esqueleto Gradle + Kotlin + JavaFX + JUnit 5.
- **Objetivos Específicos:**
  1. Repasar representación matricial, operaciones puntuales/histogramas (Tema 2), convolución espacial/bordes (Tema 3) y mapeo inverso/interpolación (Tema 4).
  2. Definir en equipo los **3 opcionales** a implementar *(propuesta recomendada por alta sinergia y limpieza: **Req. 18** Gamma/Log + **Req. 19** Kernel Arbitrario + **Req. 21** Compresión RLE Netpbm o **Req. 22** Operaciones Lógicas/Máscaras)*.
  3. Definir los **≥ 5 Modos de Fusión W3C** a implementar *(ej.: Normal [obligatorio], Multiplicar, Trama/Screen, Superponer/Overlay, Diferencia, Oscurecer/Aclarar)*.
  4. Inicializar el proyecto Gradle (`JDK 21`, `JavaFX 21`, `JUnit 5`), estructura de paquetes MVC, ventana base con renderizado por `WritableImage`/`PixelWriter` y estructura `MatrizImagen` inmutable/clonable.
- **Criterio de Cierre (DoD):** `./gradlew test` y `./gradlew run` ejecutan en verde en las máquinas de ambos integrantes; selección de opcionales documentada en este README.

---

### Etapa 1 — Subsistema de Archivos Sin Desperdicio de Bits e Información de Imagen
*Sugerido: 24/12/2026 – 27/12/2026*  
*Cubre: **Req. 02, Req. 16** (+ **Req. 21 RLE** si se selecciona)*

- **Objetivo General:** Garantizar la lectura y escritura exacta de imágenes en `BMP`, `PNG` y `Netpbm ASCII` con detección automática de profundidad mínima de bits, junto al cálculo de metadatos reales de la imagen.
- **Objetivos Específicos:**
  1. **Parser y Writer Netpbm ASCII (Req. 16):** Soportar lectura (ignorando comentarios `#` y saltos arbitrarios de espacio) y escritura de `P1` (binario `1 bpp`), `P2` (grises `8 bpp`) y `P3` (RGB `24 bpp`).
  2. **Clasificador de Mínimo Desperdicio de Bits (Req. 16):** Analizar cualquier matriz antes de exportar para determinar si es estrictamente binaria (`1 bpp`), escala de grises `R == G == B` (`8 bpp`) o color (`24/32 bpp`, evaluando paleta indexada cuando aplique), generando cabeceras/modelos de color `BMP` y `PNG` acordes a esa profundidad mínima.
  3. **Módulo de Información de Imagen (Req. 02):** Calcular dimensiones (`ancho × alto`), profundidad efectiva de bits por píxel (`bpp`) y conteo exacto en $O(W \cdot H)$ del número de colores únicos presentes.
  4. *(Si se elige Req. 21)* Diseñar especificación sin pérdidas `.rle` para Netpbm con carga y guardado verificables por pruebas *round-trip* (`imagen == cargar(guardarRLE(imagen))`).
- **División en Paralelo Sugerida:**
  - *Frente A:* Netpbm ASCII (`P1/P2/P3`) + Compresión `.rle` (si aplica).
  - *Frente B:* Guardado/carga mínimo `bpp` en `BMP`/`PNG` + Analizador de metadatos (Req. 02).
- **Criterio de Cierre (DoD):** Tests unitarios verifican que una imagen RGB convertida a grises pesa y reporta `8 bpp` en cabecera al guardarse en BMP/PNG/PGM, y una umbralizada reporta `1 bpp` (BMP/PNG/PBM).

---

### Etapa 2 — Arquitectura Multicapa No Destructiva y Modos de Fusión W3C
*Sugerido: 28/12/2026 – 31/12/2026*  
*Cubre: **Req. 17** (núcleo arquitectónico del editor)*

- **Objetivo General:** Construir la pila ordenada de capas sobre un lienzo común para que todas las operaciones posteriores actúen limpiamente sobre la `capaActiva` sin alterar el resto de la composición.
- **Objetivos Específicos:**
  1. **Gestión de Pila de Capas:** Crear capa desde archivo, crear lienzo vacío, duplicar capa, eliminar, renombrar, reordenar jerarquía (subir/bajar) y alternar visibilidad (`👁`).
  2. **Posicionamiento por Capa:** Soportar desplazamiento independiente `(dx, dy)` y factor de escala por capa respecto al sistema de coordenadas del lienzo común (recortando o respetando límites fuera del lienzo sin desbordamientos de índice).
  3. **Composición Alfa y Modos de Fusión Oficiales W3C:** Implementar ecuaciones exactas de composición `α ∈ [0, 1]` (*alpha compositing*) junto con al menos **5 modos de fusión** de la especificación W3C Compositing and Blending Level 1 (incluyendo *Normal*).
  4. **Acoplamiento (`Flatten`):** Aplanar todas las capas visibles en orden inferior $\rightarrow$ superior hacia una única `MatrizImagen` lista para exportación (Req. 16).
  5. **Panel Visual de Capas (JavaFX):** Integrar `ListView` personalizado de capas, controles de opacidad, selector de modo de fusión y coordenadas `(dx, dy, escala)`.
- **Criterio de Cierre (DoD):** Tests numéricos exactos contra las fórmulas W3C y verificación visual con 3+ capas superpuestas con distintas opacidades y desplazamientos.

---

### Etapa 3 — Operaciones Puntuales, LUTs y Analítica Visual en Tiempo Real
*Sugerido: 01/01/2027 – 03/01/2027*  
*Cubre: **Req. 01, 03, 04, 05, 06, 07, 15** (+ **Req. 18 Gamma/Log** y/o **Req. 22 Lógicas** si se seleccionan)*

- **Objetivo General:** Implementar todas las transformaciones globales de intensidad/color apoyadas en *Look-Up Tables* (`IntArray(256)`) de tiempo constante por píxel y conectarlas a los gráficos analíticos de la interfaz.
- **Objetivos Específicos:**
  1. **Conversiones de Color (Req. 01):** Conversión a escala de grises (luminancia ponderada) y a escala monocromática de cualquier color escogido por el usuario.
  2. **Transformaciones por LUT y Previsualización No Destructiva (Req. 03, 04, 06, 07 [+ 18]):**
     - Negativo (`255 - v`).
     - Brillo y contraste con saturación controlada en `[0, 255]`.
     - Umbralización sencilla (binaria `1 bpp` lógica) y umbralización múltiple ($k$ umbrales / cuantización por tramos).
     - *(Opcional 18)* Corrección Gamma ($s = c \cdot r^\gamma$) y Logarítmica ($s = c \cdot \log(1 + r)$).
     - **Curva Tonal Interactiva (Req. 04):** Graficar en tiempo real la función de transferencia `T[0..255]` mientras el usuario mueve cualquiera de los controles anteriores antes de confirmar sobre la capa activa.
  3. **Histograma y Curva de Perfil (Req. 05, 15):**
     - Cálculo de frecuencias por canal / intensidad y despliegue gráfico.
     - Extracción y gráfica del perfil de intensidades a lo largo de una línea seleccionada sobre la imagen.
  4. *(Si se elige Req. 22)* Operaciones bit a bit (`AND`, `OR`, `XOR`, `NOT`, `NAND`, `NOR`) y enmascaramiento binario con criterio explícito ante diferencias de dimensiones.
- **División en Paralelo Sugerida:**
  - *Frente A:* Motor de LUTs (Req. 01, 03, 06, 07, 18) + Curva Tonal (Req. 04).
  - *Frente B:* Histograma (Req. 05) + Curva de Perfil de Línea (Req. 15) (+ Req. 22 si aplica).
- **Criterio de Cierre (DoD):** Ninguna transformación desborda `[0, 255]`; mover sliders actualiza la curva tonal fluidamente sin degradar acumulativamente la capa original.

---

### Etapa 4 — Transformaciones Geométricas e Interpolación Espacial
*Sugerido: 04/01/2027 – 06/01/2027*  
*Cubre: **Req. 08, Req. 09**, integración de escala en **Req. 17** (+ **Req. 20 Zoom Avanzado** si se selecciona)*

- **Objetivo General:** Implementar mediante **mapeo inverso** las operaciones de escalado y rotación ortogonal/espejos sin artefactos de píxeles vacíos ni uso de librerías geométricas.
- **Objetivos Específicos:**
  1. **Zoom con Mapeo Inverso (Req. 08):** Acercamiento (*zoom-in*) y alejamiento (*zoom-out*) seleccionando entre **Vecino Más Próximo** e **Interpolación Bilineal**, conectándolo también al factor de escala individual de cada capa (Req. 17).
  2. **Rotaciones Exactas y Reflejos (Req. 09):** Rotaciones en múltiplos de 90° (`±90°`, `180°`, `270°`) hacia cualquier dirección (intercambiando `ancho ↔ alto` cuando corresponda) y espejos horizontal y vertical.
  3. *(Si se elige Req. 20)* Interpolación **Bicúbica** (vecindad `4×4`) para *zoom-in* y **Supermuestreo uniforme en rejilla** (o prefiltrado pasabajos) para evitar *aliasing* en *zoom-out*.
- **Criterio de Cierre (DoD):** Tests de invariantes geométricos (4 rotaciones de 90° = identidad; doble espejo H o V = identidad; interpolación bilineal sobre rampa lineal reproduce valores exactos).

---

### Etapa 5 — Motor General de Convolución (`1×2`..`7×7`), Filtros, Bordes y Perfilado
*Sugerido: 07/01/2027 – 10/01/2027*  
*Cubre: **Req. 10, 11, 12, 13, 14** (+ **Req. 19 Kernel Arbitrario** si se selecciona)*

- **Objetivo General:** Construir un motor espacial general capaz de operar con cualquier dimensión rectangular de vecindad desde `2×1` o `1×2` hasta `7×7`, soportando suavizado lineal/no lineal, detección de bordes, gradiente y realce (perfilado).
- **Objetivos Específicos:**
  1. **Motor de Vecindad Rectangular y Pivote Formal (Req. 14):**
     - Aceptar cualquier combinación `filas × columnas` en `[1..7] × [1..7]` con `filas * columnas >= 2`.
     - Definir y documentar matemáticamente la posición del **ancla/pivote** para dimensiones pares (ej. `2×1`, `2×2`, `4×3`, `6×6`) y la política de tratamiento de bordes de imagen (ej. replicación de borde / *clamp-to-edge* para evitar marcos oscuros artificiales).
  2. **Filtros de Suavizado (Req. 10):**
     - **Promedio** (normalizado para `F × C`).
     - **Gaussiano** (generación analítica discreta 2D $G(u, v)$ normalizada para cualquier `F × C` permitido).
     - **Mediana** (filtro de orden no lineal sobre la ventana `F × C`).
  3. **Operadores Diferenciales, Gradiente y Perfilado (Req. 11, 12, 13):**
     - Operadores **Roberts**, **Prewitt** y **Sobel** ($G_x, G_y$).
     - **Cálculo del Gradiente (Req. 12):** Magnitud $\sqrt{G_x^2 + G_y^2}$ (y/o aproximación documentada) con normalización/clamp a `[0, 255]`.
     - **Operador de Perfilado / Sharpening (Req. 13):** Realce de altas frecuencias (Laplaciano / *unsharp masking*) parametrizable en tamaño de kernel.
  4. *(Si se elige Req. 19)* **Kernel Arbitrario:** Grilla dinámica interactiva `F × C` en JavaFX para ingresar pesos arbitrarios (con opción de normalización/offset para suavizado, perfilado o bordes).
- **División en Paralelo Sugerida:**
  - *Frente A:* Motor de convolución `1×2`..`7×7` (Req. 14) + Promedio, Gaussiano, Mediana (Req. 10) + Kernel Arbitrario (Req. 19).
  - *Frente B:* Sobel, Prewitt, Roberts (Req. 11) + Gradiente (Req. 12) + Perfilado (Req. 13).
- **Criterio de Cierre (DoD):** Pruebas sobre imágenes impulso (Delta de Kronecker) y escalones sintéticos verifican respuesta exacta del kernel, conservación de brillo medio en suavizados y ausencia de `IndexOutOfBoundsException` en kernels `2×1`, `1×2` y `7×7`.

---

### Etapa 6 — Auditoría Integral, Rendimiento, `README.txt` y Empaquetado Final
*Sugerido: 11/01/2027 – 12/01/2027 (Colchón de seguridad antes del 13/01/2027 11:59 am)*

- **Objetivo General:** Validar de punta a punta los 17 requerimientos obligatorios + ≥ 3 opcionales, auditar concurrencia en imágenes grandes y generar el entregable oficial impecable.
- **Objetivos Específicos:**
  1. Verificar que operaciones costosas (mediana `7×7` o convolución en imágenes grandes) corran fuera del *JavaFX Application Thread* sin congelar la ventana.
  2. Auditar ausencia total de atajos prohibidos y ausencia de `javafx.*` dentro de `model/`.
  3. Exportar y revisar el archivo oficial **`README.txt`** en la raíz del proyecto con: integrantes, modos de fusión W3C escogidos y sus fórmulas, requerimientos opcionales implementados y todos los criterios técnicos exigidos.
  4. Generar y probar en limpio (descomprimiendo en otra carpeta) el archivo `Tarea1-<CI1>-OscarAllen-<CI2>-<NombreBarrios>.zip` verificando que no incluya binarios basura, carpetas ocultas ni notas internas.

---

## 6. Checklist Maestro de Requerimientos

### Requerimientos Obligatorios (`01` – `17`)
- [ ] **01.** Conversión a escala de grises y a escala de algún color escogido por el usuario.
- [ ] **02.** Mostrar información sobre la imagen: dimensiones, bits por píxel y número de colores únicos.
- [ ] **03.** Negativo de la imagen.
- [ ] **04.** Despliegue de la curva tonal.
- [x] **05.** Cálculo y despliegue del histograma de la imagen. *(Conteo multicanal R, G, B y Luminancia en $O(W \cdot H)$)*
- [x] **06.** Modificación del brillo y contraste. *(Implementado por LUT con previsualización no destructiva en vivo)*
- [ ] **07.** Umbralización de la imagen (sencilla y múltiple).
- [ ] **08.** Zoom (acercamiento y alejamiento) con Vecino Más Próximo e Interpolación Bilineal.
- [ ] **09.** Rotación en múltiplos de ángulo recto hacia cualquier dirección y espejos verticales/horizontales.
- [ ] **10.** Filtro del promedio, mediana y Gaussiano.
- [ ] **11.** Operadores de bordes Sobel, Roberts y Prewitt.
- [ ] **12.** Cálculo del gradiente.
- [ ] **13.** Operador de perfilado.
- [ ] **14.** Especificación en interfaz del tamaño del kernel desde `2×1` ó `1×2` hasta `7×7`.
- [ ] **15.** Mostrar la curva de perfil de una línea de la imagen.
- [ ] **16.** Salvar imagen con el menor desperdicio posible de bits por píxel en `BMP`/`PNG` y `Netpbm` ASCII (`PPM`/`PGM`/`PBM`).
- [ ] **17.** Sistema de composición no destructiva por capas (`dx, dy`, escala, visibilidad, orden, `flatten`, opacidad `α ∈ [0, 1]` y ≥ 5 modos de fusión W3C incluyendo *Normal*).

### Requerimientos Avanzados / Opcionales (`18` – `22`) — *Elegir mínimo 3*
- [ ] **18.** Corrección Gamma ($s = c \cdot r^\gamma$) y Logarítmica ($s = c \cdot \log(1 + r)$) con curva tonal en tiempo real. *(Recomendado #1)*
- [ ] **19.** Aplicar un kernel de tamaño y valores arbitrarios con interfaz práctica de asignación. *(Recomendado #2)*
- [ ] **20.** Escalado avanzado: Interpolación Bicúbica (`4×4`) para *zoom-in* y Supermuestreo uniforme en rejilla para *zoom-out*.
- [ ] **21.** Compresión RLE sin pérdidas de imágenes Netpbm (`.rle`, guardado y carga propia). *(Recomendado #3A)*
- [ ] **22.** Operaciones lógicas bit a bit (`AND`, `OR`, `XOR`, etc.) y enmascaramiento binario píxel a píxel. *(Recomendado #3B)*

---

## 7. Protocolo de Trabajo en Equipo (Git & Documentación)

1. **Regla de Documentación Viva:** Ningún requerimiento se considera terminado hasta que su criterio matemático, casos borde y modo de uso queden registrados en la sección técnica de este documento (y sincronizados con `README.txt`).
2. **Ramas / Commits limpios:** Trabajar preferiblemente por ramas cortas de funcionalidad (`feat/io-netpbm`, `feat/layers-w3c`, `feat/tonal-lut`, `feat/spatial-kernels`) e integrar a `main` únicamente cuando `./gradlew test` pase en verde.
3. **Sección de Especificaciones Técnicas Implementadas:** Se mantiene actualizada en la sección 9 de este documento con cada commit.

---

## 8. Guía Paso a Paso de Instalación, Compilación y Ejecución

### Requisitos Previos
- **JDK 21 LTS** (se recomienda **Eclipse Temurin 21**). *No utilices JDK 25/26+ no-LTS para evitar incompatibilidades con el bytecode de Gradle/Kotlin/JavaFX 21.*
- **No es necesario instalar Gradle ni JavaFX manualmente:** el repositorio incluye **Gradle Wrapper (`9.8.0`)**, el cual descarga automáticamente Kotlin `2.1.21`, JavaFX `21.0.6` (para tu sistema operativo) y JUnit 5 en la primera sincronización.

---

### Opción A — Levantar la aplicación desde IntelliJ IDEA (Recomendado)

1. **Clonar o descomprimir el proyecto:**
   ```bash
   git clone https://github.com/Oscar-Allen/TAREA1_Allen_Barrios_PDI_2-2026.git
   ```
   *(Para la entrega final en `.zip`, basta con descomprimir el archivo en cualquier carpeta).*
2. **Abrir en IntelliJ IDEA:**
   - Ir a **`File` $\rightarrow$ `Open...`** y seleccionar la carpeta raíz del proyecto (la que contiene `build.gradle.kts`).
   - Esperar a que termine la barra inferior de sincronización inicial de Gradle (*Importing Gradle Project*).
3. **Verificar que IntelliJ use JDK 21 (solo la primera vez):**
   - **`File` $\rightarrow$ `Project Structure...`** (`Ctrl+Alt+Shift+S`) $\rightarrow$ sección **`Project`** $\rightarrow$ verificar que **`SDK`** sea **`21`** *(si no tienes JDK 21 instalado, haz clic en `SDK` $\rightarrow$ `Download JDK...` $\rightarrow$ `Version: 21`, `Vendor: Eclipse Temurin (AdoptOpenJDK HotSpot)` $\rightarrow$ `Download`)*.
   - **`File` $\rightarrow$ `Settings...`** (`Ctrl+Alt+S`) $\rightarrow$ **`Build, Execution, Deployment` $\rightarrow$ `Build Tools` $\rightarrow$ `Gradle`** $\rightarrow$ verificar que **`Gradle JVM`** esté en **`Project SDK (21)`** (o `temurin-21`).
4. **Ejecutar la interfaz gráfica (dos formas equivalentes):**
   - **Forma 1 (recomendada por Gradle):** Abrir la pestaña lateral derecha **Gradle** (ícono del elefante) $\rightarrow$ desplegar **`tarea1-pdi` $\rightarrow$ `Tasks` $\rightarrow$ `application`** $\rightarrow$ hacer doble clic en **`run`**.
   - **Forma 2 (directo desde el código):** Abrir `src/main/kotlin/pdi/tarea1/MainApp.kt` y pulsar el botón verde **`▶`** junto a `fun main()`.

---

### Opción B — Levantar la aplicación desde Terminal (sin abrir el IDE)

1. Abrir una terminal (**PowerShell** en Windows, o **Bash/Zsh** en Linux/macOS) y ubicarse en la raíz del proyecto:
   ```powershell
   cd ruta\al\proyecto
   ```
2. **Asegurar que `JAVA_HOME` apunte a JDK 21** *(solo necesario si `java -version` no está configurado globalmente en el `PATH` del sistema)*:
   - **En Windows (PowerShell)** — por ejemplo, usando el JDK descargado por IntelliJ en `.jdks`:
     ```powershell
     # Puedes listar tus JDKs instalados con: dir "$HOME\.jdks"
     $env:JAVA_HOME = "$HOME\.jdks\temurin-21.0.13.1"
     ```
   - **En Linux / macOS:**
     ```bash
     export JAVA_HOME=/ruta/a/tu/jdk-21
     ```
3. **Levantar la interfaz gráfica JavaFX:**
   - **Windows (PowerShell / CMD):**
     ```powershell
     .\gradlew.bat run
     ```
   - **Linux / macOS:**
     ```bash
     ./gradlew run
     ```
4. **Ejecutar la suite de pruebas unitarias y guardia arquitectónica MVC (JUnit 5):**
   - **Windows:**
     ```powershell
     .\gradlew.bat test
     ```
   - **Linux / macOS:**
     ```bash
     ./gradlew test
     ```

---

### Solución Rápida de Problemas Frecuentes
- **`ERROR: JAVA_HOME is not set and no 'java' command could be found`:** Ocurre al correr `gradlew` por consola si Windows no tiene variables de entorno de Java configuradas. Ejecuta primero `$env:JAVA_HOME = "$HOME\.jdks\<tu-carpeta-temurin-21>"` en esa ventana de PowerShell (ver paso B.2) o ejecútalo directamente desde el panel de Gradle en IntelliJ IDEA (paso A.4).
- **Mensaje en consola `ADVERTENCIA: Unsupported JavaFX configuration: classes were loaded from 'unnamed module'`:** Es un aviso informativo normal de JavaFX cuando se lanza directamente desde el botón `▶` de `MainApp.kt` vía *classpath*; no afecta ninguna funcionalidad. Al ejecutar mediante la tarea Gradle `run` (`.\gradlew.bat run`) se carga por *module-path* limpio.

---

## 9. Especificaciones Técnicas Implementadas (Bitácora Viva)

### [Etapa 0] Estación Gráfica JavaFX, Contratos MVC y Guardia Arquitectónica
- **Renderizado Puro 1:1 (`VisorLienzoFX`):** El despliegue visual transfiere el arreglo lineal `IntArray` (`ARGB` de 32 bits en orden fila-mayor `fila * ancho + col`) directamente hacia un `WritableImage` usando `PixelWriter.setPixels(...)` sin aplicar escalados ni rotaciones del grafo de escena (`ImageView.scaleX/Y` y `ImageView.rotate` permanecen intactos). Incluye un lienzo inferior de damero para evidenciar transparencia `α` y una capa superior vectorial no destructiva exclusivamente para guías interactivas (trazado de segmento para **Curva de Perfil — Req. 15** e inspección de píxeles `(x, y) -> RGBA`).
- **Validación Dinámica de Kernels (`PanelHerramientasPDIFX` — Req. 14 y Opc. 19):** La interfaz construye dinámicamente la matriz editable de coeficientes para cualquier combinación `filas × columnas` en `[1..7] × [1..7]`, impidiendo la selección inválida `1×1` (mínimo `2×1` vertical o `1×2` horizontal) y resaltando visualmente la celda pivote sugerida `((filas - 1) / 2, (cols - 1) / 2)`.
- **Concurrencia en Interfaz (`ControladorEstudioFX`):** Todas las invocaciones hacia `MotorPDI` se despachan mediante un `ExecutorService` dedicado en segundo plano (`pdi-worker-thread`) y publican resultados sobre el hilo visual con `Platform.runLater`, evitando bloqueos de ventana en imágenes de alta resolución.
- **Guardia Automatizada MVC (`ArquitecturaMVCSanityTest`):** Prueba unitaria en JUnit 5 que inspecciona estáticamente todo el código fuente bajo `src/main/kotlin/pdi/tarea1/model` y falla la compilación si detecta cualquier importación de `javafx.*` o clases prohibidas (`AffineTransform`, `ConvolveOp`, `BufferedImageOp`).

### [Etapa 3 — Avance] Motor Universal de Look-Up Tables (`LUT.kt`) y Brillo/Contraste (Req. 04 y Req. 06)
- **Motor Universal `MotorTonal.aplicarLut` (`model/tonal/LUT.kt`):** Evalúa en $O(W \cdot H)$ cualquier función puntual precomputada en un `IntArray(256)` sobre una nueva `ImagenMatriz` independiente (preservando inmutabilidad de la capa original). Extrae canales mediante desplazamientos lógicos sin signo (`ushr 24/16/8` y máscara `0xFF`), traduce únicamente los canales cromáticos `(R, G, B)` a través de `lut[v]` y preserva intacto el canal de opacidad `Alpha`.
- **Transformación Lineal de Brillo y Contraste (`MotorTonal.generarLutBrilloContraste` — Req. 06):** Construye la tabla de transferencia tonal de 256 entradas según la formulación lineal de la cátedra:
  $$s = T(r) = \text{clamp}\big(\text{round}(b \cdot r + a),\; 0,\; 255\big)$$
  donde $b \in \mathbb{R}_{>0}$ controla la pendiente (contraste) y $a \in [-255, 255]$ controla la traslación tonal (brillo), con punto neutro en $(b = 1.0,\; a = 0)$.
- **Previsualización No Destructiva y Curva Tonal en Tiempo Real (Req. 04):** Al desplazar los controles deslizantes de brillo o contraste, el controlador recalcula la `LUT` de 256 niveles, actualiza instantáneamente la gráfica de **Curva Tonal** $s = T(r)$ y proyecta la previsualización partiendo siempre de la `imagenBase` original de la capa activa, evitando pérdida acumulativa por saturación hasta que el usuario confirma la operación.
- **Cálculo de Histograma Multicanal y Luminancia (`AnalizadorHistograma` — Req. 05):** Calcula en una única pasada $O(W \cdot H)$ los cuatro arreglos de distribución de frecuencias en `[0..255]` (`R`, `G`, `B` y luminancia perceptual $Y = \text{clamp}(\text{round}(0.299R + 0.587G + 0.114B), 0, 255)$), satisfaciendo el invariante estadístico $\sum_{v=0}^{255} H_c[v] = W \cdot H$ y actualizándose dinámicamente durante las transformaciones tonales.
