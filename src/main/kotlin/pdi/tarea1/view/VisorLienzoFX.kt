package pdi.tarea1.view

import javafx.geometry.Pos
import javafx.scene.canvas.Canvas
import javafx.scene.control.ScrollPane
import javafx.scene.image.ImageView
import javafx.scene.image.PixelFormat
import javafx.scene.image.WritableImage
import javafx.scene.layout.StackPane
import javafx.scene.paint.Color
import pdi.tarea1.model.image.ImagenMatriz
import kotlin.math.roundToInt

enum class HerramientaLienzo {
    INSPECCIONAR_PIXEL,
    MOVER_CAPA,
    TRAZAR_PERFIL_LINEA
}

/**
 * Visor central de píxeles puros (0% transformaciones de ImageView).
 * - Pinta un damero de transparencia debajo de la imagen.
 * - Transfiere directamente el IntArray ARGB del Modelo a un WritableImage 1:1 mediante PixelWriter.
 * - Gestiona una capa superior liviana (Canvas) exclusivamente para guías visuales (segmento de perfil Req. 15).
 */
class VisorLienzoFX : ScrollPane() {

    private val canvasDamero = Canvas(640.0, 420.0)
    private val imageView = ImageView().apply {
        isPreserveRatio = false
        isSmooth = false
    }
    private val canvasGuiaOverlay = Canvas(640.0, 420.0)

    private val contenedorCapasVista = StackPane(canvasDamero, imageView, canvasGuiaOverlay).apply {
        alignment = Pos.CENTER
    }
    private val marcoCentrado = StackPane(contenedorCapasVista).apply {
        alignment = Pos.CENTER
        style = "-fx-padding: 24;"
    }

    var herramientaActiva: HerramientaLienzo = HerramientaLienzo.INSPECCIONAR_PIXEL

    var alInspeccionarPixel: ((x: Int, y: Int, argb: Int) -> Unit)? = null
    var alDesplazarCapa: ((deltaX: Int, deltaY: Int) -> Unit)? = null
    var alDefinirLineaPerfil: ((x0: Int, y0: Int, x1: Int, y1: Int) -> Unit)? = null

    private var imagenActual: ImagenMatriz? = null
    private var writableActual: WritableImage? = null

    private var dragInicioX: Double = 0.0
    private var dragInicioY: Double = 0.0
    private var lineaPerfilActual: IntArray? = null

    init {
        styleClass.add("canvas-viewport")
        content = marcoCentrado
        isFitToWidth = true
        isFitToHeight = true
        configurarEventosRaton()
    }

    fun renderizarMatriz(matriz: ImagenMatriz) {
        imagenActual = matriz
        val w = matriz.ancho
        val h = matriz.alto

        val destino = writableActual?.takeIf {
            it.width.roundToInt() == w && it.height.roundToInt() == h
        } ?: WritableImage(w, h).also { nuevo ->
            writableActual = nuevo
            imageView.image = nuevo
        }

        destino.pixelWriter.setPixels(
            0,
            0,
            w,
            h,
            PixelFormat.getIntArgbInstance(),
            matriz.pixelesArgb,
            0,
            w
        )

        if (canvasDamero.width.roundToInt() != w || canvasDamero.height.roundToInt() != h) {
            canvasDamero.width = w.toDouble()
            canvasDamero.height = h.toDouble()
            canvasGuiaOverlay.width = w.toDouble()
            canvasGuiaOverlay.height = h.toDouble()
            dibujarDameroTransparencia(w, h)
        }
        redibujarOverlay()
    }

    fun actualizarGuiaLineaPerfil(x0: Int, y0: Int, x1: Int, y1: Int) {
        lineaPerfilActual = intArrayOf(x0, y0, x1, y1)
        redibujarOverlay()
    }

    fun limpiarGuiaLineaPerfil() {
        lineaPerfilActual = null
        redibujarOverlay()
    }

    private fun dibujarDameroTransparencia(ancho: Int, alto: Int) {
        val gc = canvasDamero.graphicsContext2D
        val celda = 12.0
        val claro = Color.web("#2b303b")
        val oscuro = Color.web("#1f232c")

        var y = 0.0
        var filaIdx = 0
        while (y < alto) {
            var x = 0.0
            var colIdx = 0
            while (x < ancho) {
                gc.fill = if ((filaIdx + colIdx) % 2 == 0) claro else oscuro
                val wRect = (ancho - x).coerceAtMost(celda)
                val hRect = (alto - y).coerceAtMost(celda)
                gc.fillRect(x, y, wRect, hRect)
                x += celda
                colIdx++
            }
            y += celda
            filaIdx++
        }
    }

