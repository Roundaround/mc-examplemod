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

// perLoader=true (inherited) rewrites me.roundaround:trove-{module} →
// me.roundaround:trove-neoforge-{module} at resolution time.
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

dependencies {
    "troveBundle"("me.roundaround:trove-config-gui")
    "troveBundle"("me.roundaround:trove-network")
}

sourceSets.main.get().java.srcDir(layout.projectDirectory.dir("../common/src/main/java"))
sourceSets.main.get().resources.srcDir(layout.projectDirectory.dir("../common/src/main/resources"))

tasks.named<PrepareDevWorldTask>("prepareDevWorld") {
    optionsTxtSoundMusic.set(0.25)
}
