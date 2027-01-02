package pdi.tarea1.model.tonal

import pdi.tarea1.model.image.ImagenMatriz
import kotlin.math.roundToInt

object MotorTonal {

    /**
     * Req. 04 y Req. 06: Construye la LUT de 256 niveles para brillo y contraste.
     */
    fun generarLutBrilloContraste(brillo: Int, contraste: Double): IntArray {
        // TODO: Tu implementación aquí (para cada v en 0..255)
        val tabla = IntArray(256)
        for (x in 0..255){
            // notar que, si se quiere modificar solo el contraste, brillo = 0
            // análogamente, si se quiere modificar solo el brillo, contraste = 1
            tabla[x] = (contraste * x + brillo).roundToInt().coerceIn(0, 255)
        }
        return tabla;
    }

    /**
     aplica cualquier LUT[0..255] sobre R, G y B conservando Alpha,
     * retornando una NUEVA ImagenMatriz sin alterar la original.
     */
    fun aplicarLut(imagen: ImagenMatriz, lut: IntArray): ImagenMatriz {
        val R : ImagenMatriz = ImagenMatriz(imagen.ancho, imagen.alto)
        for(i in 0..imagen.alto-1){
            for(j in 0..imagen.ancho-1){
                val id : Int = R.ancho * i + j
                val p = imagen.pixelesArgb[id]
                val a = (p ushr 24) and 0xFF
                val r = lut[(p ushr 16) and 0xFF]
                val g = lut[(p ushr 8)  and 0xFF]
                val b = lut[p and 0xFF]
                R.pixelesArgb[id] = (a shl 24) or (r shl 16) or (g shl 8) or b
            }
        }
        return R
    }
}