package pdi.tarea1.model

import pdi.tarea1.model.image.ImagenMatriz
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotSame
import kotlin.test.assertTrue

class ArquitecturaMVCSanityTest {

    @Test
    fun `ImagenMatriz clona su buffer sin compartir memoria mutable`() {
        val original = ImagenMatriz(4, 3)
        original.asignarArgb(1, 2, 0xFF112233.toInt())

        val copia = original.copiar()
        assertNotSame(original.pixelesArgb, copia.pixelesArgb)
        assertEquals(0xFF112233.toInt(), copia.obtenerArgb(1, 2))

        copia.asignarArgb(1, 2, 0xFF998877.toInt())
        assertEquals(0xFF112233.toInt(), original.obtenerArgb(1, 2))
    }

    @Test
    fun `paquete model cumple separacion MVC estricta sin imports de JavaFX ni atajos prohibidos`() {
        val dirModelo = File("src/main/kotlin/pdi/tarea1/model")
        assertTrue(dirModelo.exists(), "Debe existir el directorio del paquete model")

        val archivosKotlin = dirModelo.walkTopDown().filter { it.isFile && it.extension == "kt" }.toList()
        assertTrue(archivosKotlin.isNotEmpty(), "Debe haber archivos fuente dentro de model")

        val tokensProhibidos = listOf(
            "import javafx.",
            "AffineTransform",
            "ConvolveOp",
            "BufferedImageOp"
        )

        for (archivo in archivosKotlin) {
            val texto = archivo.readText()
            for (prohibido in tokensProhibidos) {
                assertFalse(
                    texto.contains(prohibido),
                    "Violación arquitectónica en ${archivo.name}: contiene '$prohibido'"
                )
            }
        }
    }
}
