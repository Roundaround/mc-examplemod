// NeoForge loader subproject for examplemod. Allay DSL surface inherits
// from the umbrella's `allay {}` block at ../build.gradle.kts (AL-001
// DSL hoist) — see fabric/build.gradle.kts for the contract. Constants
// flow in via the umbrella's shared `constants-common` generated source
// dir (AL-035) — no per-loader `constants { … }` block needed unless a
// NeoForge-specific override is wanted.

import me.roundaround.allay.devworld.PrepareDevWorldTask

plugins {
    id("me.roundaround.allay")
}

// This subproject spells out the neoforge-axis Trove coords directly —
// no perLoader substitution layer in the plugin anymore.
repositories {
    exclusiveContent {
        forRepository { mavenLocal() }
        filter { includeModuleByRegex("me\\.roundaround", "trove(-.+)?") }
    }
}

// No allay {} block needed on this subproject — every value flows from
// the umbrella's allay {} at ../build.gradle.kts (including the shared
// `constants { … }` block under AL-035). The loader ships its own
// platform API so we don't depend on fabric-api at the Modrinth
// metadata layer either; modrinth.dependencies stays empty for
// NeoForge.

// TR-003 (workspace TASKS.md): trove-{loader}-core / trove-{loader}-gui /
// trove-{loader}-config-gui are per-loader; trove-common / trove-observables
// / trove-network / trove-config are loader-neutral and spelled once. See
// ../fabric/build.gradle.kts for the full rationale.
dependencies {
    "libBundle"(platform("me.roundaround:trove-bom:5.0.0+26.1"))
    "libBundle"("me.roundaround:trove-neoforge-core")
    "libBundle"("me.roundaround:trove-neoforge-config-gui")
    "libBundle"("me.roundaround:trove-network")
}

sourceSets.main.get().java.srcDir(layout.projectDirectory.dir("../common/src/main/java"))
sourceSets.main.get().resources.srcDir(layout.projectDirectory.dir("../common/src/main/resources"))

tasks.named<PrepareDevWorldTask>("prepareDevWorld") {
    optionsTxtSoundMusic.set(0.25)
}
