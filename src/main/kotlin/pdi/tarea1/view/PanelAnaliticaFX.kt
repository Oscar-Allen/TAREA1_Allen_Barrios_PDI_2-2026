package pdi.tarea1.view

import javafx.geometry.Insets
import javafx.geometry.Pos
import javafx.scene.chart.LineChart
import javafx.scene.chart.NumberAxis
import javafx.scene.chart.XYChart
import javafx.scene.control.*
import javafx.scene.layout.HBox
import javafx.scene.layout.Priority
import javafx.scene.layout.VBox
import pdi.tarea1.model.DatosHistograma
import pdi.tarea1.model.MuestraPerfilLinea

/**
 * Panel derecho superior de Analítica Visual:
 * - Tab 1: Histograma multicanal (Req. 05)
 * - Tab 2: Curva Tonal en tiempo real [0..255 -> 0..255] (Req. 04, 06, 07, 18)
 * - Tab 3: Curva de Perfil de una línea (Req. 15)
 */
class PanelAnaliticaFX : TabPane() {

    private val chkR = CheckBox("R").apply { isSelected = true }
    private val chkG = CheckBox("G").apply { isSelected = true }
    private val chkB = CheckBox("B").apply { isSelected = true }
    private val chkLum = CheckBox("Lum").apply { isSelected = true }
    val btnRecalcularHistograma = Button("Actualizar")

    private val chartHistograma = crearGraficoBase("Nivel [0..255]", "Frecuencia", autoY = true)
    private val chartCurvaTonal = crearGraficoBase("Entrada r", "Salida s", maxY = 255.0)
    private val chartPerfil = crearGraficoBase("Muestra (px)", "Intensidad", maxY = 255.0)

    val spinX0 = Spinner<Int>(0, 10000, 0, 1).apply { isEditable = true; prefWidth = 72.0 }
    val spinY0 = Spinner<Int>(0, 10000, 210, 1).apply { isEditable = true; prefWidth = 72.0 }
    val spinX1 = Spinner<Int>(0, 10000, 639, 1).apply { isEditable = true; prefWidth = 72.0 }
    val spinY1 = Spinner<Int>(0, 10000, 210, 1).apply { isEditable = true; prefWidth = 72.0 }
    val btnTrazarCoordenadas = Button("Graficar")
    val btnFilaCentral = Button("Fila Media")

    private var ultimoHistograma: DatosHistograma = DatosHistograma()

    init {
        tabClosingPolicy = TabClosingPolicy.UNAVAILABLE
        prefHeight = 290.0

        val controlesHist = HBox(8.0, chkR, chkG, chkB, chkLum, btnRecalcularHistograma).apply {
            alignment = Pos.CENTER_LEFT
            padding = Insets(4.0, 6.0, 2.0, 6.0)
        }
        listOf(chkR, chkG, chkB, chkLum).forEach { chk ->
            chk.selectedProperty().addListener { _, _, _ -> renderizarHistograma(ultimoHistograma) }
        }
        VBox.setVgrow(chartHistograma, Priority.ALWAYS)
        val tabHist = Tab("Histograma", VBox(4.0, controlesHist, chartHistograma))

        val lblNotaTonal = Label("Función de transferencia s = T(r) activa en [0, 255]").apply {
            styleClass.add("muted-label")
            padding = Insets(4.0, 6.0, 0.0, 6.0)
        }
        VBox.setVgrow(chartCurvaTonal, Priority.ALWAYS)
        val tabTonal = Tab("Curva Tonal", VBox(4.0, lblNotaTonal, chartCurvaTonal))

        val filaCoords1 = HBox(6.0, Label("Inicio (x0,y0):"), spinX0, spinY0, btnFilaCentral).apply {
            alignment = Pos.CENTER_LEFT
        }
        val filaCoords2 = HBox(6.0, Label("Fin (x1,y1):   "), spinX1, spinY1, btnTrazarCoordenadas).apply {
            alignment = Pos.CENTER_LEFT
        }
        val cajaControlesPerfil = VBox(4.0, filaCoords1, filaCoords2).apply {
            padding = Insets(4.0, 6.0, 2.0, 6.0)
        }
        VBox.setVgrow(chartPerfil, Priority.ALWAYS)
        val tabPerfil = Tab("Perfil Línea", VBox(4.0, cajaControlesPerfil, chartPerfil))

        tabs.addAll(tabHist, tabTonal, tabPerfil)
        renderizarCurvaTonal(IntArray(256) { it })
    }

