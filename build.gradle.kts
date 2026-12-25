import com.vanniktech.maven.publish.SonatypeHost
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    kotlin("multiplatform") version "2.1.0"
    id("com.android.library") version "8.7.2"
    id("org.jetbrains.compose") version "1.7.3"
    id("org.jetbrains.kotlin.plugin.compose") version "2.1.0"
    id("com.vanniktech.maven.publish") version "0.30.0"
}

group = "io.github.polomany"
version = "1.0.6"

kotlin {
    jvm("desktop") {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }
    androidTarget {
        publishLibraryVariants("release")
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.ui)
        }
    }
}

android {
    namespace = "io.github.polomany.hromi.ui"
    compileSdk = 35

    defaultConfig {
        minSdk = 24
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

publishing {
    repositories {
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/Polomany/hromi-ui")
            credentials {
                username = System.getenv("GITHUB_ACTOR")
                password = System.getenv("GITHUB_TOKEN")
            }
        }
    }
}

mavenPublishing {
    publishToMavenCentral(SonatypeHost.CENTRAL_PORTAL)
    if (System.getenv("ORG_GRADLE_PROJECT_signingInMemoryKey") != null) {
        signAllPublications()
    }

    coordinates(group.toString(), "hromi-ui", version.toString())

    pom {
        name.set("Hromi UI")
        description.set("Minimalist dark monochrome tactile UI kit for Compose Multiplatform")
        inceptionYear.set("2026")
        url.set("https://github.com/Polomany/hromi-ui")
        licenses {
            license {
                name.set("MIT License")
                url.set("https://opensource.org/licenses/MIT")
            }
        }
        developers {
            developer {
                id.set("polomany")
                name.set("Polomany")
                url.set("https://github.com/Polomany")
            }
        }
        scm {
            url.set("https://github.com/Polomany/hromi-ui")
            connection.set("scm:git:git://github.com/Polomany/hromi-ui.git")
            developerConnection.set("scm:git:ssh://git@github.com/Polomany/hromi-ui.git")
        }
    }
}
