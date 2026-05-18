// Forge loader subproject for examplemod. Allay DSL surface inherits
// from the umbrella's `allay {}` block at ../build.gradle.kts (AL-001
// DSL hoist) — see fabric/build.gradle.kts for the contract. Constants
// flow in via the umbrella's shared `constants-common` generated source
// dir (AL-035) — no per-loader `constants { … }` block needed unless a
// Forge-specific override is wanted.

import me.roundaround.allay.devworld.PrepareDevWorldTask

plugins {
    id("me.roundaround.allay")
}

// This subproject spells out the forge-axis Trove coords directly. The
// trove-forge-* artifacts are still TODO upstream — resolution fails
// today, but the symmetry across all three loaders is intentional.
repositories {
    exclusiveContent {
        forRepository { mavenLocal() }
        filter { includeModuleByRegex("me\\.roundaround", "trove(-.+)?") }
    }
}

// No allay {} block needed on this subproject — every value flows from
// the umbrella's allay {} at ../build.gradle.kts (including the shared
// `constants { … }` block under AL-035).

// TR-003 (workspace TASKS.md): trove-{loader}-core / trove-{loader}-gui /
// trove-{loader}-config-gui are per-loader; trove-common / trove-observables
// / trove-network / trove-config are loader-neutral and spelled once. See
// ../fabric/build.gradle.kts for the full rationale.
dependencies {
    "libBundle"(platform("me.roundaround:trove-bom:5.0.0+26.1"))
    "libBundle"("me.roundaround:trove-forge-core")
    "libBundle"("me.roundaround:trove-forge-config-gui")
    "libBundle"("me.roundaround:trove-network")
}

sourceSets.main.get().java.srcDir(layout.projectDirectory.dir("../common/src/main/java"))
sourceSets.main.get().resources.srcDir(layout.projectDirectory.dir("../common/src/main/resources"))

tasks.named<PrepareDevWorldTask>("prepareDevWorld") {
    optionsTxtSoundMusic.set(0.25)
}
