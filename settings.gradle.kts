// examplemod — every-Allay-feature multi-loader integration example.
// CONTINUATION.md C1 scaffold; companion to allay/examples/sample-consumer/
// (single-loader DSL surface) and allay/examples/trove-bundle-test/ (Phase 11
// library bundling). Three loader subprojects: fabric, neoforge, forge.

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
        id("me.roundaround.allay") version "0.1.0-SNAPSHOT"
    }
}

// Note: NOT setting RepositoriesMode.PREFER_SETTINGS — Allay registers project-
// level repositories per Allay SPEC §5.2; PREFER_SETTINGS would emit warnings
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
