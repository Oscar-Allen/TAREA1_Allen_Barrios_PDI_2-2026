package pdi.tarea1.model.analytics

import pdi.tarea1.model.image.ImagenMatriz
import kotlin.test.Test
import kotlin.test.assertEquals

class AnalizadorHistogramaTest {

    @Test
    fun `calcularHistograma cuenta frecuencias exactas por canal, luminancia y conserva invariante de area`() {
        // Matriz sintética 2×2 (4 píxeles)
        val img = ImagenMatriz(ancho = 2, alto = 2)

        // (0,0): Rojo puro (255, 0, 0) -> lum = round(0.299 * 255) = round(76.245) = 76
        img.asignarArgb(0, 0, (0xFF shl 24) or (255 shl 16) or (0 shl 8) or 0)
        // (0,1): Verde puro (0, 255, 0) -> lum = round(0.587 * 255) = round(149.685) = 150
        img.asignarArgb(0, 1, (0xFF shl 24) or (0 shl 16) or (255 shl 8) or 0)
        // (1,0): Azul puro (0, 0, 255) -> lum = round(0.114 * 255) = round(29.07) = 29
        img.asignarArgb(1, 0, (0xFF shl 24) or (0 shl 16) or (0 shl 8) or 255)
        // (1,1): Gris neutro (100, 100, 100) -> lum = round(100.0) = 100
        img.asignarArgb(1, 1, (0xFF shl 24) or (100 shl 16) or (100 shl 8) or 100)

        val hist = AnalizadorHistograma.calcularHistograma(img)

        // 1. Invariante fundamental: la suma de cada histograma debe ser igual a W * H = 4
        assertEquals(4, hist.canalR.sum())
        assertEquals(4, hist.canalG.sum())
        assertEquals(4, hist.canalB.sum())
        assertEquals(4, hist.luminancia.sum())

        // 2. Verificación exacta de cubetas por canal
        assertEquals(2, hist.canalR[0])
        assertEquals(1, hist.canalR[100])
        assertEquals(1, hist.canalR[255])

        assertEquals(2, hist.canalG[0])
        assertEquals(1, hist.canalG[100])
        assertEquals(1, hist.canalG[255])

        assertEquals(2, hist.canalB[0])
        assertEquals(1, hist.canalB[100])
        assertEquals(1, hist.canalB[255])

        // 3. Verificación perceptual de Luminancia Y = 0.299R + 0.587G + 0.114B
        assertEquals(1, hist.luminancia[76])
        assertEquals(1, hist.luminancia[150])
        assertEquals(1, hist.luminancia[29])
        assertEquals(1, hist.luminancia[100])
    }
}
