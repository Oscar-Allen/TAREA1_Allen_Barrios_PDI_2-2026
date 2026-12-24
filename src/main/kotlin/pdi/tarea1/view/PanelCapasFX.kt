package pdi.tarea1.view

import javafx.collections.FXCollections
import javafx.geometry.Insets
import javafx.geometry.Pos
import javafx.scene.control.*
import javafx.scene.layout.*
import pdi.tarea1.model.layers.CapaDocumento
import pdi.tarea1.model.layers.ModoFusionW3C
import kotlin.math.roundToInt

/**
 * Panel derecho inferior dedicado al Sistema de Composición por Capas No Destructivo (Req. 17):
 * - Modo de fusión W3C (≥ 5 modos incluyendo Normal)
 * - Opacidad α ∈ [0, 1] (0% a 100%)
 * - Desplazamiento independiente (dx, dy) y factor de escala por capa
 * - Gestión de pila: crear desde imagen, crear vacía, duplicar, eliminar, subir/bajar, renombrar, visibilidad (ojo) y flatten.
 */
class PanelCapasFX : VBox(8.0) {

    val comboModoFusion = ComboBox(FXCollections.observableArrayList(ModoFusionW3C.entries)).apply {
        selectionModel.select(ModoFusionW3C.NORMAL)
        maxWidth = Double.MAX_VALUE
    }

    val sliderOpacidad = Slider(0.0, 100.0, 100.0).apply {
        isShowTickMarks = false
    }
    val lblOpacidadValor = Label("100%")

    val spinDx = Spinner<Int>(-10000, 10000, 0, 5).apply { isEditable = true; prefWidth = 82.0 }
    val spinDy = Spinner<Int>(-10000, 10000, 0, 5).apply { isEditable = true; prefWidth = 82.0 }
    val spinEscalaCapa = Spinner<Double>(0.10, 10.00, 1.00, 0.10).apply { isEditable = true; prefWidth = 82.0 }
    val btnAplicarTransformCapa = Button("Fijar")

    val listaCapasView = ListView<CapaDocumento>().apply {
        VBox.setVgrow(this, Priority.ALWAYS)
        placeholder = Label("Sin capas en el lienzo")
    }

    val btnNuevaDesdeArchivo = Button("+ Imagen").apply { tooltip = Tooltip("Importar imagen como nueva capa") }
    val btnNuevaVacia = Button("+ Vacía").apply { tooltip = Tooltip("Crear capa transparente vacía") }
    val btnDuplicar = Button("⧉").apply { tooltip = Tooltip("Duplicar capa activa") }
    val btnRenombrar = Button("✎").apply { tooltip = Tooltip("Renombrar capa activa") }
    val btnSubir = Button("↑").apply { tooltip = Tooltip("Subir capa en la jerarquía") }
    val btnBajar = Button("↓").apply { tooltip = Tooltip("Bajar capa en la jerarquía") }
    val btnFlatten = Button("Flatten").apply {
        styleClass.add("primary-button")
        tooltip = Tooltip("Acoplar todas las capas visibles en una sola capa")
    }
    val btnEliminar = Button("🗑").apply {
        styleClass.add("danger-button")
        tooltip = Tooltip("Eliminar capa activa")
    }

    var alAlternarVisibilidad: ((CapaDocumento) -> Unit)? = null
    var bloqueandoEventosSincronizacion: Boolean = false

