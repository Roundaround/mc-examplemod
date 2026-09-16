// examplemod — every-Allay-feature multi-loader integration example.
// Three loader subprojects: fabric, neoforge, forge.

pluginManagement {
    repositories {
        // Local Maven first so an in-development Allay plugin overrides the release.
        mavenLocal()
        maven {
            name = "RoundaroundMaven"
            url = uri("https://maven.rnda.dev/releases/")
        }
        gradlePluginPortal()
    }
    plugins {
        // Overridable so CI can build against a published release without
        // editing this file: -Pallay_version=0.1.0
        val allayVersion = providers.gradleProperty("allay_version")
            .getOrElse("0.1.0-SNAPSHOT")
        id("me.roundaround.allay") version allayVersion
    }
}

// Note: NOT setting RepositoriesMode.PREFER_SETTINGS — Allay registers project-
// level repositories itself; PREFER_SETTINGS would emit warnings
// about each.

rootProject.name = "examplemod"

// Three loader subprojects with leaf names "fabric", "neoforge", "forge". Leaf
// names are unique within this build, so Gradle's default capability
// {group}:{project.name}:{version} stays unique per subproject — no need for
// the path-rename dance Trove's twelve-subproject layout required.
// neoforge + forge deferred: no upstream 26.3 build yet (their subprojects stay in-tree).
listOf("fabric").forEach { loader ->
    val path = ":$loader"
    include(path)
    project(path).projectDir = file(loader)
}
