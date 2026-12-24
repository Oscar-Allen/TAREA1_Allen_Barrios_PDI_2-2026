package pdi.tarea1.view

import javafx.collections.FXCollections
import javafx.geometry.Insets
import javafx.geometry.Pos
import javafx.scene.control.*
import javafx.scene.layout.*
import javafx.scene.paint.Color
import pdi.tarea1.model.MetodoInterpolacion
import pdi.tarea1.model.OperacionGeometrica90
import pdi.tarea1.model.OperacionLogicaBit
import pdi.tarea1.model.TipoOperadorEspacial
import kotlin.math.roundToInt

/**
 * Panel izquierdo de operaciones de PDI organizado en 4 pestañas temáticas:
 * 1. Tono y Color (Req. 01, 03, 04, 06, 07, Opc. 18)
 * 2. Geometría (Req. 08, 09, Opc. 20)
 * 3. Espacial / Kernels 1×2..7×7 (Req. 10, 11, 12, 13, 14, Opc. 19)
 * 4. Lógicas / Máscaras (Opc. 22)
 */
class PanelHerramientasPDIFX : TabPane() {

    // --- 1. Tono y Color ---
    val btnEscalaGrises = Button("Escala de Grises (Req. 01)").apply { maxWidth = Double.MAX_VALUE }
    val selectorColorEscala = ColorPicker(Color.web("#704214")).apply { prefWidth = 115.0 }
    val btnEscalaColor = Button("Escala de Color").apply { maxWidth = Double.MAX_VALUE; HBox.setHgrow(this, Priority.ALWAYS) }
    val btnNegativo = Button("Invertir / Negativo (Req. 03)").apply { maxWidth = Double.MAX_VALUE }

    val sliderBrillo = Slider(-255.0, 255.0, 0.0)
    val lblBrilloVal = Label("0")
    val sliderContraste = Slider(0.10, 3.00, 1.00)
    val lblContrasteVal = Label("1.00")
    val btnAplicarBrilloContraste = Button("Aplicar Brillo/Contraste").apply {
        styleClass.add("primary-button")
        maxWidth = Double.MAX_VALUE
    }
    val btnResetBrilloContraste = Button("Reset")

    val sliderGamma = Slider(0.10, 5.00, 1.00)
    val lblGammaVal = Label("1.00")
    val sliderConstanteC = Slider(0.10, 2.50, 1.00)
    val lblConstanteCVal = Label("1.00")
    val btnAplicarGamma = Button("Aplicar Gamma").apply { maxWidth = Double.MAX_VALUE; HBox.setHgrow(this, Priority.ALWAYS) }
    val btnAplicarLog = Button("Aplicar Log").apply { maxWidth = Double.MAX_VALUE; HBox.setHgrow(this, Priority.ALWAYS) }

    val sliderUmbralSimple = Slider(0.0, 255.0, 128.0)
    val lblUmbralSimpleVal = Label("128")
    val btnAplicarUmbralSimple = Button("Umbral Sencillo (Req. 07)").apply { maxWidth = Double.MAX_VALUE }

    val txtUmbralesMultiples = TextField("64, 128, 192").apply {
        promptText = "Ej: 64, 128, 192"
    }
    val btnAplicarUmbralMultiple = Button("Umbral Múltiple (Req. 07)").apply { maxWidth = Double.MAX_VALUE }

    // --- 2. Geometría ---
    val spinZoomX = Spinner<Double>(0.10, 8.00, 1.50, 0.10).apply { isEditable = true; prefWidth = 90.0 }
    val spinZoomY = Spinner<Double>(0.10, 8.00, 1.50, 0.10).apply { isEditable = true; prefWidth = 90.0 }
    val chkZoomProporcional = CheckBox("Proporcional (X = Y)").apply { isSelected = true }
    val comboInterpolacion = ComboBox(FXCollections.observableArrayList(MetodoInterpolacion.entries)).apply {
        selectionModel.select(MetodoInterpolacion.BILINEAL)
        maxWidth = Double.MAX_VALUE
    }
    val btnPresetZoom05 = Button("0.5×")
    val btnPresetZoom15 = Button("1.5×")
    val btnPresetZoom20 = Button("2.0×")
    val btnAplicarZoom = Button("Ejecutar Zoom en Capa (Req. 08)").apply {
        styleClass.add("primary-button")
        maxWidth = Double.MAX_VALUE
    }

