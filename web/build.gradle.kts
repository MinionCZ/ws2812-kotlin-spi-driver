plugins {
    kotlin("jvm")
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
kotlin {
    jvmToolchain(8)
}