// NeoForge loader subproject for examplemod. Allay DSL surface inherits
// from the umbrella's `allay {}` block at ../build.gradle.kts — see fabric/build.gradle.kts for the contract. Constants
// flow in via the umbrella's shared `constants-common` generated source
// dir — no per-loader `constants { … }` block needed unless a
// NeoForge-specific override is wanted.

import me.roundaround.allay.devworld.PrepareDevWorldTask

plugins {
    id("me.roundaround.allay")
}

// This subproject spells out the neoforge-axis Trove coords directly —
// no perLoader substitution layer in the plugin anymore.
repositories {
    // Maven Local first so a locally-published Trove or Allay wins during
    // development, then the release repo so CI (and anyone else) can resolve
    // without one. exclusiveContent keeps both from serving anything but Trove
    // and Allay's api artifact, and keeps anything else from serving those.
    exclusiveContent {
        forRepositories(
            mavenLocal(),
            maven {
                name = "RoundaroundMaven"
                url = uri("https://maven.rnda.dev/releases/")
            }
        )
        filter { includeModuleByRegex("me\\.roundaround", "allay|trove(-.+)?") }
    }
}

// No allay {} block needed on this subproject — every value flows from
// the umbrella's allay {} at ../build.gradle.kts (including the shared
// `constants { … }` block). The loader ships its own
// platform API so we don't depend on fabric-api at the Modrinth
// metadata layer either; modrinth.dependencies stays empty for
// NeoForge.

// TR-017 (workspace TASKS.md, follow-on to TR-003): only trove-{loader}-core
// is per-loader now; everything else (common, observables, network, config,
// gui, config-gui) is loader-neutral and spelled once. See
// ../fabric/build.gradle.kts for the full rationale.
dependencies {
    "libBundle"(platform("me.roundaround:trove-bom:1.7.2+26.3"))
    "libBundle"("me.roundaround:trove-neoforge-core")
    "libBundle"("me.roundaround:trove-config-gui")
    "libBundle"("me.roundaround:trove-network")
    // trove-datagen: see ../fabric/build.gradle.kts. The actual `runData`
    // launch is driven from the Fabric subproject; this dep keeps the
    // datagen surface available + shaded on every loader.
    "libBundle"("me.roundaround:trove-datagen")

    // Game-test framework: gametest-scope only (never libBundle) — Allay
    // shades it into a separate relocated test mod staged for the test runs.
    "gametestImplementation"(platform("me.roundaround:trove-bom:1.7.2+26.3"))
    "gametestImplementation"("me.roundaround:trove-neoforge-gametest")
}

// Mirror the shared datagen output dir so this loader's JAR packages the
// generated assets `:fabric:runData` writes into examplemod/common/src/main/generated.
allay {
    datagen {
        outputDir.set("../common/src/main/generated")
    }
}

tasks.named<PrepareDevWorldTask>("prepareDevWorld") {
    optionsTxtSoundMusic.set(0.25)
}
