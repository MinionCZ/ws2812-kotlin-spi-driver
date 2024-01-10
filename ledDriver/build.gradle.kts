val GITLAB_PUBLISH_URL = "https://gitlab.example.com/api/v4/projects/29980/packages/maven"


plugins {
    kotlin("jvm")
    `maven-publish`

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

publishing {
    publications {
        create<MavenPublication>("Ws2812KotlinSpiDriver") {
            from(components["kotlin"])
        }
    }

    repositories {
        maven {
            name = "FelGitlabRepository"
            url = uri(GITLAB_PUBLISH_URL)
            authentication {
                create("header", HttpHeaderAuthentication::class)
            }
            credentials(HttpHeaderCredentials::class) {
                name = "Job-Token"
                value = getSystemEnvOrThrowError("CI_JOB_TOKEN")
            }
        }
    }
}

fun getSystemEnvOrThrowError(name: String): String =
    System.getenv(name) ?: ""

