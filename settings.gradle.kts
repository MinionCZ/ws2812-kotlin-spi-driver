val jnaVersion = "5.14.0"
val kotlinStdLibVersion = "1.9.22"
val fatJarPluginVersion = "8.1.1"

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.5.0"
    kotlin("jvm") version "1.9.22" apply false
}
rootProject.name = "WS2812KotlinSpiDriver"


dependencyResolutionManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
    }
    versionCatalogs {
        create("externalLibraries") {
            library("jna", "net.java.dev.jna:jna:$jnaVersion")
            library("kotlinStdLib", "org.jetbrains.kotlin:kotlin-stdlib-jdk8:$kotlinStdLibVersion")
            plugin("fatJar", "com.github.johnrengelman.shadow").version(fatJarPluginVersion)
        }
    }
}
include("ledDriver")
include("web")
rootProject.name = "Ws2812KotlinSpiDriver"
