package pdi.tarea1.model.layers

import pdi.tarea1.model.image.ImagenMatriz

/**
 * Catálogo de modos de fusión oficiales de la especificación W3C Compositing and Blending Level 1.
 * Las fórmulas matemáticas serán implementadas en el motor de composición (Req. 17).
 */
enum class ModoFusionW3C(val etiqueta: String) {
    NORMAL("Normal (Obligatorio)"),
    MULTIPLY("Multiplicar (Multiply)"),
    SCREEN("Trama (Screen)"),
    OVERLAY("Superponer (Overlay)"),
    DARKEN("Oscurecer (Darken)"),
    LIGHTEN("Aclarar (Lighten)"),
    DIFFERENCE("Diferencia (Difference)"),
    EXCLUSION("Exclusión (Exclusion)"),
    HARD_LIGHT("Luz Fuerte (Hard Light)"),
    SOFT_LIGHT("Luz Suave (Soft Light)");

    override fun toString(): String = etiqueta
}

/**
 * Estado estructural de una capa dentro de la pila no destructiva (Req. 17).
 * El diseño definitivo de caché, transformaciones (dx, dy, escala) y composición se co-diseñará en el Modelo.
 */
data class CapaDocumento(
    val id: Long,
    val nombre: String,
    val visible: Boolean = true,
    val opacidad: Double = 1.0,
    val modoFusion: ModoFusionW3C = ModoFusionW3C.NORMAL,
    val dx: Int = 0,
    val dy: Int = 0,
    val escala: Double = 1.0,
    val imagenBase: ImagenMatriz
)
