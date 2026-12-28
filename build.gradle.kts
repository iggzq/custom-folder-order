import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("java")
    id("org.jetbrains.kotlin.jvm") version "2.4.21"
    id("org.jetbrains.intellij.platform") version "2.20.1"
}

group = "com.foldersort"
version = "0.1.0"

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

// Prefer a local WebStorm installation for fast local builds.
// CI (or any machine without WebStorm installed) falls back to the matching WebStorm artifact.
val localWebStormPath: String? = providers.gradleProperty("webstormPath")
    .orElse(providers.environmentVariable("WEBSTORM_HOME"))
    .orNull
    ?: file("/Applications/WebStorm.app").takeIf { it.exists() }?.absolutePath

dependencies {
    intellijPlatform {
        if (localWebStormPath != null) {
            local(localWebStormPath)
        } else {
            webstorm("2026.1.2")
        }
        bundledPlugin("JavaScript")
    }

    testImplementation("junit:junit:4.13.2")
}

kotlin {
    jvmToolchain(17)
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

intellijPlatform {
    pluginConfiguration {
        name = "Custom Folder Order"
        version = project.version.toString()

        description = """
            Sort folders in the Project view using custom per-directory ordering rules.
            Supports global folder patterns, directory-specific overrides, an Arrange Subfolders
            dialog with drag-and-drop, quick Move Folder Up / Move Folder Down actions,
            and project-level rules stored in .idea/customFolderOrder.xml.
        """.trimIndent()

        ideaVersion {
            sinceBuild = "261"
            untilBuild = provider { null }
        }

        vendor {
            name = "iggzq"
            url = "https://github.com/iggzq"
        }
    }

    publishing {
        token = providers.gradleProperty("intellijPlatformPublishingToken")
            .orElse(providers.environmentVariable("JETBRAINS_MARKETPLACE_TOKEN"))
    }
}

tasks.test {
    useJUnit()
}
