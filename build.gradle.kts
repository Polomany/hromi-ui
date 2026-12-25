import com.vanniktech.maven.publish.SonatypeHost

plugins {
    kotlin("multiplatform") version "2.1.0"
    kotlin("plugin.compose") version "2.1.0"
    id("org.jetbrains.compose") version "1.7.3"
    id("com.vanniktech.maven.publish") version "0.30.0"
}

group = "io.github.polomany"
version = "1.0.0"

kotlin {
    jvm("desktop")
    sourceSets {
        val commonMain by getting {
            dependencies {
                implementation(compose.runtime)
                implementation(compose.foundation)
                implementation(compose.ui)
            }
        }
    }
}

mavenPublishing {
    publishToMavenCentral(SonatypeHost.CENTRAL_PORTAL)
    signAllPublications()

    coordinates("io.github.polomany", "hromi-ui", version.toString())

    pom {
        name.set("Hromi UI Kit")
        description.set("Minimalist dark monochrome tactile UI kit for Compose Multiplatform (no Material 3).")
        url.set("https://github.com/Polomany/hromi-ui")
        licenses {
            license {
                name.set("MIT License")
                url.set("https://opensource.org/licenses/MIT")
            }
        }
        developers {
            developer {
                id.set("Polomany")
                name.set("Polomany")
                email.set("telivizor818@gmail.com")
            }
        }
        scm {
            url.set("https://github.com/Polomany/hromi-ui")
            connection.set("scm:git:git://github.com/Polomany/hromi-ui.git")
            developerConnection.set("scm:git:ssh://git@github.com/Polomany/hromi-ui.git")
        }
    }
}