    fun seleccionarTabCurvaTonal() {
        selectionModel.select(1)
    }

    fun seleccionarTabPerfil() {
        selectionModel.select(2)
    }

    fun fijarCoordenadasPerfil(x0: Int, y0: Int, x1: Int, y1: Int) {
        spinX0.valueFactory?.value = x0
        spinY0.valueFactory?.value = y0
        spinX1.valueFactory?.value = x1
        spinY1.valueFactory?.value = y1
    }

    fun renderizarHistograma(datos: DatosHistograma) {
        ultimoHistograma = datos
        chartHistograma.data.clear()
        // Paso de muestreo visual 2 para mantener fluidez de JavaFX LineChart sin alterar el Modelo
        if (chkR.isSelected) chartHistograma.data.add(crearSerieArray("R", datos.canalR, paso = 2))
        if (chkG.isSelected) chartHistograma.data.add(crearSerieArray("G", datos.canalG, paso = 2))
        if (chkB.isSelected) chartHistograma.data.add(crearSerieArray("B", datos.canalB, paso = 2))
        if (chkLum.isSelected) chartHistograma.data.add(crearSerieArray("Luminancia", datos.luminancia, paso = 2))
    }

    fun renderizarCurvaTonal(lut: IntArray) {
        chartCurvaTonal.data.clear()
        val serieIdentidad = XYChart.Series<Number, Number>().apply {
            name = "Identidad"
            data.add(XYChart.Data(0, 0))
            data.add(XYChart.Data(255, 255))
        }
        val serieActiva = XYChart.Series<Number, Number>().apply {
            name = "T(r)"
            for (r in 0..255 step 2) {
                val idx = r.coerceIn(0, lut.lastIndex)
                data.add(XYChart.Data(r, lut[idx].coerceIn(0, 255)))
            }
            if (lut.isNotEmpty()) {
                data.add(XYChart.Data(255, lut[255.coerceAtMost(lut.lastIndex)].coerceIn(0, 255)))
            }
        }
        // Usamos índice de color 2 (azul) para identidad y 3 (blanco brillante) para curva activa
        chartCurvaTonal.data.addAll(serieIdentidad, serieActiva)
    }

    fun renderizarPerfilLinea(muestras: List<MuestraPerfilLinea>) {
        chartPerfil.data.clear()
        if (muestras.isEmpty()) return

        val serieR = XYChart.Series<Number, Number>().apply { name = "R" }
        val serieG = XYChart.Series<Number, Number>().apply { name = "G" }
        val serieB = XYChart.Series<Number, Number>().apply { name = "B" }
        val serieI = XYChart.Series<Number, Number>().apply { name = "Intensidad" }

        val salto = (muestras.size / 250).coerceAtLeast(1)
        for (i in muestras.indices step salto) {
            val m = muestras[i]
            serieR.data.add(XYChart.Data(m.paso, m.r))
            serieG.data.add(XYChart.Data(m.paso, m.g))
            serieB.data.add(XYChart.Data(m.paso, m.b))
            serieI.data.add(XYChart.Data(m.paso, m.intensidad))
        }
        chartPerfil.data.addAll(serieR, serieG, serieB, serieI)
    }

    private fun crearSerieArray(nombre: String, valores: IntArray, paso: Int): XYChart.Series<Number, Number> {
        val serie = XYChart.Series<Number, Number>()
        serie.name = nombre
        for (i in valores.indices step paso) {
            serie.data.add(XYChart.Data(i, valores[i]))
        }
        return serie
    }

    private fun crearGraficoBase(
        etiquetaX: String,
        etiquetaY: String,
        autoY: Boolean = false,
        maxY: Double = 255.0
    ): LineChart<Number, Number> {
        val ejeX = NumberAxis().apply {
            label = etiquetaX
            isAutoRanging = autoY
            if (!autoY) {
                lowerBound = 0.0
                upperBound = 255.0
                tickUnit = 64.0
            }
        }
        val ejeY = NumberAxis().apply {
            label = etiquetaY
            isAutoRanging = autoY
            if (!autoY) {
                lowerBound = 0.0
                upperBound = maxY
                tickUnit = 64.0
            }
        }
        return LineChart(ejeX, ejeY).apply {
            createSymbols = false
            isLegendVisible = false
            animated = false
        }
    }
}
