plugins {
    kotlin("jvm")
    application
    externalLibraries.plugins.fatJar
}

group = "cz.fel.mam.ws2812.web"
version = "1.0"

repositories {
    mavenCentral()
}

dependencies {
    implementation(externalLibraries.kotlinStdLib)
    implementation(project(":ledDriver"))
}

tasks.test {
    useJUnitPlatform()
}


application {
    mainClass.set("cz.fel.mam.ws2812.web.MainKt")
}
tasks.jar {
    manifest {
        attributes["Main-Class"] = "MainKt"
    }
    from(
        configurations
            .runtimeClasspath
            .get()
            .files
    )
}

kotlin {
    jvmToolchain(8)
}