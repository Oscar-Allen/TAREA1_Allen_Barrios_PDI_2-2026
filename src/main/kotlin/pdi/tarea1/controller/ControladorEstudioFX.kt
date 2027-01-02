package pdi.tarea1.controller

import javafx.application.Platform
import javafx.scene.control.TextInputDialog
import javafx.stage.FileChooser
import javafx.stage.Window
import pdi.tarea1.model.*
import pdi.tarea1.model.image.ImagenMatriz
import pdi.tarea1.model.layers.CapaDocumento
import pdi.tarea1.view.HerramientaLienzo
import pdi.tarea1.view.VentanaEstudioFX
import java.io.File
import java.util.concurrent.CompletableFuture
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.roundToInt

/**
 * Controlador Principal MVC.
 * - Escucha eventos de la Vista (VentanaEstudioFX).
 * - Delega todo cálculo pesado a un hilo trabajador para jamás congelar la ventana de JavaFX.
 * - Captura OperacionPendienteException mostrando recordatorios limpios mientras se implementan los módulos del Modelo.
 */
class ControladorEstudioFX(
    private val vista: VentanaEstudioFX,
    private val motor: MotorPDI
) {
    private val ejecutorFondo = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "pdi-worker-thread").apply { isDaemon = true }
    }

    private val secuenciaIdCapa = AtomicLong(1L)
    private val pilaCapas = mutableListOf<CapaDocumento>() // Orden: índice 0 = fondo, último = cima
    private var idCapaActiva: Long? = null
    private var anchoLienzo: Int = 640
    private var altoLienzo: Int = 420
    private var segundaImagenMascara: ImagenMatriz? = null

    fun inicializar() {
        cargarDocumentoDemoInicial()
        conectarMenuYBarraSuperior()
        conectarHerramientasLienzo()
        conectarPanelCapas()
        conectarPanelAnalitica()
        conectarPanelTonoYColor()
        conectarPanelGeometria()
        conectarPanelEspacial()
        conectarPanelLogicas()
    }

    private fun cargarDocumentoDemoInicial() {
        pilaCapas.clear()
        val demo = ImagenMatriz.crearPatronDemoUI(640, 420)
        anchoLienzo = demo.ancho
        altoLienzo = demo.alto
        val capaBase = CapaDocumento(
            id = secuenciaIdCapa.getAndIncrement(),
            nombre = "Capa 1 (Patrón Demo UI)",
            imagenBase = demo
        )
        pilaCapas.add(capaBase)
        idCapaActiva = capaBase.id
        vista.panelAnalitica.fijarCoordenadasPerfil(0, altoLienzo / 2, anchoLienzo - 1, altoLienzo / 2)
        refrescarComposicionCompleta("Patrón sintético inicializado (${anchoLienzo}×${altoLienzo} px).")
    }

    private fun obtenerCapaActiva(): CapaDocumento? =
        pilaCapas.firstOrNull { it.id == idCapaActiva } ?: pilaCapas.lastOrNull()

    private fun actualizarCapaActiva(transformador: (CapaDocumento) -> CapaDocumento) {
        val actual = obtenerCapaActiva() ?: return
        val idx = pilaCapas.indexOfFirst { it.id == actual.id }
        if (idx >= 0) {
            pilaCapas[idx] = transformador(actual)
        }
    }

    private fun conectarMenuYBarraSuperior() {
        val ventana: () -> Window? = { vista.scene?.window }

        val accionAbrirProyecto = {
            val archivo = elegirArchivoApertura(ventana(), "Abrir Imagen como Proyecto")
            if (archivo != null) {
                ejecutarTareaPDI("Cargando ${archivo.name}...") {
                    val matriz = motor.cargarImagen(archivo)
                    Platform.runLater {
                        pilaCapas.clear()
                        anchoLienzo = matriz.ancho
                        altoLienzo = matriz.alto
                        val nueva = CapaDocumento(
                            id = secuenciaIdCapa.getAndIncrement(),
                            nombre = archivo.name,
                            imagenBase = matriz
                        )
                        pilaCapas.add(nueva)
                        idCapaActiva = nueva.id
                        refrescarComposicionCompleta("Proyecto cargado desde ${archivo.name}.")
                    }
                }
            }
        }

        val accionImportarCapa = {
            val archivo = elegirArchivoApertura(ventana(), "Importar Imagen como Nueva Capa")
            if (archivo != null) {
                ejecutarTareaPDI("Importando capa ${archivo.name}...") {
                    val matriz = motor.cargarImagen(archivo)
                    Platform.runLater {
                        val nueva = CapaDocumento(
                            id = secuenciaIdCapa.getAndIncrement(),
                            nombre = archivo.name,
                            imagenBase = matriz
                        )
                        pilaCapas.add(nueva)
                        idCapaActiva = nueva.id
                        refrescarComposicionCompleta("Capa '${archivo.name}' añadida a la pila.")
                    }
                }
            }
        }

        val accionGuardar = {
            val archivo = elegirArchivoGuardado(ventana())
            if (archivo != null) {
                val instantaneaCapas = pilaCapas.toList()
                val w = anchoLienzo
                val h = altoLienzo
                ejecutarTareaPDI("Exportando con mínimo desperdicio de bpp en ${archivo.name}...") {
                    val acoplada = motor.acoplarPilaCapas(w, h, instantaneaCapas)
                    motor.guardarImagenOptima(acoplada, archivo)
                    Platform.runLater {
                        notificarEstado("Archivo guardado exitosamente: ${archivo.absolutePath}")
                    }
                }
            }
        }

        vista.menuNuevoLienzo.setOnAction { crearNuevoLienzoVacioDialogo() }
        vista.menuAbrirProyecto.setOnAction { accionAbrirProyecto() }
        vista.btnAbrirRapido.setOnAction { accionAbrirProyecto() }

        vista.menuImportarCapa.setOnAction { accionImportarCapa() }
        vista.menuGuardarOptimo.setOnAction { accionGuardar() }
        vista.btnGuardarRapido.setOnAction { accionGuardar() }

        vista.menuRestaurarDemo.setOnAction { cargarDocumentoDemoInicial() }
        vista.menuSalir.setOnAction { Platform.exit() }

        vista.btnNuevaCapaRapido.setOnAction { crearCapaVaciaEnPila() }

        vista.toggleInspeccionar.setOnAction {
            vista.visorLienzo.herramientaActiva = HerramientaLienzo.INSPECCIONAR_PIXEL
            notificarEstado("Herramienta activa: Inspección de coordenadas y canales RGBA.")
        }
        vista.toggleMoverCapa.setOnAction {
            vista.visorLienzo.herramientaActiva = HerramientaLienzo.MOVER_CAPA
            notificarEstado("Herramienta activa: Arrastra sobre el lienzo para desplazar (dx, dy) la capa activa.")
        }
        vista.toggleTrazarPerfil.setOnAction {
            vista.visorLienzo.herramientaActiva = HerramientaLienzo.TRAZAR_PERFIL_LINEA
            vista.panelAnalitica.seleccionarTabPerfil()
            notificarEstado("Herramienta activa: Haz clic y arrastra sobre la imagen para trazar la Curva de Perfil (Req. 15).")
        }
    }

    private fun conectarHerramientasLienzo() {
        vista.visorLienzo.alInspeccionarPixel = { x, y, argb ->
            val a = (argb ushr 24) and 0xFF
            val r = (argb ushr 16) and 0xFF
            val g = (argb ushr 8) and 0xFF
            val b = argb and 0xFF
            vista.lblCursorPixel.text = "Cursor: (x=$x, y=$y) · RGBA($r, $g, $b, $a)"
        }

        vista.visorLienzo.alDesplazarCapa = { deltaX, deltaY ->
            actualizarCapaActiva { c -> c.copy(dx = c.dx + deltaX, dy = c.dy + deltaY) }
            refrescarComposicionCompleta("Capa desplazada a (${obtenerCapaActiva()?.dx}, ${obtenerCapaActiva()?.dy}).")
        }

        vista.visorLienzo.alDefinirLineaPerfil = { x0, y0, x1, y1 ->
            vista.panelAnalitica.fijarCoordenadasPerfil(x0, y0, x1, y1)
            vista.panelAnalitica.seleccionarTabPerfil()
            recalcularPerfilLinea(x0, y0, x1, y1)
        }
    }

    private fun conectarPanelCapas() {
        val pc = vista.panelCapas

        pc.listaCapasView.selectionModel.selectedItemProperty().addListener { _, _, seleccionada ->
            if (!pc.bloqueandoEventosSincronizacion && seleccionada != null) {
                idCapaActiva = seleccionada.id
                pc.sincronizarControlesConCapa(seleccionada)
                vista.lblCapaActiva.text = "Capa activa: ${seleccionada.nombre}"
            }
        }

        pc.alAlternarVisibilidad = { capaClickeada ->
            val idx = pilaCapas.indexOfFirst { it.id == capaClickeada.id }
            if (idx >= 0) {
                val invertida = pilaCapas[idx].copy(visible = !pilaCapas[idx].visible)
                pilaCapas[idx] = invertida
                refrescarComposicionCompleta("Visibilidad de '${invertida.nombre}': ${if (invertida.visible) "visible" else "oculta"}.")
            }
        }

        pc.comboModoFusion.setOnAction {
            if (!pc.bloqueandoEventosSincronizacion) {
                val modo = pc.comboModoFusion.value ?: return@setOnAction
                actualizarCapaActiva { it.copy(modoFusion = modo) }
                refrescarComposicionCompleta("Modo de fusión cambiado a ${modo.etiqueta} (pendiente motor W3C Req. 17).")
            }
        }

        pc.sliderOpacidad.valueProperty().addListener { _, _, nuevoVal ->
            if (!pc.bloqueandoEventosSincronizacion) {
                val alfa = (nuevoVal.toDouble() / 100.0).coerceIn(0.0, 1.0)
                actualizarCapaActiva { it.copy(opacidad = alfa) }
                refrescarComposicionCompleta()
            }
        }

        pc.btnAplicarTransformCapa.setOnAction {
            val nuevoDx = pc.spinDx.value ?: 0
            val nuevoDy = pc.spinDy.value ?: 0
            val nuevaEscala = pc.spinEscalaCapa.value ?: 1.0
            actualizarCapaActiva { it.copy(dx = nuevoDx, dy = nuevoDy, escala = nuevaEscala) }
            refrescarComposicionCompleta("Transformación de capa actualizada: dx=$nuevoDx, dy=$nuevoDy, escala=$nuevaEscala.")
        }

        pc.btnNuevaDesdeArchivo.setOnAction { vista.menuImportarCapa.fire() }
        pc.btnNuevaVacia.setOnAction { crearCapaVaciaEnPila() }

        pc.btnDuplicar.setOnAction {
            val activa = obtenerCapaActiva() ?: return@setOnAction
            val copia = activa.copy(
                id = secuenciaIdCapa.getAndIncrement(),
                nombre = "${activa.nombre} (Copia)",
                imagenBase = activa.imagenBase.copiar()
            )
            val idx = pilaCapas.indexOfFirst { it.id == activa.id }
            pilaCapas.add((idx + 1).coerceAtMost(pilaCapas.size), copia)
            idCapaActiva = copia.id
            refrescarComposicionCompleta("Capa '${activa.nombre}' duplicada.")
        }

        pc.btnRenombrar.setOnAction {
            val activa = obtenerCapaActiva() ?: return@setOnAction
            val dialogo = TextInputDialog(activa.nombre).apply {
                title = "Renombrar Capa"
                headerText = "Nuevo nombre para la capa activa:"
                contentText = "Nombre:"
            }
            val resultado = dialogo.showAndWait()
            if (resultado.isPresent) {
                val limpio = resultado.get().trim()
                if (limpio.isNotEmpty()) {
                    actualizarCapaActiva { it.copy(nombre = limpio) }
                    refrescarComposicionCompleta("Capa renombrada a '$limpio'.")
                }
            }
        }

        pc.btnSubir.setOnAction {
            val activa = obtenerCapaActiva() ?: return@setOnAction
            val idx = pilaCapas.indexOfFirst { it.id == activa.id }
            if (idx in 0 until pilaCapas.lastIndex) {
                val temp = pilaCapas[idx + 1]
                pilaCapas[idx + 1] = pilaCapas[idx]
                pilaCapas[idx] = temp
                refrescarComposicionCompleta("Capa '${activa.nombre}' subida en la jerarquía.")
            }
        }

        pc.btnBajar.setOnAction {
            val activa = obtenerCapaActiva() ?: return@setOnAction
            val idx = pilaCapas.indexOfFirst { it.id == activa.id }
            if (idx > 0) {
                val temp = pilaCapas[idx - 1]
                pilaCapas[idx - 1] = pilaCapas[idx]
                pilaCapas[idx] = temp
                refrescarComposicionCompleta("Capa '${activa.nombre}' bajada en la jerarquía.")
            }
        }

        pc.btnEliminar.setOnAction {
            if (pilaCapas.size <= 1) {
                notificarEstado("Debe permanecer al menos una capa en el documento.")
                return@setOnAction
            }
            val activa = obtenerCapaActiva() ?: return@setOnAction
            pilaCapas.removeIf { it.id == activa.id }
            idCapaActiva = pilaCapas.lastOrNull()?.id
            refrescarComposicionCompleta("Capa '${activa.nombre}' eliminada.")
        }

        pc.btnFlatten.setOnAction {
            val instantanea = pilaCapas.toList()
            val w = anchoLienzo
            val h = altoLienzo
            ejecutarTareaPDI("Acoplando capas visibles (Flatten - Req. 17)...") {
                val acoplada = motor.acoplarPilaCapas(w, h, instantanea)
                Platform.runLater {
                    pilaCapas.clear()
                    val unica = CapaDocumento(
                        id = secuenciaIdCapa.getAndIncrement(),
                        nombre = "Composición Acoplada (Flatten)",
                        imagenBase = acoplada
                    )
                    pilaCapas.add(unica)
                    idCapaActiva = unica.id
                    refrescarComposicionCompleta("Pila acoplada en una única capa (${w}×${h}).")
                }
            }
        }
    }

    private fun conectarPanelAnalitica() {
        val pa = vista.panelAnalitica
        pa.btnRecalcularHistograma.setOnAction { refrescarComposicionCompleta("Histograma actualizado.") }

        pa.btnFilaCentral.setOnAction {
            val yMedia = (altoLienzo / 2).coerceAtLeast(0)
            pa.fijarCoordenadasPerfil(0, yMedia, (anchoLienzo - 1).coerceAtLeast(0), yMedia)
            vista.visorLienzo.actualizarGuiaLineaPerfil(0, yMedia, (anchoLienzo - 1).coerceAtLeast(0), yMedia)
            recalcularPerfilLinea(0, yMedia, (anchoLienzo - 1).coerceAtLeast(0), yMedia)
        }

        pa.btnTrazarCoordenadas.setOnAction {
            val x0 = (pa.spinX0.value ?: 0).coerceIn(0, (anchoLienzo - 1).coerceAtLeast(0))
            val y0 = (pa.spinY0.value ?: 0).coerceIn(0, (altoLienzo - 1).coerceAtLeast(0))
            val x1 = (pa.spinX1.value ?: 0).coerceIn(0, (anchoLienzo - 1).coerceAtLeast(0))
            val y1 = (pa.spinY1.value ?: 0).coerceIn(0, (altoLienzo - 1).coerceAtLeast(0))
            vista.visorLienzo.actualizarGuiaLineaPerfil(x0, y0, x1, y1)
            recalcularPerfilLinea(x0, y0, x1, y1)
        }
    }

    private fun conectarPanelTonoYColor() {
        val pt = vista.panelHerramientas
        pt.alNotificarAvisoDimensionKernel = { msg -> notificarEstado(msg) }

        pt.btnEscalaGrises.setOnAction {
            transformarImagenCapaActiva("Convirtiendo capa activa a escala de grises (Req. 01)...") { img ->
                motor.convertirEscalaGrises(img)
            }
        }

        pt.btnEscalaColor.setOnAction {
            val c = pt.selectorColorEscala.value
            val rObj = (c.red * 255.0).roundToInt().coerceIn(0, 255)
            val gObj = (c.green * 255.0).roundToInt().coerceIn(0, 255)
            val bObj = (c.blue * 255.0).roundToInt().coerceIn(0, 255)
            transformarImagenCapaActiva("Aplicando escala monocromática RGB($rObj, $gObj, $bObj) (Req. 01)...") { img ->
                motor.convertirEscalaColor(img, rObj, gObj, bObj)
            }
        }

        pt.btnNegativo.setOnAction {
            vista.panelAnalitica.renderizarCurvaTonal(IntArray(256) { 255 - it })
            transformarImagenCapaActiva("Calculando negativo en capa activa (Req. 03)...") { img ->
                motor.aplicarNegativo(img)
            }
        }

        // Previsualización no destructiva en vivo de Curva Tonal + Lienzo al mover sliders (Req. 04, 06)
        var sincronizandoResetSliders = false
        val actualizarPreviewBrilloContraste = {
            if (!sincronizandoResetSliders) {
                val b = pt.sliderBrillo.value.roundToInt()
                val c = pt.sliderContraste.value
                val lut = motor.generarLutBrilloContraste(b, c)
                vista.panelAnalitica.seleccionarTabCurvaTonal()
                vista.panelAnalitica.renderizarCurvaTonal(lut)

                val activa = obtenerCapaActiva()
                if (activa != null) {
                    val baseIntacta = activa.imagenBase
                    ejecutarTareaPDI(null) {
                        val previewCapa = motor.aplicarLut(baseIntacta, lut)
                        val pilaPreview = pilaCapas.map { capa ->
                            if (capa.id == activa.id) capa.copy(imagenBase = previewCapa) else capa
                        }
                        val compuestaPreview = motor.acoplarPilaCapas(anchoLienzo, altoLienzo, pilaPreview)
                        val histPreview = motor.calcularHistograma(compuestaPreview)
                        Platform.runLater {
                            vista.visorLienzo.renderizarMatriz(compuestaPreview)
                            vista.panelAnalitica.renderizarHistograma(histPreview)
                        }
                    }
                }
            }
        }
        pt.sliderBrillo.valueProperty().addListener { _, _, _ -> actualizarPreviewBrilloContraste() }
        pt.sliderContraste.valueProperty().addListener { _, _, _ -> actualizarPreviewBrilloContraste() }

        pt.btnResetBrilloContraste.setOnAction {
            sincronizandoResetSliders = true
            try {
                pt.sliderBrillo.value = 0.0
                pt.sliderContraste.value = 1.0
            } finally {
                sincronizandoResetSliders = false
            }
            vista.panelAnalitica.renderizarCurvaTonal(IntArray(256) { it })
            refrescarComposicionCompleta("Previsualización de Brillo/Contraste descartada (capa intacta).")
        }

        pt.btnAplicarBrilloContraste.setOnAction {
            val b = pt.sliderBrillo.value.roundToInt()
            val c = pt.sliderContraste.value
            val activa = obtenerCapaActiva() ?: return@setOnAction
            val entradaCopia = activa.imagenBase.copiar()
            ejecutarTareaPDI("Aplicando Brillo ($b) y Contraste (${"%.2f".format(c)}) (Req. 06)...") {
                val lut = motor.generarLutBrilloContraste(b, c)
                val resultado = motor.aplicarLut(entradaCopia, lut)
                Platform.runLater {
                    actualizarCapaActiva { it.copy(imagenBase = resultado) }
                    sincronizandoResetSliders = true
                    try {
                        pt.sliderBrillo.value = 0.0
                        pt.sliderContraste.value = 1.0
                    } finally {
                        sincronizandoResetSliders = false
                    }
                    vista.panelAnalitica.renderizarCurvaTonal(IntArray(256) { it })
                    refrescarComposicionCompleta("Brillo ($b) y Contraste (${"%.2f".format(c)}) fijados en '${activa.nombre}'.")
                }
            }
        }

        val actualizarPreviewGamma = {
            val gamma = pt.sliderGamma.value
            val c = pt.sliderConstanteC.value
            val lut = motor.generarLutGamma(c, gamma)
            vista.panelAnalitica.seleccionarTabCurvaTonal()
            vista.panelAnalitica.renderizarCurvaTonal(lut)
        }
        pt.sliderGamma.valueProperty().addListener { _, _, _ -> actualizarPreviewGamma() }
        pt.sliderConstanteC.valueProperty().addListener { _, _, _ -> actualizarPreviewGamma() }

        pt.btnAplicarGamma.setOnAction {
            val gamma = pt.sliderGamma.value
            val c = pt.sliderConstanteC.value
            transformarImagenCapaActiva("Aplicando Corrección Gamma (γ=${"%.2f".format(gamma)}, c=${"%.2f".format(c)}) (Opc. 18)...") { img ->
                motor.aplicarLut(img, motor.generarLutGamma(c, gamma))
            }
        }

        pt.btnAplicarLog.setOnAction {
            val c = pt.sliderConstanteC.value
            val lut = motor.generarLutLogaritmica(c)
            vista.panelAnalitica.seleccionarTabCurvaTonal()
            vista.panelAnalitica.renderizarCurvaTonal(lut)
            transformarImagenCapaActiva("Aplicando Transformación Logarítmica (c=${"%.2f".format(c)}) (Opc. 18)...") { img ->
                motor.aplicarLut(img, lut)
            }
        }

        pt.sliderUmbralSimple.valueProperty().addListener { _, _, v ->
            val t = v.toDouble().roundToInt()
            vista.panelAnalitica.seleccionarTabCurvaTonal()
            vista.panelAnalitica.renderizarCurvaTonal(motor.generarLutUmbralSimple(t))
        }

        pt.btnAplicarUmbralSimple.setOnAction {
            val t = pt.sliderUmbralSimple.value.roundToInt()
            transformarImagenCapaActiva("Aplicando Umbralización Sencilla (T=$t) (Req. 07)...") { img ->
                motor.aplicarLut(img, motor.generarLutUmbralSimple(t))
            }
        }

        pt.btnAplicarUmbralMultiple.setOnAction {
            val umbrales = pt.txtUmbralesMultiples.text
                .split(',', ';', ' ')
                .mapNotNull { it.trim().toIntOrNull() }
                .filter { it in 0..255 }
                .distinct()
                .sorted()

            if (umbrales.isEmpty()) {
                notificarEstado("Ingresa al menos un umbral válido entre 0 y 255 (ej: 64, 128, 192).")
                return@setOnAction
            }
            val lut = motor.generarLutUmbralMultiple(umbrales)
            vista.panelAnalitica.seleccionarTabCurvaTonal()
            vista.panelAnalitica.renderizarCurvaTonal(lut)
            transformarImagenCapaActiva("Aplicando Umbralización Múltiple $umbrales (Req. 07)...") { img ->
                motor.aplicarLut(img, lut)
            }
        }
    }

    private fun conectarPanelGeometria() {
        val pt = vista.panelHerramientas

        pt.btnAplicarZoom.setOnAction {
            val fx = pt.spinZoomX.value ?: 1.0
            val fy = pt.spinZoomY.value ?: 1.0
            val metodo = pt.comboInterpolacion.value ?: MetodoInterpolacion.BILINEAL
            transformarImagenCapaActiva(
                "Escalando capa activa (${fx}×, ${fy}×) con ${metodo.etiqueta}...",
                ajustarLienzoSiUnicaCapa = true
            ) { img ->
                motor.escalarImagen(img, fx, fy, metodo)
            }
        }

        val vincularRotacion = { boton: javafx.scene.control.Button, op: OperacionGeometrica90 ->
            boton.setOnAction {
                transformarImagenCapaActiva(
                    "Aplicando ${op.etiqueta} (Req. 09)...",
                    ajustarLienzoSiUnicaCapa = true
                ) { img ->
                    motor.rotarOReflejar90(img, op)
                }
            }
        }
        vincularRotacion(pt.btnRotar90Horario, OperacionGeometrica90.ROTAR_90_HORARIO)
        vincularRotacion(pt.btnRotar90Antihorario, OperacionGeometrica90.ROTAR_90_ANTIHORARIO)
        vincularRotacion(pt.btnRotar180, OperacionGeometrica90.ROTAR_180)
        vincularRotacion(pt.btnEspejoH, OperacionGeometrica90.ESPEJO_HORIZONTAL)
        vincularRotacion(pt.btnEspejoV, OperacionGeometrica90.ESPEJO_VERTICAL)
    }

    private fun conectarPanelEspacial() {
        val pt = vista.panelHerramientas
        pt.btnEjecutarEspacial.setOnAction {
            val tipo = pt.comboOperadorEspacial.value ?: TipoOperadorEspacial.PROMEDIO
            val filas = pt.spinFilasKernel.value ?: 3
            val cols = pt.spinColsKernel.value ?: 3
            val sigma = pt.spinSigmaGauss.value ?: 1.0
            val kPerf = pt.spinFactorPerfilado.value ?: 1.0
            val pesos = pt.leerMatrizKernelArbitrario()

            transformarImagenCapaActiva("Ejecutando ${tipo.etiqueta} (${filas}×${cols})...") { img ->
                motor.aplicarOperadorEspacial(
                    imagen = img,
                    tipo = tipo,
                    filasKernel = filas,
                    columnasKernel = cols,
                    pesosArbitrarios = pesos,
                    sigmaGauss = sigma,
                    factorPerfilado = kPerf
                )
            }
        }
    }

    private fun conectarPanelLogicas() {
        val pt = vista.panelHerramientas

        pt.btnCargarMascaraArchivo.setOnAction {
            val archivo = elegirArchivoApertura(vista.scene?.window, "Seleccionar 2da Imagen o Máscara")
            if (archivo != null) {
                ejecutarTareaPDI("Cargando imagen secundaria ${archivo.name}...") {
                    val img = motor.cargarImagen(archivo)
                    Platform.runLater {
                        segundaImagenMascara = img
                        pt.lblMascaraCargada.text = "Fuente secundaria: ${archivo.name} (${img.ancho}×${img.alto})"
                        notificarEstado("Imagen secundaria '${archivo.name}' lista para operaciones lógicas.")
                    }
                }
            }
        }

        pt.btnAplicarLogica.setOnAction {
            val op = pt.comboOperacionLogica.value ?: OperacionLogicaBit.AND
            val idxActiva = pilaCapas.indexOfFirst { it.id == obtenerCapaActiva()?.id }
            val respaldoInferior = if (idxActiva > 0) pilaCapas[idxActiva - 1].imagenBase else null
            val secundaria = segundaImagenMascara ?: respaldoInferior

            transformarImagenCapaActiva("Ejecutando ${op.etiqueta} (Opc. 22)...") { img ->
                motor.aplicarOperacionLogica(img, secundaria, op)
            }
        }
    }

    private fun crearCapaVaciaEnPila() {
        val vacia = ImagenMatriz.crearLienzoUniforme(anchoLienzo, altoLienzo, 0x00000000)
        val nueva = CapaDocumento(
            id = secuenciaIdCapa.getAndIncrement(),
            nombre = "Capa Vacía ${pilaCapas.size + 1}",
            imagenBase = vacia
        )
        pilaCapas.add(nueva)
        idCapaActiva = nueva.id
        refrescarComposicionCompleta("Nueva capa transparente (${anchoLienzo}×${altoLienzo}) añadida.")
    }

    private fun crearNuevoLienzoVacioDialogo() {
        val dialogo = TextInputDialog("${anchoLienzo}x${altoLienzo}").apply {
            title = "Nuevo Lienzo"
            headerText = "Especifica dimensiones del lienzo común (Ancho x Alto):"
            contentText = "Formato WxH:"
        }
        val res = dialogo.showAndWait()
        if (res.isPresent) {
            val partes = res.get().lowercase().split('x', ',', ' ').mapNotNull { it.trim().toIntOrNull() }
            if (partes.size >= 2 && partes[0] in 1..8192 && partes[1] in 1..8192) {
                anchoLienzo = partes[0]
                altoLienzo = partes[1]
                pilaCapas.clear()
                val fondo = CapaDocumento(
                    id = secuenciaIdCapa.getAndIncrement(),
                    nombre = "Fondo Blanco",
                    imagenBase = ImagenMatriz.crearLienzoUniforme(anchoLienzo, altoLienzo, 0xFFFFFFFF.toInt())
                )
                pilaCapas.add(fondo)
                idCapaActiva = fondo.id
                vista.visorLienzo.limpiarGuiaLineaPerfil()
                refrescarComposicionCompleta("Nuevo lienzo creado (${anchoLienzo}×${altoLienzo} px).")
            } else {
                notificarEstado("Dimensiones inválidas. Usa el formato Ancho x Alto (ej: 800x600).")
            }
        }
    }

    private fun transformarImagenCapaActiva(
        descripcionProgreso: String,
        ajustarLienzoSiUnicaCapa: Boolean = false,
        operacion: (ImagenMatriz) -> ImagenMatriz
    ) {
        val activa = obtenerCapaActiva() ?: return
        val entradaCopia = activa.imagenBase.copiar()
        ejecutarTareaPDI(descripcionProgreso) {
            val resultado = operacion(entradaCopia)
            Platform.runLater {
                actualizarCapaActiva { it.copy(imagenBase = resultado) }
                if (ajustarLienzoSiUnicaCapa && pilaCapas.size == 1) {
                    anchoLienzo = resultado.ancho
                    altoLienzo = resultado.alto
                }
                refrescarComposicionCompleta("Operación completada sobre '${activa.nombre}'.")
            }
        }
    }

    private fun recalcularPerfilLinea(x0: Int, y0: Int, x1: Int, y1: Int) {
        val instantanea = pilaCapas.toList()
        val w = anchoLienzo
        val h = altoLienzo
        ejecutarTareaPDI("Calculando curva de perfil de línea ($x0,$y0) -> ($x1,$y1)...") {
            val compuesta = motor.acoplarPilaCapas(w, h, instantanea)
            val muestras = motor.calcularPerfilLinea(compuesta, x0, y0, x1, y1)
            Platform.runLater {
                vista.panelAnalitica.renderizarPerfilLinea(muestras)
                val sufijo = if (muestras.isEmpty()) "(pendiente implementar Req. 15 en Modelo)" else "(${muestras.size} muestras)"
                notificarEstado("Perfil de línea trazado ($x0,$y0)->($x1,$y1) $sufijo.")
            }
        }
    }

    private fun refrescarComposicionCompleta(mensajeOpcional: String? = null) {
        val instantanea = pilaCapas.toList()
        val idActivaSnapshot = idCapaActiva
        val w = anchoLienzo
        val h = altoLienzo

        vista.panelCapas.refrescarPila(instantanea, idActivaSnapshot)
        val activa = obtenerCapaActiva()
        vista.lblCapaActiva.text = "Capa activa: ${activa?.nombre ?: "--"}"

        ejecutarTareaPDI(null) {
            val compuesta = motor.acoplarPilaCapas(w, h, instantanea)
            val info = motor.analizarInfoImagen(compuesta)
            val hist = motor.calcularHistograma(compuesta)

            Platform.runLater {
                vista.visorLienzo.renderizarMatriz(compuesta)
                vista.lblDimensiones.text = "Dimensiones: ${info.ancho} × ${info.alto} px"
                vista.lblBitsPorPixel.text = if (info.bitsPorPixelMinimo > 0) {
                    "Mínimo efectivo: ${info.bitsPorPixelMinimo} bpp (${info.resumenFormatoOptimo})"
                } else {
                    "Mínimo efectivo: pendiente Req. 02"
                }
                vista.lblColoresUnicos.text = if (info.coloresUnicos > 0) {
                    "Colores únicos: ${info.coloresUnicos}"
                } else {
                    "Colores únicos: pendiente Req. 02"
                }
                vista.panelAnalitica.renderizarHistograma(hist)
                if (mensajeOpcional != null) {
                    notificarEstado(mensajeOpcional)
                }
            }
        }
    }

    private fun ejecutarTareaPDI(mensajeInicio: String?, tarea: () -> Unit) {
        if (mensajeInicio != null) {
            vista.indicadorProgreso.isVisible = true
            notificarEstado(mensajeInicio)
        }
        CompletableFuture.runAsync({
            try {
                tarea()
            } catch (pendiente: OperacionPendienteException) {
                Platform.runLater {
                    notificarEstado("⏳ ${pendiente.message}")
                }
            } catch (ex: Exception) {
                Platform.runLater {
                    notificarEstado("⚠ Error: ${ex.message ?: ex::class.simpleName}")
                }
            } finally {
                if (mensajeInicio != null) {
                    Platform.runLater { vista.indicadorProgreso.isVisible = false }
                }
            }
        }, ejecutorFondo)
    }

    private fun notificarEstado(texto: String) {
        vista.lblAvisoEstado.text = texto
    }

    private fun elegirArchivoApertura(owner: Window?, titulo: String): File? {
        val chooser = FileChooser().apply {
            title = titulo
            extensionFilters.addAll(
                FileChooser.ExtensionFilter("Imágenes PDI (BMP, PNG, Netpbm, RLE)", "*.bmp", "*.png", "*.pbm", "*.pgm", "*.ppm", "*.rle"),
                FileChooser.ExtensionFilter("BMP / PNG", "*.bmp", "*.png"),
                FileChooser.ExtensionFilter("Netpbm ASCII (PBM, PGM, PPM)", "*.pbm", "*.pgm", "*.ppm"),
                FileChooser.ExtensionFilter("Netpbm Comprimido RLE (*.rle)", "*.rle")
            )
        }
        return chooser.showOpenDialog(owner)
    }

    private fun elegirArchivoGuardado(owner: Window?): File? {
        val chooser = FileChooser().apply {
            title = "Guardar / Exportar con Mínimo Desperdicio de bpp (Req. 16 / Opc. 21)"
            initialFileName = "composicion_pdi.png"
            extensionFilters.addAll(
                FileChooser.ExtensionFilter("PNG sin pérdida (*.png)", "*.png"),
                FileChooser.ExtensionFilter("Windows Bitmap (*.bmp)", "*.bmp"),
                FileChooser.ExtensionFilter("Netpbm ASCII Color (*.ppm)", "*.ppm"),
                FileChooser.ExtensionFilter("Netpbm ASCII Grises (*.pgm)", "*.pgm"),
                FileChooser.ExtensionFilter("Netpbm ASCII Binario (*.pbm)", "*.pbm"),
                FileChooser.ExtensionFilter("Netpbm Comprimido RLE (*.rle)", "*.rle")
            )
        }
        return chooser.showSaveDialog(owner)
    }
}