    val btnRotar90Horario = Button("↻ +90°").apply { maxWidth = Double.MAX_VALUE; HBox.setHgrow(this, Priority.ALWAYS) }
    val btnRotar90Antihorario = Button("↺ -90°").apply { maxWidth = Double.MAX_VALUE; HBox.setHgrow(this, Priority.ALWAYS) }
    val btnRotar180 = Button("180°").apply { maxWidth = Double.MAX_VALUE; HBox.setHgrow(this, Priority.ALWAYS) }
    val btnEspejoH = Button("⇆ Espejo Horizontal").apply { maxWidth = Double.MAX_VALUE; HBox.setHgrow(this, Priority.ALWAYS) }
    val btnEspejoV = Button("⇅ Espejo Vertical").apply { maxWidth = Double.MAX_VALUE; HBox.setHgrow(this, Priority.ALWAYS) }

    // --- 3. Filtros Espaciales, Bordes y Kernel 1×2..7×7 ---
    val comboOperadorEspacial = ComboBox(FXCollections.observableArrayList(TipoOperadorEspacial.entries)).apply {
        selectionModel.select(TipoOperadorEspacial.PROMEDIO)
        maxWidth = Double.MAX_VALUE
    }
    val spinFilasKernel = Spinner<Int>(1, 7, 3, 1).apply { prefWidth = 72.0 }
    val spinColsKernel = Spinner<Int>(1, 7, 3, 1).apply { prefWidth = 72.0 }
    val lblInfoPivoteKernel = Label("Pivote: (1, 1) · Vecindad 3×3").apply { styleClass.add("muted-label") }

    val spinSigmaGauss = Spinner<Double>(0.10, 10.00, 1.00, 0.20).apply { isEditable = true; prefWidth = 85.0 }
    val spinFactorPerfilado = Spinner<Double>(0.10, 5.00, 1.00, 0.25).apply { isEditable = true; prefWidth = 85.0 }

    private val grillaKernelPane = GridPane().apply {
        hgap = 4.0
        vgap = 4.0
        alignment = Pos.CENTER
    }
    private var celdasKernel: Array<Array<TextField>> = emptyArray()

    val btnKernelIdentidad = Button("δ Kronecker")
    val btnKernelUnos = Button("Unos (1)")
    val btnKernelCeros = Button("Ceros (0)")
    val btnEjecutarEspacial = Button("Aplicar Filtro / Operador").apply {
        styleClass.add("primary-button")
        maxWidth = Double.MAX_VALUE
    }

    // --- 4. Operaciones Lógicas (Opc. 22) ---
    val comboOperacionLogica = ComboBox(FXCollections.observableArrayList(OperacionLogicaBit.entries)).apply {
        selectionModel.select(OperacionLogicaBit.AND)
        maxWidth = Double.MAX_VALUE
    }
    val btnCargarMascaraArchivo = Button("Cargar 2da Imagen / Máscara...").apply { maxWidth = Double.MAX_VALUE }
    val lblMascaraCargada = Label("Fuente secundaria: Ninguna (o capa inferior)").apply {
        styleClass.add("muted-label")
        isWrapText = true
    }
    val btnAplicarLogica = Button("Ejecutar Operación Lógica (Opc. 22)").apply {
        styleClass.add("primary-button")
        maxWidth = Double.MAX_VALUE
    }

    var alNotificarAvisoDimensionKernel: ((String) -> Unit)? = null

    init {
        tabClosingPolicy = TabClosingPolicy.UNAVAILABLE
        prefWidth = 345.0

        tabs.addAll(
            Tab("Tono/Color", envolverScroll(construirPanelTonal())),
            Tab("Geometría", envolverScroll(construirPanelGeometria())),
            Tab("Filtros 7×7", envolverScroll(construirPanelEspacial())),
            Tab("Lógicas", envolverScroll(construirPanelLogicas()))
        )

        reconstruirGrillaKernel(3, 3)
    }

    fun leerMatrizKernelArbitrario(): Array<DoubleArray> {
        val filas = celdasKernel.size
        val cols = if (filas > 0) celdasKernel[0].size else 0
        return Array(filas) { f ->
            DoubleArray(cols) { c ->
                celdasKernel[f][c].text.trim().replace(',', '.').toDoubleOrNull() ?: 0.0
            }
        }
    }

    private fun envolverScroll(contenido: VBox): ScrollPane = ScrollPane(contenido).apply {
        isFitToWidth = true
        hbarPolicy = ScrollPane.ScrollBarPolicy.NEVER
        style = "-fx-background-color: transparent;"
    }

