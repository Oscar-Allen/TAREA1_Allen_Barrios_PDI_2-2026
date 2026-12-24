package pdi.tarea1

import javafx.application.Application
import javafx.scene.Scene
import javafx.stage.Stage
import pdi.tarea1.controller.ControladorEstudioFX
import pdi.tarea1.model.MotorPDIStub
import pdi.tarea1.view.VentanaEstudioFX

/**
 * Punto de entrada de la aplicación Tarea #1 — Procesamiento Digital de Imágenes (6232 - UCV).
 */
class MainApp : Application() {

    override fun start(primaryStage: Stage) {
        val vista = VentanaEstudioFX()
        val motor = MotorPDIStub()
        val controlador = ControladorEstudioFX(vista, motor)

        val scene = Scene(vista, 1360.0, 840.0)
        val cssUrl = javaClass.getResource("/styles/studio-dark.css")?.toExternalForm()
        if (cssUrl != null) {
            scene.stylesheets.add(cssUrl)
        }

        controlador.inicializar()

        primaryStage.title = "PDI Vision Studio · Tarea #1 (UCV 6232 — Allen & Barrios)"
        primaryStage.minWidth = 1100.0
        primaryStage.minHeight = 700.0
        primaryStage.scene = scene
        primaryStage.show()
    }
}

fun main() {
    Application.launch(MainApp::class.java)
}
