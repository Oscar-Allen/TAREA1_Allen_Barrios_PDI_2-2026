package pdi.tarea1.model.tonal

import pdi.tarea1.model.image.ImagenMatriz
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotSame

class MotorTonalTest {

    @Test
    fun `generarLutBrilloContraste en parametros neutros produce la identidad exacta`() {
        val lut = MotorTonal.generarLutBrilloContraste(brillo = 0, contraste = 1.0)
        assertEquals(256, lut.size)
        for (v in 0..255) {
            assertEquals(v, lut[v], "En modo neutro lut[$v] debe ser $v")
        }
    }

    @Test
    fun `generarLutBrilloContraste satura correctamente en 0 y 255 y redondea decimales`() {
        val lut = MotorTonal.generarLutBrilloContraste(brillo = -20, contraste = 1.5)
        // Para v = 10 -> 1.5 * 10 - 20 = -5 -> saturado a 0
        assertEquals(0, lut[10])
        // Para v = 23 -> 1.5 * 23 - 20 = 14.5 -> roundToInt() = 15
        assertEquals(15, lut[23])
        // Para v = 200 -> 1.5 * 200 - 20 = 280 -> saturado a 255
        assertEquals(255, lut[200])
    }

    @Test
    fun `aplicarLut transforma canales RGB, preserva Alpha intacto y no muta la matriz original`() {
        val original = ImagenMatriz(ancho = 3, alto = 2)
        // Píxeles sintéticos con distintos niveles de Alpha (0x00, 0x80, 0xFF)
        val p00 = (0xFF shl 24) or (10 shl 16) or (100 shl 8) or 250
        val p01 = (0x80 shl 24) or (0 shl 16) or (128 shl 8) or 255
        val p12 = (0x00 shl 24) or (50 shl 16) or (60 shl 8) or 70

        original.asignarArgb(0, 0, p00)
        original.asignarArgb(0, 1, p01)
        original.asignarArgb(1, 2, p12)

        // LUT de prueba: inversión (255 - v) para verificar que Alpha NO se invierte
        val lutInversion = IntArray(256) { 255 - it }
        val resultado = MotorTonal.aplicarLut(original, lutInversion)

        // 1. Inmutabilidad de la entrada
        assertNotSame(original.pixelesArgb, resultado.pixelesArgb)
        assertEquals(p00, original.obtenerArgb(0, 0))
        assertEquals(p01, original.obtenerArgb(0, 1))
        assertEquals(p12, original.obtenerArgb(1, 2))

        // 2. Preservación de Alpha + transformación exacta de R, G, B
        val esperado00 = (0xFF shl 24) or (245 shl 16) or (155 shl 8) or 5
        val esperado01 = (0x80 shl 24) or (255 shl 16) or (127 shl 8) or 0
        val esperado12 = (0x00 shl 24) or (205 shl 16) or (195 shl 8) or 185

        assertEquals(esperado00, resultado.obtenerArgb(0, 0))
        assertEquals(esperado01, resultado.obtenerArgb(0, 1))
        assertEquals(esperado12, resultado.obtenerArgb(1, 2))
    }
}