    private fun construirPanelTonal(): VBox {
        sliderBrillo.valueProperty().addListener { _, _, v -> lblBrilloVal.text = "${v.toDouble().roundToInt()}" }
        sliderContraste.valueProperty().addListener { _, _, v -> lblContrasteVal.text = "%.2f".format(v.toDouble()) }
        sliderGamma.valueProperty().addListener { _, _, v -> lblGammaVal.text = "%.2f".format(v.toDouble()) }
        sliderConstanteC.valueProperty().addListener { _, _, v -> lblConstanteCVal.text = "%.2f".format(v.toDouble()) }
        sliderUmbralSimple.valueProperty().addListener { _, _, v -> lblUmbralSimpleVal.text = "${v.toDouble().roundToInt()}" }

        val cardBasicas = VBox(
            8.0,
            Label("Conversión de Color y Negativo").apply { styleClass.add("section-title") },
            btnEscalaGrises,
            HBox(6.0, selectorColorEscala, btnEscalaColor).apply { alignment = Pos.CENTER_LEFT },
            btnNegativo
        ).apply { styleClass.add("section-card") }

        val cardBrilloContraste = VBox(
            6.0,
            Label("Brillo y Contraste (Req. 06)").apply { styleClass.add("section-title") },
            filaSlider("Brillo:", sliderBrillo, lblBrilloVal),
            filaSlider("Contraste:", sliderContraste, lblContrasteVal),
            HBox(6.0, btnAplicarBrilloContraste, btnResetBrilloContraste).apply {
                HBox.setHgrow(btnAplicarBrilloContraste, Priority.ALWAYS)
            }
        ).apply { styleClass.add("section-card") }

        val cardNoLineales = VBox(
            6.0,
            Label("No Lineales: Gamma y Log (Opc. 18)").apply { styleClass.add("section-title") },
            filaSlider("Gamma γ:", sliderGamma, lblGammaVal),
            filaSlider("Factor c:", sliderConstanteC, lblConstanteCVal),
            HBox(6.0, btnAplicarGamma, btnAplicarLog)
        ).apply { styleClass.add("section-card") }

        val cardUmbrales = VBox(
            6.0,
            Label("Umbralización (Req. 07)").apply { styleClass.add("section-title") },
            filaSlider("Umbral T:", sliderUmbralSimple, lblUmbralSimpleVal),
            btnAplicarUmbralSimple,
            Separator(),
            Label("Umbrales múltiples (separados por coma):").apply { styleClass.add("muted-label") },
            txtUmbralesMultiples,
            btnAplicarUmbralMultiple
        ).apply { styleClass.add("section-card") }

        return VBox(10.0, cardBasicas, cardBrilloContraste, cardNoLineales, cardUmbrales).apply {
            padding = Insets(8.0)
        }
    }

    private fun construirPanelGeometria(): VBox {
        spinZoomX.valueProperty().addListener { _, _, nuevo ->
            if (chkZoomProporcional.isSelected && nuevo != null && spinZoomY.value != nuevo) {
                spinZoomY.valueFactory?.value = nuevo
            }
        }
        spinZoomY.valueProperty().addListener { _, _, nuevo ->
            if (chkZoomProporcional.isSelected && nuevo != null && spinZoomX.value != nuevo) {
                spinZoomX.valueFactory?.value = nuevo
            }
        }

        btnPresetZoom05.setOnAction { fijarPresetZoom(0.5) }
        btnPresetZoom15.setOnAction { fijarPresetZoom(1.5) }
        btnPresetZoom20.setOnAction { fijarPresetZoom(2.0) }

        val cardZoom = VBox(
            8.0,
            Label("Escalado / Zoom Propio (Req. 08 / Opc. 20)").apply { styleClass.add("section-title") },
            HBox(8.0, Label("Escala X:"), spinZoomX, Label("Escala Y:"), spinZoomY).apply {
                alignment = Pos.CENTER_LEFT
            },
            chkZoomProporcional,
            Label("Método de remuestreo:"),
            comboInterpolacion,
            HBox(6.0, Label("Presets:"), btnPresetZoom05, btnPresetZoom15, btnPresetZoom20).apply {
                alignment = Pos.CENTER_LEFT
            },
            btnAplicarZoom
        ).apply { styleClass.add("section-card") }

        val cardRotaciones = VBox(
            8.0,
            Label("Rotaciones Exactas y Espejos (Req. 09)").apply { styleClass.add("section-title") },
            HBox(6.0, btnRotar90Antihorario, btnRotar90Horario, btnRotar180),
            HBox(6.0, btnEspejoH, btnEspejoV)
        ).apply { styleClass.add("section-card") }

        return VBox(10.0, cardZoom, cardRotaciones).apply {
            padding = Insets(8.0)
        }
    }

