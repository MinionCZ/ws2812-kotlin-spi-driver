val mainClassPath = "cz.fel.mam.ws2812.web.MainKt"

plugins {
    kotlin("jvm")
    application
    alias(externalLibraries.plugins.fatJar)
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
    mainClass.set(mainClassPath)
}

tasks.jar {
    manifest {
        attributes["Main-Class"] = mainClassPath
        attributes
    }
    from(
        configurations
            .runtimeClasspath
            .get()
            .files
    )
}
//tasks.shadowJar{
//
//}

kotlin {
    jvmToolchain(8)
}