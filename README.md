# Tarea #1 — Procesamiento Digital de Imágenes (6232)

**Universidad Central de Venezuela**  
Facultad de Ciencias · Escuela de Computación  
Semestre 2-2026

---

## Integrantes

| Nombre | Cédula | Correo |
| :--- | :--- | :--- |
| Oscar Allen | *(por completar)* | oscaraac1410@gmail.com |
| *(Integrante 2 — por completar)* | *(por completar)* | *(por completar)* |

---

## Stack Tecnológico y Restricciones de Diseño

- **Lenguaje y Runtime:** Kotlin sobre JVM (Eclipse Temurin JDK 21 LTS).
- **Interfaz Gráfica:** JavaFX 21 (sin librerías externas de procesamiento de imágenes).
- **Construcción:** Gradle (Kotlin DSL — `build.gradle.kts`).
- **Algoritmia Propia:** Todos los algoritmos de procesamiento digital de imágenes (operaciones puntuales, histogramas, transformaciones geométricas, interpolaciones, convoluciones espaciales, detección de bordes, composición por capas, modos de fusión e I/O sin desperdicio de bits) son implementados desde cero sobre estructuras matriciales propias, sin emplear utilidades preconstruidas (`ImageView.scale/rotate`, `AffineTransform`, `BufferedImageOp`, `ConvolveOp`, OpenCV, etc.).

---

## Arquitectura del Sistema (MVC Estricto)

> *Esta sección se actualiza incrementalmente con cada módulo implementado.*

- **`model`** *(0% dependencias de `javafx.*`, 100% verificable mediante pruebas unitarias)*:
  - Representación matricial de imágenes, metadatos y análisis (`bpp`, colores únicos, histogramas, perfiles de línea).
  - Pila no destructiva de capas, opacidad `α ∈ [0, 1]`, transformaciones por capa (`dx`, `dy`, `escala`), modos de fusión W3C y acoplamiento (`flatten`).
  - Motores de operaciones puntuales (LUTs), transformaciones geométricas y convolución espacial general (`2×1` / `1×2` hasta `7×7`).
  - Lectura y escritura en formatos `BMP`, `PNG` y `Netpbm` ASCII (`P1`, `P2`, `P3`) con mínimo desperdicio de bits por píxel.
- **`view`**:
  - Componentes visuales en JavaFX / FXML / CSS (lienzo multicapa, gráficas de histograma, curva tonal y perfil de línea, inspector de kernels y panel de capas).
- **`controller`**:
  - Orquestación de eventos de usuario, ejecución asíncrona para no bloquear el hilo de interfaz y sincronización entre `model` y `view`.

---

## Estado de Requerimientos

### Requerimientos Obligatorios (01 – 17)

- [ ] **01.** Conversión a escala de grises y a escala de un color escogido por el usuario.
- [ ] **02.** Información de la imagen: dimensiones, bits por píxel y número de colores únicos.
- [ ] **03.** Negativo de la imagen.
- [ ] **04.** Despliegue de la curva tonal.
- [ ] **05.** Cálculo y despliegue del histograma de la imagen.
- [ ] **06.** Modificación del brillo y contraste.
- [ ] **07.** Umbralización sencilla y múltiple.
- [ ] **08.** Zoom (acercamiento y alejamiento) con Vecino Más Próximo e Interpolación Bilineal.
- [ ] **09.** Rotación en múltiplos de 90° en cualquier dirección y espejos vertical/horizontal.
- [ ] **10.** Filtros de promedio, mediana y Gaussiano.
- [ ] **11.** Operadores de bordes: Sobel, Roberts y Prewitt.
- [ ] **12.** Cálculo del gradiente.
- [ ] **13.** Operador de perfilado.
- [ ] **14.** Especificación dinámica del tamaño de kernel desde `2×1` o `1×2` hasta `7×7`.
- [ ] **15.** Curva de perfil de una línea de la imagen.
- [ ] **16.** Guardado con mínimo desperdicio de información por píxel en `BMP`, `PNG` y `Netpbm` ASCII (`P1`, `P2`, `P3`).
- [ ] **17.** Sistema no destructivo de composición por capas, transformaciones `(dx, dy, escala)`, acoplamiento (`flatten`), opacidad `α ∈ [0, 1]` y al menos 5 modos de fusión oficiales W3C/Adobe (incluyendo *Normal*).

### Requerimientos Avanzados / Opcionales (Modalidad en Pareja: mínimo 3 de 5)

> *Selección definitiva por confirmar con el equipo (se reflejará aquí y en `README.txt`).*

- [ ] **18.** Transformaciones no lineales de intensidad (Gamma y Logarítmica) con curva tonal en tiempo real.
- [ ] **19.** Aplicación de kernel de tamaño y valores arbitrarios.
- [ ] **20.** Escalado avanzado: Interpolación Bicúbica (`4×4`) y Supermuestreo en rejilla.
- [ ] **21.** Compresión RLE sin pérdidas para Netpbm (`.rle`, guardado y carga).
- [ ] **22.** Operaciones lógicas bit a bit (`AND`, `OR`, `XOR`, etc.) y enmascaramiento binario.

---

## Decisiones Técnicas y Criterios Matemáticos Documentados

> *Se irá completando conforme se implemente cada hito (y se sincronizará con `README.txt` para la entrega oficial):*
> - Modos de fusión W3C implementados y sus ecuaciones.
> - Convención de pivote/ancla para kernels rectangulares y de dimensiones pares (`2×1`, `1×2`..`7×7`) y política de bordes.
> - Política de detección automática de profundidad mínima de bits (`1 bpp`, `8 bpp`, `24/32 bpp`) al exportar.
> - Criterios adicionales de requerimientos opcionales seleccionados.

---

## Compilación y Ejecución

*(Se añadirá el comando exacto `./gradlew run` y `./gradlew test` al inicializar el wrapper de Gradle en el Hito 0).*
