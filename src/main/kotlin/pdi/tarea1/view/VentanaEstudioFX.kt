package pdi.tarea1.view

import javafx.geometry.Orientation
import javafx.geometry.Pos
import javafx.scene.control.*
import javafx.scene.input.KeyCombination
import javafx.scene.layout.*

/**
 * Ensamblador raíz de la estación visual de PDI (BorderPane).
 * Separa estrictamente la disposición visual de cualquier lógica de negocio.
 */
class VentanaEstudioFX : BorderPane() {

    // Menú Archivo
    val menuNuevoLienzo = MenuItem("Nuevo Lienzo Vacío...").apply { accelerator = KeyCombination.keyCombination("Ctrl+N") }
    val menuAbrirProyecto = MenuItem("Abrir Imagen como Proyecto...").apply { accelerator = KeyCombination.keyCombination("Ctrl+O") }
    val menuImportarCapa = MenuItem("Importar Imagen como Nueva Capa...").apply { accelerator = KeyCombination.keyCombination("Ctrl+Shift+O") }
    val menuGuardarOptimo = MenuItem("Guardar / Exportar con Mínimo bpp (BMP / PNG / Netpbm)...").apply {
        accelerator = KeyCombination.keyCombination("Ctrl+S")
    }
    val menuRestaurarDemo = MenuItem("Cargar Patrón Sintético de Prueba UI")
    val menuSalir = MenuItem("Salir")

    // Barra de herramientas rápida
    val btnAbrirRapido = Button("📂 Abrir")
    val btnGuardarRapido = Button("💾 Exportar Óptimo (Req. 16)")
    val btnNuevaCapaRapido = Button("➕ Capa")

    private val grupoHerramientaCursor = ToggleGroup()
    val toggleInspeccionar = ToggleButton("🔍 Inspeccionar Píxel").apply {
        toggleGroup = grupoHerramientaCursor
        isSelected = true
    }
    val toggleMoverCapa = ToggleButton("✥ Mover Capa (dx, dy)").apply {
        toggleGroup = grupoHerramientaCursor
    }
    val toggleTrazarPerfil = ToggleButton("📈 Trazar Línea de Perfil (Req. 15)").apply {
        toggleGroup = grupoHerramientaCursor
    }

    // Banner informativo superior (no intrusivo)
    val lblAvisoEstado = Label("Estación PDI lista · Vista/Controlador activos · Algoritmos del Modelo listos para implementar.")

    // Paneles principales
    val panelHerramientas = PanelHerramientasPDIFX()
    val visorLienzo = VisorLienzoFX()
    val panelAnalitica = PanelAnaliticaFX()
    val panelCapas = PanelCapasFX()

    // Barra de estado inferior (Req. 02 + Inspector de coordenadas)
    val lblDimensiones = Label("Dimensiones: -- × -- px").apply { styleClass.add("status-pill") }
    val lblBitsPorPixel = Label("Mínimo efectivo: -- bpp").apply { styleClass.add("status-pill") }
    val lblColoresUnicos = Label("Colores únicos: --").apply { styleClass.add("status-pill") }
    val lblCursorPixel = Label("Cursor: (x=--, y=--) · RGBA(--, --, --, --)").apply { styleClass.add("status-pill") }
    val lblCapaActiva = Label("Capa activa: --").apply { styleClass.add("status-pill") }
    val indicadorProgreso = ProgressIndicator().apply {
        prefWidth = 16.0
        prefHeight = 16.0
        isVisible = false
    }

    init {
        top = construirZonaSuperior()
        left = VBox(panelHerramientas).apply {
            styleClass.add("dock-panel")
            VBox.setVgrow(panelHerramientas, Priority.ALWAYS)
        }
        center = visorLienzo
        right = construirZonaDerecha()
        bottom = construirBarraEstado()
    }

    private fun construirZonaSuperior(): VBox {
        val menuArchivo = Menu(
            "Archivo",
            null,
            menuNuevoLienzo,
            menuAbrirProyecto,
            menuImportarCapa,
            SeparatorMenuItem(),
            menuGuardarOptimo,
            SeparatorMenuItem(),
            menuRestaurarDemo,
            SeparatorMenuItem(),
            menuSalir
        )

        val menuAyuda = Menu(
            "Arquitectura",
            null,
            MenuItem("MVC Estricto · 0% javafx.* en paquete model · Renderizado 1:1 WritableImage").apply {
                isDisable = true
            }
        )

        val barraMenu = MenuBar(menuArchivo, menuAyuda)

        // Evitar que todos los toggles queden deseleccionados
        grupoHerramientaCursor.selectedToggleProperty().addListener { _, viejo, nuevo ->
            if (nuevo == null && viejo != null) {
                viejo.isSelected = true
            }
        }

        val barraHerramientas = ToolBar(
            btnAbrirRapido,
            btnGuardarRapido,
            btnNuevaCapaRapido,
            Separator(Orientation.VERTICAL),
            Label("Herramienta sobre lienzo:"),
            toggleInspeccionar,
            toggleMoverCapa,
            toggleTrazarPerfil
        )

        val barraAviso = HBox(8.0, indicadorProgreso, lblAvisoEstado).apply {
            styleClass.add("banner-notice")
            alignment = Pos.CENTER_LEFT
        }

        return VBox(barraMenu, barraHerramientas, barraAviso)
    }

    private fun construirZonaDerecha(): SplitPane {
        return SplitPane(panelAnalitica, panelCapas).apply {
            orientation = Orientation.VERTICAL
            prefWidth = 375.0
            setDividerPositions(0.46)
            styleClass.add("dock-panel")
        }
    }

    private fun construirBarraEstado(): HBox {
        val espaciador = Region()
        HBox.setHgrow(espaciador, Priority.ALWAYS)
        return HBox(
            8.0,
            lblDimensiones,
            lblBitsPorPixel,
            lblColoresUnicos,
            lblCursorPixel,
            espaciador,
            lblCapaActiva
        ).apply {
            styleClass.add("status-bar")
            alignment = Pos.CENTER_LEFT
        }
    }
}
