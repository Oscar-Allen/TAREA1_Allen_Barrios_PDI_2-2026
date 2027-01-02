package pdi.tarea1.model.analytics

import pdi.tarea1.model.DatosHistograma
import pdi.tarea1.model.image.ImagenMatriz
import kotlin.math.roundToInt

object AnalizadorHistograma {

    /**
     * Req. 05: Calcula en una sola pasada O(W·H) las frecuencias [0..255]
     * de los canales R, G, B y Luminancia perceptual.
     */
    fun calcularHistograma(imagen: ImagenMatriz): DatosHistograma {
        val R = IntArray(256)
        val G = IntArray(256)
        val B = IntArray(256)
        val luminancia = IntArray(256)
        for(i in 0..imagen.alto-1){
            for(j in 0..imagen.ancho-1){
                val id : Int = imagen.ancho * i + j
                val p = imagen.pixelesArgb[id]
                val a = (p ushr 24) and 0xFF
                val r = (p ushr 16) and 0xFF
                R[r]++
                val g = (p ushr 8)  and 0xFF
                G[g]++
                val b = p and 0xFF
                B[b]++
                val lum = (0.299 * r + 0.587 * g + 0.114 * b).roundToInt().coerceIn(0, 255)
                luminancia[lum]++
            }
        }
        return DatosHistograma(R,G,B,luminancia)
    }
}