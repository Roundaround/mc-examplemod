// Fabric loader subproject for examplemod. Most Allay DSL inherits from
// the umbrella's `allay {}` block at ../build.gradle.kts — only loader-specific overrides live here. The annotations
// toggles inherit from the umbrella under , modrinth/curseforge
// dependency sets inherit additively under the follow-on, and
// constants now flows in via a shared generated source dir.

import me.roundaround.allay.devworld.PrepareDevWorldTask

plugins {
    id("me.roundaround.allay")
}

// Repository selection is the consumer's responsibility now that the
// retired `library.local` flag is gone — exclusiveContent restricts
// mavenLocal to me.roundaround:trove-* (so it doesn't shadow other
// deps) and prevents other repos from serving those coords (so the
// locally-published version always wins). Trove 1.8.0+26.3 must be
// present in Maven Local for the bundle to resolve — see ../trove.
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

allay {
    modrinth {
        // Fabric-specific Modrinth deps. modrinth.projectId is inherited
        // from the umbrella; the umbrella has no `dependencies { ... }`
        // block today, so these are not augmenting an inherited set —
        // but if it did, this `required(...)` call would *append* to
        // the umbrella's contributions per the additive inheritance
        // semantics. NeoForge/Forge consumers don't need fabric-api
        // and don't ship ModMenu, so this block stays Fabric-only.
        dependencies {
            required("fabric-api")
            optional("modmenu")
        }
    }

    // Loader-neutral data generation. Point the
    // output at the SHARED common dir so a single `:fabric:runData`
    // produces assets every loader packages — Allay adds outputDir as a
    // `main` resources srcDir on each subproject that sets it (see the
    // neoforge/forge mirrors). Resolved against this subproject's dir, so
    // `../common/...` lands in examplemod/common/src/main/generated.
    datagen {
        outputDir.set("../common/src/main/generated")
    }
}

// Per-module Trove deps on the literal `libBundle` configuration Allay
// always creates. BOM-managed: the platform() dep pins every module at
// 1.8.0+26.3 via its <dependencyManagement> block (the version published to
// Maven Local by the trove dev build; examplemod's old 5.0.0 pin was stale).
//
// After TR-017 (workspace TASKS.md, follow-on to TR-003), Trove ships a
// mix of per-loader and loader-neutral artifacts:
//   - Per-loader (spelled with a loader segment per loader subproject):
//     trove-{loader}-core only — this is the runtime bootstrap (entrypoint,
//     PathAccessor impl, event bridges) that installs common's abstractions
//     at mod init.
//   - Loader-neutral (spelled once, no loader segment, regardless of which
//     loader subproject is consuming): trove-common, trove-observables,
//     trove-network, trove-config, trove-gui, trove-config-gui.
//
// `trove-fabric-core` is declared explicitly because the loader-side
// bootstrap is what makes the loader-neutral surface in trove-common
// actually functional at runtime — without it, PathAccessor.get() / Env.current()
// would throw IllegalStateException. Transitive closure (config-gui →
// config, gui, observables, common; config → common, observables; gui →
// common; core → common) flows from the published POMs.
dependencies {
    "libBundle"(platform("me.roundaround:trove-bom:1.8.0+26.3"))
    "libBundle"("me.roundaround:trove-fabric-core")
    "libBundle"("me.roundaround:trove-config-gui")
    "libBundle"("me.roundaround:trove-network")
    // trove-datagen ships the loader-neutral @DataGen surface
    // (AllayDataGenerator / AllayLanguageProvider). BOM-pinned at
    // 1.8.0+26.3; on the libBundle classpath so the `runData` launcher can
    // load it and so the shaded surface is folded into the consumer JAR.
    "libBundle"("me.roundaround:trove-datagen")

    // Game-test framework: gametest-scope only (never libBundle) — Allay
    // shades it into a separate relocated test mod staged for the test runs.
    "gametestImplementation"(platform("me.roundaround:trove-bom:1.8.0+26.3"))
    "gametestImplementation"("me.roundaround:trove-fabric-gametest")
}

// PrepareDevWorld customization. Demonstrates the no-DSL
// property override path — `tasks.named<PrepareDevWorldTask>(...) { ... }`
// is the documented surface.
tasks.named<PrepareDevWorldTask>("prepareDevWorld") {
    optionsTxtSoundMusic.set(0.25)
}