    private fun redibujarOverlay() {
        val gc = canvasGuiaOverlay.graphicsContext2D
        gc.clearRect(0.0, 0.0, canvasGuiaOverlay.width, canvasGuiaOverlay.height)

        val seg = lineaPerfilActual ?: return
        gc.stroke = Color.web("#22d3ee")
        gc.lineWidth = 1.8
        gc.setLineDashes(6.0, 4.0)
        gc.strokeLine(seg[0].toDouble(), seg[1].toDouble(), seg[2].toDouble(), seg[3].toDouble())
        gc.setLineDashes()

        gc.fill = Color.web("#22d3ee")
        gc.fillOval(seg[0] - 3.0, seg[1] - 3.0, 6.0, 6.0)
        gc.fill = Color.web("#f59e0b")
        gc.fillOval(seg[2] - 3.0, seg[3] - 3.0, 6.0, 6.0)
    }

    private fun configurarEventosRaton() {
        canvasGuiaOverlay.setOnMouseMoved { ev ->
            val img = imagenActual ?: return@setOnMouseMoved
            val x = ev.x.toInt().coerceIn(0, img.ancho - 1)
            val y = ev.y.toInt().coerceIn(0, img.alto - 1)
            alInspeccionarPixel?.invoke(x, y, img.obtenerArgb(y, x))
        }

        canvasGuiaOverlay.setOnMousePressed { ev ->
            dragInicioX = ev.x
            dragInicioY = ev.y
            if (herramientaActiva == HerramientaLienzo.TRAZAR_PERFIL_LINEA) {
                val img = imagenActual ?: return@setOnMousePressed
                val x0 = ev.x.toInt().coerceIn(0, img.ancho - 1)
                val y0 = ev.y.toInt().coerceIn(0, img.alto - 1)
                actualizarGuiaLineaPerfil(x0, y0, x0, y0)
            }
        }

        canvasGuiaOverlay.setOnMouseDragged { ev ->
            val img = imagenActual ?: return@setOnMouseDragged
            when (herramientaActiva) {
                HerramientaLienzo.TRAZAR_PERFIL_LINEA -> {
                    val x0 = dragInicioX.toInt().coerceIn(0, img.ancho - 1)
                    val y0 = dragInicioY.toInt().coerceIn(0, img.alto - 1)
                    val x1 = ev.x.toInt().coerceIn(0, img.ancho - 1)
                    val y1 = ev.y.toInt().coerceIn(0, img.alto - 1)
                    actualizarGuiaLineaPerfil(x0, y0, x1, y1)
                }
                HerramientaLienzo.MOVER_CAPA -> {
                    val dx = (ev.x - dragInicioX).roundToInt()
                    val dy = (ev.y - dragInicioY).roundToInt()
                    if (dx != 0 || dy != 0) {
                        dragInicioX = ev.x
                        dragInicioY = ev.y
                        alDesplazarCapa?.invoke(dx, dy)
                    }
                }
                HerramientaLienzo.INSPECCIONAR_PIXEL -> {
                    val x = ev.x.toInt().coerceIn(0, img.ancho - 1)
                    val y = ev.y.toInt().coerceIn(0, img.alto - 1)
                    alInspeccionarPixel?.invoke(x, y, img.obtenerArgb(y, x))
                }
            }
        }

        canvasGuiaOverlay.setOnMouseReleased { ev ->
            val img = imagenActual ?: return@setOnMouseReleased
            if (herramientaActiva == HerramientaLienzo.TRAZAR_PERFIL_LINEA) {
                val x0 = dragInicioX.toInt().coerceIn(0, img.ancho - 1)
                val y0 = dragInicioY.toInt().coerceIn(0, img.alto - 1)
                val x1 = ev.x.toInt().coerceIn(0, img.ancho - 1)
                val y1 = ev.y.toInt().coerceIn(0, img.alto - 1)
                actualizarGuiaLineaPerfil(x0, y0, x1, y1)
                alDefinirLineaPerfil?.invoke(x0, y0, x1, y1)
            }
        }
    }
}
