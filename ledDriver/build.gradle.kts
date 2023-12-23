plugins {
    kotlin("jvm")
}

group = "cz.fel.mam.ws2812.led.driver"
version = "1.0"

repositories {
    mavenCentral()
}

dependencies {
    implementation(externalLibraries.jna)
    implementation(kotlin("reflect"))


}

tasks.test {
    useJUnitPlatform()
}
kotlin {
    jvmToolchain(8)
}