// Fabric loader subproject for examplemod. Most Allay DSL inherits from
// the umbrella's `allay {}` block at ../build.gradle.kts (AL-001 DSL
// hoist) — only loader-specific overrides live here. The annotations
// toggles inherit from the umbrella under AL-036, modrinth/curseforge
// dependency sets inherit additively under the AL-036 follow-on, and
// constants now flows in via a shared generated source dir (AL-035:
// the umbrella writes a single `Constants.java` that this subproject's
// main source set picks up automatically; a per-loader `constants { … }`
// block here would generate an additional `FabricConstants.java`).

import me.roundaround.allay.devworld.PrepareDevWorldTask

plugins {
    id("me.roundaround.allay")
}

// Repository selection is the consumer's responsibility now that the
// retired `library.local` flag is gone — exclusiveContent restricts
// mavenLocal to me.roundaround:trove-* (so it doesn't shadow other
// deps) and prevents other repos from serving those coords (so the
// locally-published version always wins). Trove 5.0.0 must be present
// in Maven Local for the bundle to resolve — see ../trove.
repositories {
    exclusiveContent {
        forRepository { mavenLocal() }
        filter { includeModuleByRegex("me\\.roundaround", "trove(-.+)?") }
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
}

// Per-module Trove deps on the literal `libBundle` configuration Allay
// always creates. BOM-managed: the platform() dep pins every module at
// 5.0.0+26.1 via its <dependencyManagement> block.
//
// After TR-003 (workspace TASKS.md), Trove ships a mix of per-loader and
// loader-neutral artifacts:
//   - Per-loader (spelled with a loader segment per loader subproject):
//     trove-{loader}-core, trove-{loader}-gui, trove-{loader}-config-gui.
//   - Loader-neutral (spelled once, no loader segment, regardless of which
//     loader subproject is consuming): trove-common, trove-observables,
//     trove-network, trove-config.
//
// `trove-fabric-core` is declared explicitly because the loader-side
// bootstrap (PathAccessor / Env / event impls) is what makes the
// loader-neutral surface in trove-common actually functional at runtime —
// the dep graph between config (neutral) and core (per-loader) used to be
// expressed via config → core, but TR-003 reroutes config → common; core
// is now the consumer's responsibility to include. Transitive closure
// (config-gui → config, gui, observables, common; config → common,
// observables; gui → common; core → common) flows from the published POMs.
dependencies {
    "libBundle"(platform("me.roundaround:trove-bom:5.0.0+26.1"))
    "libBundle"("me.roundaround:trove-fabric-core")
    "libBundle"("me.roundaround:trove-fabric-config-gui")
    "libBundle"("me.roundaround:trove-network")
}

sourceSets.main.get().java.srcDir(layout.projectDirectory.dir("../common/src/main/java"))
sourceSets.main.get().resources.srcDir(layout.projectDirectory.dir("../common/src/main/resources"))

// PrepareDevWorld customization (SPEC §5.11). Demonstrates the no-DSL
// property override path — `tasks.named<PrepareDevWorldTask>(...) { ... }`
// is the documented surface.
tasks.named<PrepareDevWorldTask>("prepareDevWorld") {
    optionsTxtSoundMusic.set(0.25)
}