    private fun construirPanelEspacial(): VBox {
        // Req. 14: mínimo 2×1 o 1×2 hasta 7×7 (1×1 no es válido como vecindad de filtro)
        spinFilasKernel.valueProperty().addListener { _, _, nuevaF ->
            val f = nuevaF ?: 3
            var c = spinColsKernel.value ?: 3
            if (f == 1 && c == 1) {
                c = 2
                spinColsKernel.valueFactory?.value = 2
                alNotificarAvisoDimensionKernel?.invoke("Req. 14: El tamaño mínimo de kernel es 1×2 o 2×1 (ajustado a 1×2).")
            }
            reconstruirGrillaKernel(f, c)
        }
        spinColsKernel.valueProperty().addListener { _, _, nuevaC ->
            var f = spinFilasKernel.value ?: 3
            val c = nuevaC ?: 3
            if (f == 1 && c == 1) {
                f = 2
                spinFilasKernel.valueFactory?.value = 2
                alNotificarAvisoDimensionKernel?.invoke("Req. 14: El tamaño mínimo de kernel es 2×1 o 1×2 (ajustado a 2×1).")
            }
            reconstruirGrillaKernel(f, c)
        }

        btnKernelIdentidad.setOnAction { rellenarGrillaDeltaKronecker() }
        btnKernelUnos.setOnAction { rellenarGrillaConstante("1") }
        btnKernelCeros.setOnAction { rellenarGrillaConstante("0") }

        val cardConfig = VBox(
            8.0,
            Label("Filtros, Bordes y Perfilado (Req. 10–14)").apply { styleClass.add("section-title") },
            Label("Operador espacial:"),
            comboOperadorEspacial,
            HBox(8.0, Label("Filas:"), spinFilasKernel, Label("Cols:"), spinColsKernel).apply {
                alignment = Pos.CENTER_LEFT
            },
            lblInfoPivoteKernel,
            HBox(8.0, Label("σ Gauss:"), spinSigmaGauss, Label("k Perf:"), spinFactorPerfilado).apply {
                alignment = Pos.CENTER_LEFT
            }
        ).apply { styleClass.add("section-card") }

        val cardMatrizKernel = VBox(
            8.0,
            Label("Matriz de Pesos / Kernel Arbitrario (Opc. 19)").apply { styleClass.add("section-title") },
            Label("La celda resaltada en ámbar marca el pivote central (af, ac):").apply {
                styleClass.add("muted-label")
                isWrapText = true
            },
            grillaKernelPane,
            HBox(6.0, btnKernelIdentidad, btnKernelUnos, btnKernelCeros).apply { alignment = Pos.CENTER },
            btnEjecutarEspacial
        ).apply { styleClass.add("section-card") }

        return VBox(10.0, cardConfig, cardMatrizKernel).apply {
            padding = Insets(8.0)
        }
    }

    private fun construirPanelLogicas(): VBox {
        val cardLogicas = VBox(
            8.0,
            Label("Operaciones Bit a Bit y Máscaras (Opc. 22)").apply { styleClass.add("section-title") },
            Label("Operación lógica:"),
            comboOperacionLogica,
            btnCargarMascaraArchivo,
            lblMascaraCargada,
            btnAplicarLogica
        ).apply { styleClass.add("section-card") }

        return VBox(10.0, cardLogicas).apply {
            padding = Insets(8.0)
        }
    }

    private fun fijarPresetZoom(factor: Double) {
        spinZoomX.valueFactory?.value = factor
        spinZoomY.valueFactory?.value = factor
    }

    private fun filaSlider(etiqueta: String, slider: Slider, lblValor: Label): HBox {
        val lblTitulo = Label(etiqueta).apply { prefWidth = 68.0 }
        lblValor.prefWidth = 38.0
        lblValor.alignment = Pos.CENTER_RIGHT
        HBox.setHgrow(slider, Priority.ALWAYS)
        return HBox(6.0, lblTitulo, slider, lblValor).apply {
            alignment = Pos.CENTER_LEFT
        }
    }

    private fun reconstruirGrillaKernel(filas: Int, cols: Int) {
        grillaKernelPane.children.clear()
        val pivoteF = (filas - 1) / 2
        val pivoteC = (cols - 1) / 2
        lblInfoPivoteKernel.text = "Kernel ${filas}×${cols} · Pivote sugerido: ($pivoteF, $pivoteC)"

        celdasKernel = Array(filas) { f ->
            Array(cols) { c ->
                val valorInicial = if (f == pivoteF && c == pivoteC) "1" else "0"
                TextField(valorInicial).apply {
                    prefWidth = 40.0
                    styleClass.add("kernel-cell")
                    if (f == pivoteF && c == pivoteC) {
                        styleClass.add("kernel-pivot")
                    }
                    grillaKernelPane.add(this, c, f)
                }
            }
        }
    }

    private fun rellenarGrillaDeltaKronecker() {
        val filas = celdasKernel.size
        val cols = if (filas > 0) celdasKernel[0].size else 0
        val pivoteF = (filas - 1) / 2
        val pivoteC = (cols - 1) / 2
        for (f in 0 until filas) {
            for (c in 0 until cols) {
                celdasKernel[f][c].text = if (f == pivoteF && c == pivoteC) "1" else "0"
            }
        }
    }

    private fun rellenarGrillaConstante(texto: String) {
        for (fila in celdasKernel) {
            for (celda in fila) {
                celda.text = texto
            }
        }
    }
}
