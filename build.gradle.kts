plugins {
    kotlin("jvm") version "2.1.21"
    application
    id("org.openjfx.javafxplugin") version "0.1.0"
}

group = "ucv.ciencias.pdi"
version = "1.0.0"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
}

kotlin {
    jvmToolchain(21)
}

javafx {
    version = "21.0.6"
    modules = listOf("javafx.controls", "javafx.fxml")
}

application {
    mainClass.set("pdi.tarea1.MainAppKt")
}