    init {
        styleClass.add("section-card")
        padding = Insets(10.0)

        val titulo = Label("Pila de Capas y Blending W3C (Req. 17)").apply {
            styleClass.add("section-title")
        }

        val filaFusion = HBox(8.0, Label("Fusión:"), comboModoFusion).apply {
            alignment = Pos.CENTER_LEFT
            HBox.setHgrow(comboModoFusion, Priority.ALWAYS)
        }

        HBox.setHgrow(sliderOpacidad, Priority.ALWAYS)
        val filaOpacidad = HBox(8.0, Label("Opacidad α:"), sliderOpacidad, lblOpacidadValor).apply {
            alignment = Pos.CENTER_LEFT
        }
        sliderOpacidad.valueProperty().addListener { _, _, nuevo ->
            lblOpacidadValor.text = "${nuevo.toDouble().roundToInt()}%"
        }

        val filaTransform = HBox(
            6.0,
            Label("dx:"), spinDx,
            Label("dy:"), spinDy,
            Label("Esc:"), spinEscalaCapa,
            btnAplicarTransformCapa
        ).apply {
            alignment = Pos.CENTER_LEFT
        }

        configurarCeldaCapa()

        val barraAcciones1 = HBox(6.0, btnNuevaDesdeArchivo, btnNuevaVacia, btnDuplicar, btnRenombrar).apply {
            alignment = Pos.CENTER_LEFT
        }
        val barraAcciones2 = HBox(6.0, btnSubir, btnBajar, Region().also { HBox.setHgrow(it, Priority.ALWAYS) }, btnFlatten, btnEliminar).apply {
            alignment = Pos.CENTER_LEFT
        }

        children.addAll(titulo, filaFusion, filaOpacidad, filaTransform, listaCapasView, barraAcciones1, barraAcciones2)
    }

    /**
     * Muestra la pila en orden visual estándar de editores gráficos:
     * arriba la capa superior, abajo la capa de fondo.
     */
    fun refrescarPila(capasInferiorASuperior: List<CapaDocumento>, idCapaActiva: Long?) {
        bloqueandoEventosSincronizacion = true
        try {
            val ordenVisual = capasInferiorASuperior.asReversed()
            listaCapasView.items = FXCollections.observableArrayList(ordenVisual)
            val activa = ordenVisual.firstOrNull { it.id == idCapaActiva } ?: ordenVisual.firstOrNull()
            if (activa != null) {
                listaCapasView.selectionModel.select(activa)
                sincronizarControlesConCapa(activa)
            }
        } finally {
            bloqueandoEventosSincronizacion = false
        }
    }

    fun sincronizarControlesConCapa(capa: CapaDocumento) {
        bloqueandoEventosSincronizacion = true
        try {
            comboModoFusion.selectionModel.select(capa.modoFusion)
            val pct = (capa.opacidad * 100.0).coerceIn(0.0, 100.0)
            sliderOpacidad.value = pct
            lblOpacidadValor.text = "${pct.roundToInt()}%"
            spinDx.valueFactory?.value = capa.dx
            spinDy.valueFactory?.value = capa.dy
            spinEscalaCapa.valueFactory?.value = capa.escala
        } finally {
            bloqueandoEventosSincronizacion = false
        }
    }

    private fun configurarCeldaCapa() {
        listaCapasView.setCellFactory {
            object : ListCell<CapaDocumento>() {
                override fun updateItem(item: CapaDocumento?, empty: Boolean) {
                    super.updateItem(item, empty)
                    if (empty || item == null) {
                        text = null
                        graphic = null
                        return
                    }

                    val btnOjo = ToggleButton(if (item.visible) "👁" else "🚫").apply {
                        isSelected = item.visible
                        prefWidth = 34.0
                        setOnAction { alAlternarVisibilidad?.invoke(item) }
                    }

                    val lblNombre = Label(item.nombre).apply {
                        style = "-fx-font-weight: bold;"
                    }
                    val pct = (item.opacidad * 100.0).roundToInt()
                    val detalle = "${item.imagenBase.ancho}×${item.imagenBase.alto} · ${item.modoFusion.name} · $pct% · (${item.dx},${item.dy})"
                    val lblMeta = Label(detalle).apply {
                        styleClass.add("muted-label")
                    }

                    val colTexto = VBox(2.0, lblNombre, lblMeta)
                    graphic = HBox(8.0, btnOjo, colTexto).apply {
                        alignment = Pos.CENTER_LEFT
                        padding = Insets(3.0)
                    }
                }
            }
        }
    }
}
