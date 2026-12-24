package pdi.tarea1.model.image

/**
 * Contenedor matricial base del Modelo (0% dependencias de JavaFX).
 * Almacena píxeles empaquetados en formato ARGB de 32 bits en orden fila-mayor:
 * índice = fila * ancho + columna.
 */
class ImagenMatriz(
    val ancho: Int,
    val alto: Int,
    val pixelesArgb: IntArray = IntArray(ancho * alto)
) {
    init {
        require(ancho > 0 && alto > 0) { "Las dimensiones deben ser positivas: ${ancho}x${alto}" }
        require(pixelesArgb.size == ancho * alto) {
            "El buffer (${pixelesArgb.size}) no coincide con ancho*alto (${ancho * alto})"
        }
    }

    fun obtenerArgb(fila: Int, col: Int): Int = pixelesArgb[fila * ancho + col]

    fun asignarArgb(fila: Int, col: Int, argb: Int) {
        pixelesArgb[fila * ancho + col] = argb
    }

    fun copiar(): ImagenMatriz = ImagenMatriz(ancho, alto, pixelesArgb.copyOf())

    companion object {
        /**
         * Lienzo vacío uniforme para inicializar capas nuevas en la interfaz.
         */
        fun crearLienzoUniforme(ancho: Int, alto: Int, argbFondo: Int = 0x00000000): ImagenMatriz {
            val datos = IntArray(ancho * alto) { argbFondo }
            return ImagenMatriz(ancho, alto, datos)
        }

        /**
         * Patrón visual de prueba exclusivamente para verificar el renderizador de la UI
         * mientras el subsistema de carga de archivos (Req. 16) está pendiente.
         */
        fun crearPatronDemoUI(ancho: Int = 640, alto: Int = 420): ImagenMatriz {
            val datos = IntArray(ancho * alto)
            for (f in 0 until alto) {
                for (c in 0 until ancho) {
                    val r = (c * 255) / ancho.coerceAtLeast(1)
                    val g = (f * 255) / alto.coerceAtLeast(1)
                    val b = ((c + f) * 127) / (ancho + alto).coerceAtLeast(1)
                    val borde = f == 0 || f == alto - 1 || c == 0 || c == ancho - 1
                    datos[f * ancho + c] = if (borde) {
                        (0xFF shl 24) or (220 shl 16) or (220 shl 8) or 230
                    } else {
                        (0xFF shl 24) or (r shl 16) or (g shl 8) or b
                    }
                }
            }
            return ImagenMatriz(ancho, alto, datos)
        }
    }
}

/**
 * DTO de metadatos de imagen para la barra de estado e inspector (Req. 02).
 */
data class InfoImagen(
    val ancho: Int,
    val alto: Int,
    val bitsPorPixelMinimo: Int,
    val coloresUnicos: Int,
    val resumenFormatoOptimo: String
)
